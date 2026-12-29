package dev.mekexothermic.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.mekexothermic.integration.mekanism.NativeGenerator;
import dev.mekexothermic.upgrade.MachineUpgrades;
import mekanism.common.tile.base.TileEntityMekanism;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {"mekanism.generators.common.tile.TileEntityWindGenerator",
        "com.jerry.meklg.common.tile.generator.TileEntityLargeWindGenerator",
        "com.CompactMekanismMachines.common.tile.TileEntityCompressedWindGenerator"}, remap = false)
abstract class RenewableGenerationBoostMixin implements NativeGenerator.BoostableRenewable {
    @ModifyExpressionValue(method = "onUpdateServer", at = {
            @At(value = "INVOKE", target = "Lmekanism/generators/common/tile/TileEntityWindGenerator;getCurrentGeneration()J"),
            @At(value = "INVOKE", target = "Lcom/jerry/meklg/common/tile/generator/TileEntityLargeWindGenerator;getCurrentGeneration()J"),
            @At(value = "INVOKE", target = "Lcom/CompactMekanismMachines/common/tile/TileEntityCompressedWindGenerator;getCurrentGeneration()J")
    })
    private long mekexothermic$boostNativeProduction(long nativeRate) {
        var tile = (TileEntityMekanism) (Object) this;
        // The native generator has already checked its environment. The insert still goes through the native buffer.
        return nativeRate > 0 && MachineUpgrades.hasInstalledParts(tile)
                ? MachineUpgrades.stats(tile).renewableGeneration(nativeRate) : nativeRate;
    }
}
