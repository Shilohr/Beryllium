package dev.beryllium.chunk;

import net.minecraft.util.BitStorage;

/** Before 1.18 even an empty block section was written as 4096 four-bit indices. */
public final class UniformSection {
	private UniformSection() {}

	public static int index(BitStorage storage) {
		if (storage.getClass() != BitStorage.class || storage.getSize() != 4096) return -1;
		long[] words = storage.getRaw();
		if (words.length != 256) return -1;
		int index = (int) words[0] & 15;
		long repeated = 0x1111111111111111L * index;
		for (long word : words) if (word != repeated) return -1;
		return index;
	}
}
