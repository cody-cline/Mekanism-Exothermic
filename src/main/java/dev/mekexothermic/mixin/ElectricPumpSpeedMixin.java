package dev.mekexothermic.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.mekexothermic.integration.mekanism.DelayedMachine;
import mekanism.common.tile.machine.TileEntityElectricPump;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TileEntityElectricPump.class, remap = false)
abstract class ElectricPumpSpeedMixin implements DelayedMachine {
    @Shadow public int ticksRequired;

    @Override
    public int mekexothermic$nativeDelay() {
        return ticksRequired;
    }

    @ModifyExpressionValue(method = "onUpdateServer", at = @At(value = "FIELD",
            target = "Lmekanism/common/tile/machine/TileEntityElectricPump;ticksRequired:I"))
    private int mekexothermic$delay(int nativeDelay) {
        return DelayedMachine.delay((TileEntityElectricPump) (Object) this, nativeDelay);
    }

    @ModifyExpressionValue(method = "onUpdateServer", at = @At(value = "FIELD",
            target = "Lmekanism/common/tile/machine/TileEntityElectricPump;outputRate:I"))
    private int mekexothermic$outputRate(int nativeRate) {
        return (int) Math.ceil(nativeRate * DelayedMachine.speed((TileEntityElectricPump) (Object) this, ticksRequired));
    }
}
