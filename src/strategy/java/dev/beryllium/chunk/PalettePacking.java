package dev.beryllium.chunk;

import java.util.Arrays;
import net.minecraft.util.BitStorage;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.chunk.HashMapPalette;
import net.minecraft.world.level.chunk.LinearPalette;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PaletteResize;
import net.minecraft.world.level.chunk.Strategy;

/** Translate local palette indices without expanding a whole section into an int array. */
public final class PalettePacking {
	/** Only containers with the paired storage constructor hook may use compact indices. */
	public interface Enabled {}

	private PalettePacking() {}

	public static boolean supports(BitStorage storage, Palette<?> source, Palette<?> target, Strategy<?> strategy) {
		// The second read of storage must not cross a callback into a custom strategy or palette.
		return target.getClass() == HashMapPalette.class
			&& (source.getClass() == LinearPalette.class || source.getClass() == HashMapPalette.class)
			&& localStorage(storage, strategy);
	}

	static boolean localStorage(BitStorage storage, Strategy<?> strategy) {
		if (storage.getClass() != SimpleBitStorage.class) return false;
		int bits = storage.getBits();
		return (PaletteStrategies.full(strategy) && storage.getSize() == 4096 && bits >= 4 && bits <= 8)
			|| (strategy.getClass() == PaletteStrategies.QUART && storage.getSize() == 64 && bits >= 1 && bits <= 3);
	}

	public static <T> int[] translate(SimpleBitStorage storage, Palette<T> source, Palette<T> target) {
		int bits = storage.getBits();
		int[] ids = new int[1 << bits];
		Arrays.fill(ids, -1);
		PaletteResize<T> resize = PaletteResize.noResizeExpected();
		// Scan order determines both the serialized palette and its width. Never visit unused entries.
		long[] words = storage.getRaw();
		int stride = Long.SIZE / bits;
		int remaining = storage.getSize();
		for (int i = 0; i < words.length; i++, remaining -= stride) {
			long raw = words[i];
			// A repeated word (including a shorter final one) cannot introduce another index.
			if (i > 0 && raw == words[i - 1]) continue;
			int count = Math.min(stride, remaining);
			for (int j = 0; j < count; j++) {
				int index = (int) raw & (ids.length - 1);
				if (ids[index] == -1) ids[index] = target.idFor(source.valueFor(index), resize);
				raw >>>= bits;
			}
		}
		return ids;
	}

	public static SimpleBitStorage pack(SimpleBitStorage source, int[] ids, int bits) {
		int size = source.getSize();
		var result = new SimpleBitStorage(bits, size);
		long[] output = result.getRaw();
		int perWord = Long.SIZE / bits;
		if (bits == source.getBits() && unchanged(ids)) {
			// Even in scan order the input may have dirty padding. The stream must own its words.
			long mask = -1L >>> (Long.SIZE - perWord * bits);
			long[] input = source.getRaw();
			for (int i = 0; i < output.length; i++) output[i] = input[i] & mask;
			int tail = size % perWord;
			if (tail != 0) output[output.length - 1] &= (1L << (tail * bits)) - 1;
			return result;
		}

		// Neither format splits a value across words. Input and output may have different strides.
		int inputBits = source.getBits();
		int stride = Long.SIZE / inputBits;
		int mask = ids.length - 1;
		int word = 0, shift = 0;
		long packed = 0;
		long[] input = source.getRaw();
		for (int i = 0; i < input.length; i++, size -= stride) {
			long raw = input[i];
			if (bits == inputBits && i > 0 && size >= stride && raw == input[i - 1]) {
				output[i] = output[i - 1];
				word++;
				continue;
			}
			int count = Math.min(stride, size);
			for (int j = 0; j < count; j++) {
				packed |= (long) ids[(int) raw & mask] << shift;
				raw >>>= inputBits;
				shift += bits;
				if (shift == perWord * bits) {
					output[word++] = packed;
					packed = 0;
					shift = 0;
				}
			}
		}
		if (shift != 0) output[word] = packed;
		return result;
	}

	private static boolean unchanged(int[] ids) {
		for (int i = 0; i < ids.length; i++) {
			if (ids[i] != -1 && ids[i] != i) return false;
		}
		return true;
	}
}
