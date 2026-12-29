package dev.mekexothermic.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mekexothermic.integration.mekanism.NativeGenerator;
import dev.mekexothermic.upgrade.MachineUpgrades;
import mekanism.common.tile.base.TileEntityMekanism;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {"jp.example.mekanismgizmo.block.WindFusionBlockEntity", "jp.example.mekanismgizmo.block.HeatFusionBlockEntity"}, remap = false)
abstract class GizmoGeneratorMixin implements NativeGenerator.OutputLimit {
    @Override
    @Invoker(value = "getMaxOutput", remap = false)
    public abstract long mekexothermic$maxOutput();

    @ModifyReturnValue(method = "getMaxOutput", at = @At("RETURN"))
    private long mekexothermic$boostOutput(long nativeRate) {
        return MachineUpgrades.generatorExportRate((TileEntityMekanism) (Object) this, nativeRate);
    }
}
