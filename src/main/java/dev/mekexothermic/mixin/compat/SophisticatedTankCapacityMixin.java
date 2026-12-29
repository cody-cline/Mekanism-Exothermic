package dev.mekexothermic.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mekexothermic.integration.sophisticatedstorage.SophisticatedHolding;
import dev.mekexothermic.item.Holding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedstorage.block.TankStorageWrapper", remap = false)
abstract class SophisticatedTankCapacityMixin {
    @ModifyReturnValue(method = "getStackMultiplier", at = @At("RETURN"))
    private double mekexothermic$scaleNativeTankCapacity(double nativeMultiplier) {
        var wrapper = (SophisticatedHolding.Wrapper) this;
        return nativeMultiplier * Holding.capacityMultiplier(wrapper.mekexothermic$holding());
    }
}
