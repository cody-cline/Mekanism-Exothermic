package dev.mekexothermic.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GuiFluidGauge.class, remap = false)
abstract class NativeFluidGaugeMixin {
    @ModifyReturnValue(method = "getScaledLevel", at = @At("RETURN"))
    private int mekexothermic$clampFluidHeight(int pixels) {
        return Math.min(((GuiFluidGauge) (Object) this).getHeight() - 2, pixels);
    }
}
