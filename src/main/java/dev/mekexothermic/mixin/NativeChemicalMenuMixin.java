package dev.mekexothermic.mixin;

import dev.mekexothermic.integration.mekanism.AugmentableChemicalTank;
import dev.mekexothermic.integration.mekanism.AugmentableFluidTank;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.tile.base.TileEntityMekanism;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityMekanism.class, remap = false)
abstract class NativeChemicalMenuMixin {
    @Inject(method = "addContainerTrackers(Lmekanism/common/inventory/container/MekanismContainer;)V", at = @At("TAIL"))
    private void mekexothermic$syncProcessingTankCapacity(MekanismContainer menu, CallbackInfo callback) {
        var host = (TileEntityMekanism) (Object) this;
        for (var tank : host.getChemicalTanks(null)) {
            if (tank instanceof AugmentableChemicalTank augmented) {
                augmented.trackCapacity(menu);
            }
        }
        for (var tank : host.getFluidTanks(null)) {
            if (tank instanceof AugmentableFluidTank augmented) {
                augmented.trackCapacity(menu);
            }
        }
    }
}
