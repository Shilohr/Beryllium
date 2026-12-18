package dev.beryllium.chunk;

import java.util.function.Consumer;
import net.minecraft.util.BitStorage;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.ZeroBitStorage;
import net.minecraft.world.level.chunk.LinearPalette;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.SingleValuePalette;

/** Visit the used indices of a local 4×4×4 biome section in first-occurrence order. */
public final class BiomeEnumeration {
	private BiomeEnumeration() {}

	public static <T> boolean tryVisit(BitStorage storage, Palette<T> palette, Consumer<T> visitor) {
		if (storage.getClass() == ZeroBitStorage.class && palette.getClass() == SingleValuePalette.class
				&& storage.getSize() == 64) {
			visitor.accept(palette.valueFor(0));
			return true;
		}
		if (storage.getClass() != SimpleBitStorage.class || palette.getClass() != LinearPalette.class
				|| storage.getSize() != 64) return false;
		int bits = storage.getBits();
		if (bits < 1 || bits > 3) return false;

		long[] words = storage.getRaw();
		if (bits == 1) {
			// The entire section fits in one word. A stale palette slot is common after biome fill.
			long word = words[0];
			int first = (int) word & 1;
			visitor.accept(palette.valueFor(first));
			if (word != 0L && word != -1L) visitor.accept(palette.valueFor(first ^ 1));
		} else {
			// A callback can mutate or resize this container. Finish collecting before the first
			// callback, then resolve each ID lazily against the original palette, like getAll.
			int order = collect(words, bits);
			while (order != 0) {
				visitor.accept(palette.valueFor((order & 15) - 1));
				order >>>= 4;
			}
		}
		return true;
	}

	// At most eight indices. Store index + 1 in each nibble so zero marks the end.
	private static int collect(long[] words, int bits) {
		int stride = Long.SIZE / bits;
		int mask = (1 << bits) - 1;
		int seen = 0, order = 0, shift = 0;
		int remaining = 64;
		for (long word : words) {
			int count = Math.min(remaining, stride);
			for (int i = 0; i < count; i++) {
				int id = (int) word & mask;
				word >>>= bits;
				int flag = 1 << id;
				if ((seen & flag) == 0) {
					seen |= flag;
					order |= (id + 1) << shift;
					shift += 4;
				}
			}
			remaining -= count;
		}
		return order;
	}
}
