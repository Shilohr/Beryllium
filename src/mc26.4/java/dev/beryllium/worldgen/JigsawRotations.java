package dev.beryllium.worldgen;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.JigsawBlockInfo;

/** Reuse connector transforms when the same template is offered repeatedly during a jigsaw search. */
public final class JigsawRotations {
	public interface Owner {
		void beryllium$enableRotations();
	}

	private record Entry(List<JigsawBlockInfo> palette, ArrayList<JigsawBlockInfo> connectors) {}

	// Bounded by the four rotations. Entries are published only after the native loop
	// completes, and their private copies are never passed to the in-place shuffle.
	private static final int ROTATION_COUNT = Rotation.values().length;
	private final AtomicReferenceArray<Entry> rotations = new AtomicReferenceArray<>(ROTATION_COUNT);

	public static boolean eligible(Identifier id) {
		if (!id.getNamespace().equals("minecraft")) return false;
		String path = id.getPath();
		return switch (path) {
			case "trial_chambers/chamber/assembly", "trial_chambers/chamber/eruption",
				"trial_chambers/chamber/pedestal", "trial_chambers/chamber/slanted",
				"trial_chambers/chamber/chamber_1", "trial_chambers/chamber/chamber_2",
				"trial_chambers/chamber/chamber_4", "trial_chambers/chamber/chamber_8" -> true;
			default -> streetOrWall(path);
		};
	}

	// Called once at resource load. Restrict reuse to the immediate template directories.
	private static boolean streetOrWall(String path) {
		int slash = path.lastIndexOf('/');
		if (slash < 0) return false;
		return switch (path.substring(0, slash)) {
			case "village/desert/streets", "village/desert/zombie/streets",
				"village/plains/streets", "village/plains/zombie/streets",
				"village/savanna/streets", "village/savanna/zombie/streets",
				"village/snowy/streets", "village/snowy/zombie/streets",
				"village/taiga/streets", "village/taiga/zombie/streets",
				"ancient_city/walls", "ancient_city/city_center/walls" -> true;
			default -> false;
		};
	}

	public List<JigsawBlockInfo> copy(Rotation rotation, List<JigsawBlockInfo> palette) {
		Entry entry = rotations.get(rotation.ordinal());
		return entry != null && entry.palette == palette ? new ArrayList<>(entry.connectors) : null;
	}

	public void remember(Rotation rotation, List<JigsawBlockInfo> palette, List<JigsawBlockInfo> result) {
		if (palette.isEmpty() || palette.size() > 64 || result.size() != palette.size()
				|| result.getClass() != ArrayList.class) return;
		for (int i = 0; i < palette.size(); i++) {
			if (!immutable(palette.get(i)) || !immutable(result.get(i))) return;
		}
		rotations.set(rotation.ordinal(), new Entry(palette, new ArrayList<>(result)));
	}

	private static boolean immutable(JigsawBlockInfo connector) {
		return connector.pos().getClass() == BlockPos.class && connector.state().getClass() == BlockState.class
			&& connector.state().getBlock() == Blocks.JIGSAW;
	}
}
