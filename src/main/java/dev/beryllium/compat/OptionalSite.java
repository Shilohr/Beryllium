package dev.beryllium.compat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.spongepowered.asm.mixin.injection.InjectionPoint;
import org.spongepowered.asm.mixin.injection.points.AfterInvoke;
import org.spongepowered.asm.mixin.injection.points.BeforeFieldAccess;
import org.spongepowered.asm.mixin.injection.points.BeforeInvoke;
import org.spongepowered.asm.mixin.injection.points.BeforeNew;
import org.spongepowered.asm.mixin.injection.points.BeforeReturn;
import org.spongepowered.asm.mixin.injection.points.MethodHead;
import org.spongepowered.asm.mixin.injection.struct.InjectionPointData;
import org.spongepowered.asm.service.MixinService;

/** For independent optimizations that can safely miss their single target method. */
public class OptionalSite extends InjectionPoint {
	public static final String AT = "dev.beryllium.compat.OptionalSite";
	// Put shortcuts inside ordinary wrappers so those wrappers still see each call.
	public static final int FAST_PATH = 500;

	private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();
	private final InjectionPoint point;
	private final String hook;
	private final int count;
	private final int pick;
	private boolean replaced;

	public OptionalSite(InjectionPointData data) {
		super(data);
		hook = data.getMixin().getClassName();
		count = data.get("count", 1);
		// Unlike @At.ordinal, select only after checking the total number of matches.
		pick = data.get("pick", -1);
		if (count < 1 || pick < -1 || pick >= count) throw new IllegalArgumentException("Invalid sites for " + hook);
		switch (data.get("kind", "INVOKE")) {
			case "INVOKE": point = new BeforeInvoke(data); break;
			case "INVOKE_ASSIGN": point = new AfterInvoke(data); break;
			case "FIELD": point = new BeforeFieldAccess(data); break;
			case "HEAD": point = new MethodHead(data); break;
			case "NEW": point = new BeforeNew(data); break;
			case "RETURN": point = new BeforeReturn(data); break;
			default: throw new IllegalArgumentException("Unknown injection point for " + hook);
		}
	}

	@Override
	public boolean checkPriority(int targetPriority, int mixinPriority) {
		// Mixin calls this only for a method merged by another mixin, before
		// searching for calls. Returning false here is fatal even with require=0.
		replaced = true;
		return true;
	}

	@Override
	public boolean find(String desc, InsnList instructions, Collection<AbstractInsnNode> matches) {
		// Match into a private list: never return a partial or ambiguous set.
		ArrayList<AbstractInsnNode> found = new ArrayList<>(count);
		if (!replaced && point.find(desc, instructions, found) && found.size() == count) {
			if (pick == -1) matches.addAll(found);
			else matches.add(found.get(pick));
			return true;
		}
		return skip(replaced ? "target method replaced" : "expected " + count + (count == 1 ? " site" : " sites") + ", found " + found.size());
	}

	protected final boolean skip(String reason) {
		// A paired optimization can discover the same conflict in several handlers.
		String message = hook + ": " + reason;
		if (REPORTED.add(message)) MixinService.getService().getLogger("Beryllium").info("Skipping {}", message);
		return false;
	}

	/** Skip line numbers, labels and stack map frames. */
	protected static AbstractInsnNode next(AbstractInsnNode node) {
		do node = node.getNext(); while (node != null && node.getOpcode() < 0);
		return node;
	}
}
