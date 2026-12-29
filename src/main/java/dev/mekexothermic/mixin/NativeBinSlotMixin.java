package dev.mekexothermic.mixin;

import dev.mekexothermic.integration.mekanism.NativeBinStorage;
import java.util.function.Predicate;
import mekanism.api.Action;
import mekanism.api.IContentsListener;
import mekanism.common.inventory.slot.BasicInventorySlot;
import mekanism.common.inventory.slot.BinInventorySlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = BinInventorySlot.class, targets = "com.jerry.mekextras.common.inventory.slot.ExtraBinInventorySlot", remap = false)
abstract class NativeBinSlotMixin extends BasicInventorySlot implements NativeBinStorage.Slot {
    @Unique private NativeBinStorage mekexothermic$storage;

    protected NativeBinSlotMixin(Predicate<ItemStack> extract, Predicate<ItemStack> insert, Predicate<ItemStack> valid,
          IContentsListener listener, int x, int y) {
        super(extract, insert, valid, listener, x, y);
    }

    @Override public void mekexothermic$bind(NativeBinStorage storage) { mekexothermic$storage = storage; }
    @Override public int mekexothermic$baseLimit() { return super.getLimit(ItemStack.EMPTY); }

    @Override
    public int getLimit(ItemStack stack) {
        return mekexothermic$storage == null ? super.getLimit(stack) : mekexothermic$storage.capacity();
    }

    @Override
    public int growStack(int delta, Action action) {
        if (mekexothermic$storage != null && delta > 0) delta = Math.min(delta, Math.max(0, getLimit(getStack()) - getCount()));
        return super.growStack(delta, action);
    }

    @Inject(method = "setStackSize", at = @At("HEAD"), cancellable = true)
    private void mekexothermic$retainExcess(int requested, Action action, CallbackInfoReturnable<Integer> callback) {
        if (mekexothermic$storage == null) return;
        int retained = Math.min(requested, getCount());
        if (retained > getLimit(getStack())) {
            if (action.execute() && retained < getCount()) setStackUnchecked(getStack().copyWithCount(retained));
            callback.setReturnValue(retained);
        }
    }
}
