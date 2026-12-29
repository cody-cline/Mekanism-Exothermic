package dev.mekexothermic.mixin.compat;

import dev.mekexothermic.integration.sophisticatedstorage.SophisticatedHolding;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.stack.StackUpgradeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper", remap = false)
abstract class SophisticatedBackpackHoldingMixin implements SophisticatedHolding.SlotCapacity {
    @Shadow private InventoryHandler handler;
    @Shadow public abstract ItemStack getBackpack();

    @Unique private ItemEnchantments mekexothermic$appliedHolding = ItemEnchantments.EMPTY;

    @Override
    public ItemEnchantments mekexothermic$holding() {
        var backpack = getBackpack();
        return backpack.is(SophisticatedHolding.BACKPACKS) ? backpack.getEnchantments() : ItemEnchantments.EMPTY;
    }

    @Inject(method = {"getInventoryHandler", "getInventoryForInputOutput", "getInventoryForUpgradeProcessing"}, at = @At("RETURN"))
    private void mekexothermic$refreshAfterEnchanting(CallbackInfoReturnable<?> cir) {
        // Automation and upgrades can reuse a filtered handler without reopening the backpack.
        var inventory = handler;
        if (inventory == null) {
            return;
        }
        var enchantments = mekexothermic$holding();
        if (enchantments != mekexothermic$appliedHolding) {
            mekexothermic$appliedHolding = enchantments;
            int limit = StackUpgradeItem.getInventorySlotLimit((IStorageWrapper) (Object) this);
            if (limit != inventory.getBaseSlotLimit()) {
                inventory.setBaseSlotLimit(limit);
            }
        }
    }
}
