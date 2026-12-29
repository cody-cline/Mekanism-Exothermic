package dev.mekexothermic.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mekexothermic.integration.mekanism.MekanismMachineSupport;
import dev.mekexothermic.integration.mekanism.NativeCubeEnergy;
import dev.mekexothermic.integration.mekanism.NativeStorageHolding;
import mekanism.api.IConfigCardAccess;
import mekanism.api.IContentsListener;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.tile.TileEntityEnergyCube;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = TileEntityEnergyCube.class, targets = "com.jerry.mekextras.common.tile.TileEntityExtraEnergyCube", remap = false)
abstract class NativeEnergyCubeMixin implements IConfigCardAccess {
    @Unique private NativeCubeEnergy mekexothermic$boundEnergy;

    @Override
    public boolean isConfigurationDataCompatible(Block source) {
        Block target = getConfigurationDataType();
        return target == source || NativeStorageHolding.supportsEnergyCube(target.asItem())
                && NativeStorageHolding.supportsEnergyCube(source.asItem());
    }

    @ModifyExpressionValue(method = "onUpdateServer", at = @At(value = "INVOKE",
            target = "Lmekanism/common/util/MekanismUtils;getScale(FLmekanism/api/energy/IEnergyContainer;)F"))
    private float mekexothermic$clampEnergyRenderScale(float scale) {
        return Math.min(1, scale);
    }

    @ModifyReturnValue(method = "getRedstoneLevel", at = @At("RETURN"))
    private int mekexothermic$clampComparator(int power) {
        return Math.min(15, power);
    }

    @Inject(method = "getInitialEnergyContainers", at = @At("RETURN"))
    private void mekexothermic$bindNativeBuffer(IContentsListener listener, CallbackInfoReturnable<IEnergyContainerHolder> callback) {
        var cube = (TileEntityMekanism) (Object) this;
        if (MekanismMachineSupport.isNativeEnergyCube(cube)) {
            var containers = callback.getReturnValue().getEnergyContainers(null);
            if (containers.size() == 1 && containers.getFirst() instanceof NativeCubeEnergy energy) {
                energy.bind(cube);
                mekexothermic$boundEnergy = energy;
            }
        }
    }

    @ModifyReturnValue(method = "lambda$new$0", at = @At("RETURN"))
    private long mekexothermic$scaleCableTransfer(long nativeRate) {
        return mekexothermic$boundEnergy == null ? nativeRate : mekexothermic$boundEnergy.outputRate(nativeRate);
    }
}
