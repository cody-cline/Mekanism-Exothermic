package dev.mekexothermic.integration.mekanism;

import dev.mekexothermic.item.ExothermicItems;
import mekanism.api.inventory.IInventorySlot;
import net.minecraft.world.item.ItemStack;

public interface NativeSealableSlot {
    void mekexothermic$enableSeal();

    boolean mekexothermic$supportsSeal();

    static boolean isSeal(ItemStack stack) {
        return stack.is(ExothermicItems.SLOT_SEAL.get());
    }

    static boolean sealed(IInventorySlot slot, ItemStack stack) {
        return slot instanceof NativeSealableSlot input && input.mekexothermic$supportsSeal() && isSeal(stack);
    }
}
