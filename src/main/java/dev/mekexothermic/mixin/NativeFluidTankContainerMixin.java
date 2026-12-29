package dev.mekexothermic.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.mekexothermic.integration.mekanism.NativeStorageHolding;
import dev.mekexothermic.integration.mekanism.NativeTankCapacity;
import mekanism.api.Action;
import mekanism.common.capabilities.fluid.BasicFluidTank;
import mekanism.common.capabilities.fluid.FluidTankFluidTank;
import mekanism.common.inventory.container.MekanismContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(value = FluidTankFluidTank.class, targets = "com.jerry.mekextras.common.capabilities.fluid.ExtraFluidTankFluidTank", remap = false)
abstract class NativeFluidTankContainerMixin extends BasicFluidTank implements NativeTankCapacity.Container, NativeStorageHolding.FluidCapacityTracker {
    @Unique private NativeTankCapacity mekexothermic$capacity;

    protected NativeFluidTankContainerMixin() {
        super(1, (stack, automation) -> true, (stack, automation) -> true, stack -> true, null);
    }

    @Override
    public int getCapacity() {
        return mekexothermic$capacity == null ? super.getCapacity() : (int) mekexothermic$capacity.get();
    }

    @Override
    public long mekexothermic$baseCapacity() {
        return super.getCapacity();
    }

    @Override
    public void mekexothermic$setCapacity(NativeTankCapacity capacity) {
        mekexothermic$capacity = capacity;
    }

    @Override
    public void trackHoldingCapacity(MekanismContainer container) {
        if (mekexothermic$capacity != null) mekexothermic$capacity.track(container);
    }

    @WrapMethod(method = "setStackSize")
    private int mekexothermic$preserveExcessWhileDraining(int amount, Action action, Operation<Integer> original) {
        if (mekexothermic$capacity != null && !isEmpty()) {
            int capacity = getCapacity();
            int stored = getFluidAmount();
            if (amount > capacity && (stored > capacity || mekexothermic$capacity.onClient())) {
                int retained = mekexothermic$capacity.onClient() ? amount : Math.min(amount, stored);
                if (action.execute() && retained != stored) {
                    setStackUnchecked(getFluid().copyWithAmount(retained));
                }
                return retained;
            }
        }
        return original.call(amount, action);
    }
}
