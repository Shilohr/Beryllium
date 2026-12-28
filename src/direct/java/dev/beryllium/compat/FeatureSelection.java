package dev.beryllium.compat;

/** Immutable 26.x startup decisions. Mixin classes must not be loaded during selection. */
record FeatureSelection(Decision packing, Decision shutdown, Decision biomeBuffers, Decision climateKeys,
		Decision densityReuse, Decision splineInputs, Terrain terrain, Decision structureQueries,
		Decision featurePlacement, Decision terrainBatches, Decision mixedPacking, Decision biomeEnumeration,
		Decision trackingDifference, Decision fillHeightmaps, Decision generationClaims, Decision clientSkyLight,
		ClimateIndex climateIndex) {
	record Terrain(Decision noiseCells, Decision perlinBands, Decision materialSequences,
			Decision biomeLookup, Decision aquiferRanking) {}

	record ClimateIndex(Decision order, Decision bounds, Decision layout) {
		boolean needsNode() {
			return order == Decision.BERYLLIUM || bounds == Decision.BERYLLIUM;
		}
	}

	enum Decision {
		BERYLLIUM("Beryllium"),
		LITHIUM("deferred to Lithium settings"),
		LITHIUM_LOCAL("Beryllium for local palettes when Lithium serialization is enabled"),
		VANADIUM("Vanadium"),
		UNAVAILABLE("not part of this engine"),
		UNQUALIFIED("compatibility fallback"),
		DISABLED("disabled by configuration");

		final String description;

		Decision(String description) {
			this.description = description;
		}
	}

	static Decision selectPacking(boolean lithium, boolean enabled) {
		// Lithium replaces pack. Never apply the vanilla reencoding hooks to that method.
		if (lithium) return Decision.LITHIUM;
		return enabled ? Decision.BERYLLIUM : Decision.DISABLED;
	}

	static Decision selectMixedPacking(boolean lithium, boolean enabled, boolean qualified) {
		if (lithium && enabled && qualified) return Decision.LITHIUM_LOCAL;
		return selectReuse(enabled, qualified);
	}

	static Decision selectShutdown(boolean vanadium, boolean enabled) {
		// Vanadium already fixes the same shutdown race.
		if (vanadium) return Decision.VANADIUM;
		return enabled ? Decision.BERYLLIUM : Decision.DISABLED;
	}

	static Decision selectReuse(boolean enabled, boolean qualified) {
		if (!enabled) return Decision.DISABLED;
		return qualified ? Decision.BERYLLIUM : Decision.UNQUALIFIED;
	}

	boolean shouldApply(String mixinClassName) {
		return switch (mixinClassName) {
			case "dev.beryllium.mixin.PalettedContainerMixin" -> packing == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.StrategyAccessor" -> packing == Decision.BERYLLIUM
				|| mixedPacking == Decision.LITHIUM_LOCAL;
			case "dev.beryllium.mixin.LithiumPackingMixin" -> packing == Decision.LITHIUM
				&& mixedPacking == Decision.LITHIUM_LOCAL;
			case "dev.beryllium.mixin.MixedPaletteMixin" -> packing == Decision.BERYLLIUM && mixedPacking == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.BiomeEnumerationMixin" -> biomeEnumeration == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.TrackingDifferenceMixin" -> trackingDifference == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.FillHeightmapsMixin" -> fillHeightmaps == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.GenerationClaimMixin" -> generationClaims == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.ClientSkyLightMixin" -> clientSkyLight == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.ShutdownTaskMixin" -> shutdown == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.BiomeFillMixin",
				"dev.beryllium.mixin.BiomeBufferMixin" -> biomeBuffers == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.ClimateParameterListMixin",
				"dev.beryllium.mixin.ClimateTreeMixin" -> climateKeys == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.ClimateNodeAccessor" -> climateIndex.needsNode();
			case "dev.beryllium.mixin.ClimateOrderMixin" -> climateIndex.order == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.ClimateBoundsMixin" -> climateIndex.bounds == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.ClimateLayoutMixin" -> climateIndex.layout == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.BiomeSearchMixin" -> densityReuse == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.NoiseCellMixin" -> terrain.noiseCells == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.PerlinBandsMixin",
				"dev.beryllium.mixin.SmearedPerlinBandsMixin" -> terrain.perlinBands == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.MaterialSequenceMixin" -> terrain.materialSequences == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.BiomeFiddleMixin",
				"dev.beryllium.mixin.BiomeCornersMixin" -> terrain.biomeLookup == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.AquiferRankingMixin" -> terrain.aquiferRanking == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.TerrainSamplerMixin" -> terrainBatches == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.ChunkHeightAccessor" ->
				structureQueries == Decision.BERYLLIUM || fillHeightmaps == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.StructureSetMixin",
				"dev.beryllium.mixin.StructureQueryMixin" -> structureQueries == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.ChamberPlacementMixin",
				"dev.beryllium.mixin.JigsawRowsMixin",
				"dev.beryllium.mixin.JigsawSpaceMixin",
				"dev.beryllium.mixin.MonumentWaterMixin",
				"dev.beryllium.mixin.TemplateRotationMixin",
				"dev.beryllium.mixin.TemplateSourceMixin",
				"dev.beryllium.mixin.TemplatePaletteMixin" -> Platform.FABRIC && structureQueries == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.FeaturePlacementMixin",
				"dev.beryllium.mixin.GeodePointsMixin",
				"dev.beryllium.mixin.OreTargetsMixin" -> featurePlacement == Decision.BERYLLIUM;
			case "dev.beryllium.mixin.SplineSamplerMixin",
				"dev.beryllium.mixin.SplinePointMixin",
				"dev.beryllium.mixin.SplineBufferMixin" -> splineInputs == Decision.BERYLLIUM;
			default -> throw new IllegalArgumentException("Unclassified Beryllium mixin: " + mixinClassName);
		};
	}
}
