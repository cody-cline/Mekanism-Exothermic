package dev.mekexothermic.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.mekexothermic.integration.mekanism.DelayedMachine;
import mekanism.common.tile.machine.TileEntityFluidicPlenisher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TileEntityFluidicPlenisher.class, remap = false)
abstract class FluidicPlenisherSpeedMixin implements DelayedMachine {
    @Shadow public int ticksRequired;

    @Override
    public int mekexothermic$nativeDelay() {
        return ticksRequired;
    }

    @ModifyExpressionValue(method = "onUpdateServer", at = @At(value = "FIELD",
            target = "Lmekanism/common/tile/machine/TileEntityFluidicPlenisher;ticksRequired:I"))
    private int mekexothermic$delay(int nativeDelay) {
        return DelayedMachine.delay((TileEntityFluidicPlenisher) (Object) this, nativeDelay);
    }
}
