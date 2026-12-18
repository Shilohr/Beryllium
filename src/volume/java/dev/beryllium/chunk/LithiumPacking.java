package dev.beryllium.chunk;

import dev.beryllium.mixin.StrategyAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.LongStream;
import net.minecraft.core.IdMapper;
import net.minecraft.util.BitStorage;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.chunk.HashMapPalette;
import net.minecraft.world.level.chunk.LinearPalette;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainerRO.PackedData;
import net.minecraft.world.level.chunk.Strategy;

/** Local-section compaction inside a qualified Lithium serializer. */
public final class LithiumPacking {
	private static final String HASH = "net.caffeinemc.mods.lithium.common.world.chunk.LithiumHashPalette";
	private static final Class<?> BIOMES = Strategy.createForBiomes(new IdMapper<>()).getClass();

	private LithiumPacking() {}

	public static boolean supports(BitStorage storage, Palette<?> palette, Strategy<?> strategy) {
		Class<?> type = palette.getClass();
		if (type != LinearPalette.class && type != HashMapPalette.class && !type.getName().equals(HASH)) return false;
		if (PalettePacking.localStorage(storage, strategy)) return true;
		// 26.4's full-resolution biome palette also has one-, two- and three-bit modes.
		return strategy.getClass() == BIOMES && strategy.entryCount() == 4096
			&& storage.getClass() == SimpleBitStorage.class && storage.getSize() == 4096
			&& storage.getBits() >= 1 && storage.getBits() < 4;
	}

	public static <T> PackedData<T> pack(SimpleBitStorage storage, Palette<T> source, StrategyAccessor strategy) {
		var target = new HashMapPalette<T>(storage.getBits());
		int[] ids = PalettePacking.translate(storage, source, target);
		int count = target.getSize();
		var config = strategy.beryllium$configurationForPaletteSize(count);
		int bits = config.bitsInStorage();
		// Lithium retains the source order (including padding) when its hash
		// palette needs no compaction. Otherwise it writes first-encounter order.
		boolean copy = source.getClass().getName().equals(HASH) && source.getSize() == count
			&& !config.alwaysRepack() && bits == storage.getBits();
		Palette<T> palette = copy ? source : target;
		var entries = new ArrayList<T>(count);
		for (int i = 0; i < count; i++) entries.add(palette.valueFor(i));
		Optional<LongStream> words = Optional.empty();
		if (bits != 0) {
			long[] raw = copy ? storage.getRaw().clone() : PalettePacking.pack(storage, ids, bits).getRaw();
			words = Optional.of(Arrays.stream(raw));
		}
		return new PackedData<>(entries, words);
	}
}
