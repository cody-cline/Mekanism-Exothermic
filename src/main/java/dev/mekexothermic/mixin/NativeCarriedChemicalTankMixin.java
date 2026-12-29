package dev.mekexothermic.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mekexothermic.integration.mekanism.NativeStorageHolding;
import dev.mekexothermic.integration.mekanism.NativeTankCapacity;
import dev.mekexothermic.item.Holding;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.attachments.containers.ComponentBackedContainer;
import mekanism.common.attachments.containers.chemical.AttachedChemicals;
import mekanism.common.attachments.containers.chemical.ComponentBackedChemicalTank;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ComponentBackedChemicalTank.class, remap = false)
abstract class NativeCarriedChemicalTankMixin extends ComponentBackedContainer<ChemicalStack, AttachedChemicals> {
    protected NativeCarriedChemicalTankMixin(ItemStack attachedTo, int containerIndex) {
        super(attachedTo, containerIndex);
    }

    @ModifyReturnValue(method = "getCapacity", at = @At("RETURN"))
    private long mekexothermic$carriedCapacity(long capacity) {
        if (mekexothermic$isStorageTank()) {
            return NativeTankCapacity.carried(attachedTo, capacity);
        }
        return attachedTo.is(Holding.NATIVE_EQUIPMENT) ? Holding.capacity(attachedTo, capacity) : capacity;
    }

    @ModifyExpressionValue(method = "setStackSize(Lmekanism/common/attachments/containers/chemical/AttachedChemicals;Lmekanism/api/chemical/ChemicalStack;JLmekanism/api/Action;)J",
            at = @At(value = "INVOKE", target = "Lmekanism/common/attachments/containers/chemical/ComponentBackedChemicalTank;getCapacity()J"))
    private long mekexothermic$preserveExcessWhileDraining(long capacity, AttachedChemicals data, ChemicalStack stored) {
        return mekexothermic$isStorageTank() || attachedTo.is(Holding.NATIVE_EQUIPMENT) ? Math.max(capacity, stored.getAmount()) : capacity;
    }

    @Unique
    private boolean mekexothermic$isStorageTank() {
        return NativeStorageHolding.kind(attachedTo.getItem()) == NativeStorageHolding.Kind.CHEMICAL;
    }
}
