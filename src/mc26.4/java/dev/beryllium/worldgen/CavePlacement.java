package dev.beryllium.worldgen;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.blockpredicates.HasSturdyFacePredicate;
import net.minecraft.world.level.levelgen.blockpredicates.MatchingBlockTagPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.MatchingBlocksPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.SolidPredicate;
import net.minecraft.world.level.levelgen.feature.BlockColumnFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.RandomBooleanSelectorFeature;
import net.minecraft.world.level.levelgen.feature.SequenceFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.VegetationPatchFeature;
import net.minecraft.world.level.levelgen.heightproviders.TrapezoidHeight;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

/** Check the sections reachable by an ore or a vertical cave search after its position draws. */
public final class CavePlacement implements Predicate<Holder<Biome>> {
	private final PlacementContext context;
	private final PlacedFeature feature;
	private final ProtoChunk chunk;
	private final byte[] support;
	private boolean placed;

	private CavePlacement(PlacementContext context, ProtoChunk chunk) {
		this.context = context;
		feature = context.topFeature().orElseThrow();
		this.chunk = chunk;
		support = new byte[chunk.getSectionsCount()];
	}

	/** Null delegates the entire chain to the ordinary placement stack, before any draws. */
	public static Boolean tryPlace(PlacementContext context, Feature target, List<PlacementModifier> modifiers,
			RandomSource random, BlockPos origin) {
		if (!FeatureCursor.immutable(modifiers)) return null;
		int size = modifiers.size();
		if ((size != 4 && size != 6 && size != 8)
				|| !(modifiers.getFirst() instanceof CountPlacement count)
				|| modifiers.get(1) != InSquarePlacement.spread()
				|| !(modifiers.get(2) instanceof HeightRangePlacement height)
				|| (height.height().getClass() != UniformHeight.class && height.height().getClass() != TrapezoidHeight.class)
				|| modifiers.getLast() != BiomeFilter.biome()
				|| context.topFeature().isEmpty() || context.level().getClass() != WorldGenRegion.class
				|| context.generator().getClass() != NoiseBasedChunkGenerator.class
				|| (origin.getX() & 15) != 0 || (origin.getZ() & 15) != 0) return null;

		if (!supported(target, modifiers, count)) return null;
		var region = (WorldGenRegion) context.level();
		var center = region.getCenter();
		if (origin.getX() != center.getMinBlockX() || origin.getZ() != center.getMinBlockZ()) return null;
		var chunk = region.getChunk(center.x(), center.z());
		if (chunk.getClass() != ProtoChunk.class) return null;

		var pass = new CavePlacement(context, (ProtoChunk) chunk);
		Consumer<BlockPos> place = pos -> pass.placed |= target.place(region, context.generator(), random, pos);
		Consumer<BlockPos> finish = pos -> BiomeFilter.biome().modify(context, random, pos, place);
		Consumer<BlockPos> check;
		if (size == 4) {
			check = pos -> {
				if (pass.possible(pos, 0, 0)) finish.accept(pos);
			};
		} else {
			var scan = (EnvironmentScanPlacement) modifiers.get(size - 3);
			var offset = (OffsetPlacement) modifiers.get(size - 2);
			int dy = ((ConstantInt) offset.y()).value();
			int end = dy + scan.directionOfSearch().getStepY() * scan.maxSteps();
			int low = Math.min(dy, end), high = Math.max(dy, end);
			Consumer<BlockPos> move = pos -> offset.modify(context, random, pos, finish);
			Consumer<BlockPos> search = pos -> {
				if (pass.possible(pos, low, high)) scan.modify(context, random, pos, move);
			};
			if (size == 8) {
				// Snow and ice crystals scatter each group before scanning. Draw
				// every offset, including those that land in neighboring chunks.
				var repeat = (CountPlacement) modifiers.get(3);
				var spread = (OffsetPlacement) modifiers.get(4);
				Consumer<BlockPos> scatter = pos -> spread.modify(context, random, pos, search);
				check = pos -> repeat.modify(context, random, pos, scatter);
			} else {
				check = search;
			}
		}
		// Finish each draw's entire chain (including any feature RNG) before drawing the next.
		Consumer<BlockPos> sample = pos -> height.modify(context, random, pos, check);
		count.modify(context, random, origin, pos -> InSquarePlacement.spread().modify(context, random, pos, sample));
		return pass.placed;
	}

	private static boolean supported(Feature feature, List<PlacementModifier> modifiers, CountPlacement count) {
		int size = modifiers.size();
		var type = feature.getClass();
		if (size == 8) {
			if (type != SimpleBlockFeature.class || !(count.count() instanceof UniformInt)
					|| !(modifiers.get(3) instanceof CountPlacement repeat)
					|| !(repeat.count() instanceof ConstantInt) || !(modifiers.get(4) instanceof OffsetPlacement)) return false;
		} else {
			if (!(count.count() instanceof ConstantInt fixed) || fixed.value() < 4) return false;
			// Ice-cave ores wrap the ore and its surroundings in a sequence.
			if (size == 4) return type == OreFeature.class || type == SequenceFeature.class;
			if (type != VegetationPatchFeature.class && type != BlockColumnFeature.class
					&& type != RandomBooleanSelectorFeature.class && type != SimpleBlockFeature.class) return false;
		}
		if (!(modifiers.get(size - 3) instanceof EnvironmentScanPlacement scan)
				|| !(modifiers.get(size - 2) instanceof OffsetPlacement offset)) return false;
		var target = scan.targetCondition().getClass();
		return scan.maxSteps() == (size == 8 ? 32 : 12) && scan.directionOfSearch().getStepY() != 0
			&& scan.allowedSearchCondition().getClass() == MatchingBlockTagPredicate.class
			&& (target == SolidPredicate.class || target == HasSturdyFacePredicate.class || target == MatchingBlocksPredicate.class)
			&& offset.x() instanceof ConstantInt x && x.value() == 0
			&& offset.z() instanceof ConstantInt z && z.value() == 0
			&& offset.y() instanceof ConstantInt y && y.value() == -scan.directionOfSearch().getStepY();
	}

	private boolean possible(BlockPos pos, int low, int high) {
		// Only the center palette was inspected. Keep every off-center scan.
		if (!chunk.getPos().contains(pos)) return true;
		// Match ChunkAccess.getBiome's height clamp. A 32-step scan can
		// reach a third section, even when neither endpoint can match.
		int first = section(pos.getY() + low);
		int last = section(pos.getY() + high);
		for (int i = first; i <= last; i++) {
			if (support[i] == 0) support[i] = (byte) (chunk.getSection(i).getBiomes().maybeHas(this) ? 1 : -1);
			if (support[i] > 0) return true;
		}
		return false;
	}

	private int section(int y) {
		return chunk.getSectionIndex(Math.clamp(y, chunk.getMinY(), chunk.getMaxY()));
	}

	@Override
	public boolean test(Holder<Biome> biome) {
		return context.generator().getBiomeGenerationSettings(biome).hasFeature(feature);
	}
}
