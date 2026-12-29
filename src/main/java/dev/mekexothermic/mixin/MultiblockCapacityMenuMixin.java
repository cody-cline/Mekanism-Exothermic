package dev.mekexothermic.mixin;

import dev.mekexothermic.integration.mekanism.MultiblockCapacities;
import dev.mekexothermic.integration.mekanism.MultiblockGeneratorSupport;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.tile.prefab.TileEntityMultiblock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityMultiblock.class, remap = false)
abstract class MultiblockCapacityMenuMixin {
    @Inject(method = "addContainerTrackers", at = @At("TAIL"))
    private void mekexothermic$trackSharedCapacities(MekanismContainer menu, CallbackInfo ci) {
        var tile = (TileEntityMultiblock<?>) (Object) this;
        if (MultiblockGeneratorSupport.isPart(tile)) {
            MultiblockCapacities.track(tile.getMultiblock(), menu);
        }
    }
}
