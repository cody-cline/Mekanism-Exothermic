package dev.mekexothermic.mixin.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.mekexothermic.integration.mekanism.AugmentableGeneratorBuffer;
import dev.mekexothermic.integration.mekanism.NativeGenerator;
import java.util.function.LongSupplier;
import mekanism.api.IContentsListener;
import mekanism.common.capabilities.energy.VariableCapacityEnergyContainer;
import mekanism.common.tile.base.TileEntityMekanism;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.rafaellopes.compactfusiontweaks.common.tile.TileEntityCompactNaquadah", remap = false)
abstract class CompactNaquadahEnergyMixin implements NativeGenerator {
    @WrapOperation(method = "getInitialEnergyContainers", at = @At(value = "INVOKE",
            target = "Lmekanism/common/capabilities/energy/VariableCapacityEnergyContainer;output(Ljava/util/function/LongSupplier;Lmekanism/api/IContentsListener;)Lmekanism/common/capabilities/energy/VariableCapacityEnergyContainer;"))
    private VariableCapacityEnergyContainer mekexothermic$expandOutputBuffer(LongSupplier capacity, IContentsListener listener,
            Operation<VariableCapacityEnergyContainer> original) {
        return new AugmentableGeneratorBuffer((TileEntityMekanism) (Object) this, capacity, listener);
    }
}
