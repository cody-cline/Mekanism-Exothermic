package dev.mekexothermic.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mekexothermic.integration.mekanism.NativeGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {"mekanism.generators.common.tile.TileEntityWindGenerator", "com.jerry.meklg.common.tile.generator.TileEntityLargeWindGenerator",
        "fr.iglee42.emgenerators.tile.TileEntityTieredWindGenerator", "com.CompactMekanismMachines.common.tile.TileEntityCompressedWindGenerator"}, remap = false)
abstract class WindGenerationReadingMixin {
    @ModifyReturnValue(method = "getCurrentGeneration", at = @At("RETURN"))
    private long mekexothermic$displayAfterTierMultiplier(long nominal) {
        return ((NativeGenerator.Wind) this).mekexothermic$displayWindProduction(nominal);
    }
}
