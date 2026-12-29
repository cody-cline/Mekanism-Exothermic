package dev.mekexothermic.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.mekexothermic.integration.mekanism.NativeBinStorage;
import dev.mekexothermic.integration.mekanism.NativeStorageHolding;
import dev.mekexothermic.upgrade.MachineUpgrades;
import mekanism.api.IContentsListener;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.content.network.transmitter.LogisticalTransporterBase;
import mekanism.common.lib.inventory.TransitRequest;
import mekanism.common.tile.TileEntityBin;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = TileEntityBin.class, targets = "com.jerry.mekextras.common.tile.TileEntityExtraBin", remap = false)
abstract class NativeBinTileMixin {
    @Shadow(remap = false) private BlockCapabilityCache<IItemHandler, Direction> targetInventory;
    @Unique private NativeBinStorage mekexothermic$storage;
    @Unique private NativeBinStorage.Slot mekexothermic$slot;
    @Unique private int mekexothermic$lastLimit;

    @Inject(method = "getInitialInventory", at = @At("RETURN"))
    private void mekexothermic$bindSlot(IContentsListener listener, CallbackInfoReturnable<IInventorySlotHolder> callback) {
        var tile = (TileEntityMekanism) (Object) this;
        if (NativeStorageHolding.kind(tile) != NativeStorageHolding.Kind.BIN) return;
        var slots = callback.getReturnValue().getInventorySlots(null);
        if (slots.size() == 1 && slots.getFirst() instanceof NativeBinStorage.Slot slot) {
            mekexothermic$slot = slot;
            mekexothermic$storage = new NativeBinStorage(tile, slot.mekexothermic$baseLimit());
            slot.mekexothermic$bind(mekexothermic$storage);
        }
    }

    @ModifyReturnValue(method = "onUpdateServer", at = @At("RETURN"))
    private boolean mekexothermic$syncChangedLimit(boolean dirty) {
        if (mekexothermic$storage == null) return dirty;
        int capacity = mekexothermic$storage.capacity();
        if (capacity == mekexothermic$lastLimit) return dirty;
        mekexothermic$lastLimit = capacity;
        return true;
    }

    @Inject(method = "getReducedUpdateTag", at = @At("RETURN"))
    private void mekexothermic$writeLimit(HolderLookup.Provider registries, CallbackInfoReturnable<CompoundTag> callback) {
        if (mekexothermic$storage != null) callback.getReturnValue().putInt("mekexothermic:bin_limit", mekexothermic$storage.capacity());
    }

    @Inject(method = "handleUpdateTag", at = @At("HEAD"))
    private void mekexothermic$readLimit(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo callback) {
        if (mekexothermic$storage != null && tag.contains("mekexothermic:bin_limit")) mekexothermic$storage.sync(tag.getInt("mekexothermic:bin_limit"));
    }

    @ModifyConstant(method = "onUpdateServer", constant = @Constant(intValue = 10))
    private int mekexothermic$finishEjection(int original, @Local IItemHandler source, @Local TransitRequest.TransitResponse first) {
        if (mekexothermic$slot == null) return original;
        var tile = (TileEntityMekanism) (Object) this;
        var rule = MachineUpgrades.bulkEjection(tile).orElse(null);
        if (rule == null) return original;
        boolean blocked = first.isEmpty();
        for (int i = 1; i < rule.requestsPerCycle() && !blocked && !mekexothermic$slot.isEmpty(); i++) {
            var request = TransitRequest.anyItem(source, mekexothermic$slot.getStack().getMaxStackSize());
            var response = request.eject(tile, targetInventory.getCapability(), 0, LogisticalTransporterBase::getColor);
            blocked = response.isEmpty();
            if (!blocked) response.useAll();
        }
        // Both bin implementations decrement delayTicks twice on waiting ticks.
        int ticks = mekexothermic$slot.isEmpty() ? rule.idleTicks() : blocked ? rule.blockedTicks() : 1;
        return 2 * ticks - 1;
    }
}
