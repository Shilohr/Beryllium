package dev.beryllium.mixin;

import dev.beryllium.worldgen.TerrainSampler;
import java.util.function.Supplier;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Expose the generator's actual fluid rule without replacing any generation call. */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class TerrainSamplerMixin implements TerrainSampler.FluidSource {
	@Shadow @Final private Supplier<Aquifer.FluidPicker> globalFluidPicker;

	@Override
	public Aquifer.FluidPicker beryllium$fluidPicker() {
		return globalFluidPicker.get();
	}
}
