package dev.mekexothermic.mixin;

import dev.mekexothermic.integration.mekanism.NativeSealableSlot;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.common.inventory.slot.BasicInventorySlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BasicInventorySlot.class, remap = false)
abstract class NativeSealSlotMixin implements NativeSealableSlot {
    @Shadow
    protected ItemStack current;

    @Unique
    private boolean mekexothermic$supportsSeal;

    @Override
    public void mekexothermic$enableSeal() {
        mekexothermic$supportsSeal = true;
    }

    @Override
    public boolean mekexothermic$supportsSeal() {
        return mekexothermic$supportsSeal;
    }

    @Inject(method = "isItemValidForInsertion", at = @At("HEAD"), cancellable = true)
    private void mekexothermic$permitOnlyManualSeals(ItemStack stack, AutomationType source, CallbackInfoReturnable<Boolean> callback) {
        if (!mekexothermic$supportsSeal) {
            return;
        }
        if (NativeSealableSlot.isSeal(stack)) {
            callback.setReturnValue(source == AutomationType.MANUAL && current.isEmpty());
        } else if (NativeSealableSlot.isSeal(current)) {
            callback.setReturnValue(false);
        }
    }

    @Inject(method = "extractItem", at = @At("HEAD"), cancellable = true)
    private void mekexothermic$keepSealInSlot(int amount, Action action, AutomationType source, CallbackInfoReturnable<ItemStack> callback) {
        if (mekexothermic$supportsSeal && source != AutomationType.MANUAL && NativeSealableSlot.isSeal(current)) {
            callback.setReturnValue(ItemStack.EMPTY);
        }
    }
}
