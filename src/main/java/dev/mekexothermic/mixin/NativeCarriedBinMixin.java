package dev.mekexothermic.mixin;

import dev.mekexothermic.integration.mekanism.NativeBinStorage;
import dev.mekexothermic.integration.mekanism.NativeStorageHolding;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.common.attachments.containers.item.AttachedItems;
import mekanism.common.attachments.containers.item.ComponentBackedBinInventorySlot;
import mekanism.common.attachments.containers.item.ComponentBackedInventorySlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = ComponentBackedBinInventorySlot.class, targets = "com.jerry.mekextras.common.attachments.containers.item.ExtraComponentBackedBinInventorySlot", remap = false)
abstract class NativeCarriedBinMixin extends ComponentBackedInventorySlot {
    @Unique private NativeBinStorage.Tier mekexothermic$tier;

    protected NativeCarriedBinMixin(ItemStack owner, int slot, BiPredicate<ItemStack, AutomationType> extract,
          BiPredicate<ItemStack, AutomationType> insert, Predicate<ItemStack> valid) {
        super(owner, slot, extract, insert, valid);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void mekexothermic$useItemTier(ItemStack bin, int index, @Coerce Object tier, CallbackInfo callback) {
        if (NativeStorageHolding.kind(bin.getItem()) == NativeStorageHolding.Kind.BIN) mekexothermic$tier = (NativeBinStorage.Tier) tier;
    }

    @Override
    public int getLimit(ItemStack stack) {
        return mekexothermic$tier == null ? super.getLimit(stack) : NativeBinStorage.carried(attachedTo, mekexothermic$tier.getStorage());
    }

    @Override
    public int growStack(int delta, Action action) {
        if (mekexothermic$tier != null && delta > 0) delta = Math.min(delta, Math.max(0, getLimit(getStack()) - getCount()));
        return super.growStack(delta, action);
    }

    @Inject(method = "setStackSize", at = @At("HEAD"), cancellable = true)
    private void mekexothermic$retainExcess(AttachedItems attached, ItemStack current, int requested, Action action, CallbackInfoReturnable<Integer> callback) {
        if (mekexothermic$tier == null) return;
        int retained = Math.min(requested, current.getCount());
        if (retained > getLimit(current)) {
            if (action.execute() && retained < current.getCount()) setContents(attached, current.copyWithCount(retained));
            callback.setReturnValue(retained);
        }
    }
}
