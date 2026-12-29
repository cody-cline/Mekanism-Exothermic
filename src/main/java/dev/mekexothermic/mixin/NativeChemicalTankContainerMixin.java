package dev.mekexothermic.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.mekexothermic.integration.mekanism.NativeTankCapacity;
import mekanism.api.Action;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.capabilities.chemical.ChemicalTankChemicalTank;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(value = ChemicalTankChemicalTank.class, targets = "com.jerry.mekextras.common.capabilities.chemical.ExtraChemicalTankChemicalTank", remap = false)
abstract class NativeChemicalTankContainerMixin extends BasicChemicalTank implements NativeTankCapacity.Container {
    @Unique private NativeTankCapacity mekexothermic$capacity;

    protected NativeChemicalTankContainerMixin() {
        super(1, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrue(),
                ChemicalAttributeValidator.DEFAULT, null, null);
    }

    @Override
    public long getCapacity() {
        return mekexothermic$capacity == null ? super.getCapacity() : mekexothermic$capacity.get();
    }

    @Override
    public long mekexothermic$baseCapacity() {
        return super.getCapacity();
    }

    @Override
    public void mekexothermic$setCapacity(NativeTankCapacity capacity) {
        mekexothermic$capacity = capacity;
    }

    @WrapMethod(method = "setStackSize")
    private long mekexothermic$preserveExcessWhileDraining(long amount, Action action, Operation<Long> original) {
        if (mekexothermic$capacity != null && !isEmpty()) {
            long cap = getCapacity();
            long stored = getStored();
            if (amount > cap && (stored > cap || mekexothermic$capacity.onClient())) {
                long retained = mekexothermic$capacity.onClient() ? amount : Math.min(amount, stored);
                if (action.execute() && retained != stored) setStackUnchecked(getStack().copyWithAmount(retained));
                return retained;
            }
        }
        return original.call(amount, action);
    }
}
