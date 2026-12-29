package dev.mekexothermic.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.mekexothermic.integration.mekanism.DelayedMachine;
import dev.mekexothermic.miner.MinerBridge;
import dev.mekexothermic.miner.VirtualMiner;
import java.util.List;
import java.util.function.Function;
import mekanism.api.text.EnumColor;
import mekanism.common.content.network.transmitter.LogisticalTransporterBase;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.lib.inventory.TransitRequest;
import mekanism.common.lib.inventory.TransitRequest.TransitResponse;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.util.MekanismUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityDigitalMiner.class, remap = false)
abstract class DigitalMinerMixin implements MinerBridge, DelayedMachine {
    @Unique private VirtualMiner mekexothermic$veins;
    @Unique private int mekexothermic$nextEjectDelay = -1;

    @Shadow private boolean running;
    @Shadow private int delayLength;
    @Shadow private void add(List<ItemStack> stacks) {
        throw new AssertionError();
    }

    @Override
    public VirtualMiner mekexothermic$miner() {
        if (mekexothermic$veins == null) mekexothermic$veins = new VirtualMiner((TileEntityDigitalMiner) (Object) this);
        return mekexothermic$veins;
    }

    @Override
    public void mekexothermic$deliver(List<ItemStack> stacks) {
        add(stacks);
    }

    @Override
    public int mekexothermic$nativeDelay() {
        return delayLength;
    }

    @ModifyReturnValue(method = "getDelay", at = @At("RETURN"))
    private int mekexothermic$delay(int nativeDelay) {
        return DelayedMachine.delay((TileEntityDigitalMiner) (Object) this, nativeDelay);
    }

    // Modify only the temporary tool supplied to the original block loot roll.
    @ModifyExpressionValue(method = "getDrops", at = @At(value = "INVOKE",
            target = "Lmekanism/common/item/gear/ItemAtomicDisassembler;fullyChargedStack()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack mekexothermic$fortune(ItemStack original) {
        var tile = (TileEntityDigitalMiner) (Object) this;
        if (tile.getSilkTouch() || mekexothermic$miner().virtual() || !(tile.getLevel() instanceof ServerLevel level)) return original;
        int fortune = mekexothermic$miner().upgrades().fortune();
        if (fortune == 0) return original;
        var tool = original.copy();
        level.holder(Enchantments.FORTUNE).ifPresent(enchantment -> tool.enchant(enchantment, fortune));
        return tool;
    }

    // The miner uses a bounding block and bypasses the general TileComponentEjector entirely.
    @WrapOperation(method = "onUpdateServer", at = @At(value = "INVOKE",
            target = "Lmekanism/common/lib/inventory/TransitRequest;eject(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/core/BlockPos;Lnet/neoforged/neoforge/items/IItemHandler;ILjava/util/function/Function;)Lmekanism/common/lib/inventory/TransitRequest$TransitResponse;"))
    private TransitResponse mekexothermic$bulkEject(TransitRequest request, BlockEntity host, BlockPos port, IItemHandler target,
                                                 int min, Function<LogisticalTransporterBase, EnumColor> color,
                                                 Operation<TransitResponse> original) {
        var rule = mekexothermic$miner().upgrades().ejection();
        if (rule == null) return original.call(request, host, port, target, min, color);
        for (int n = 0; n < rule.requestsPerCycle() && !request.isEmpty(); n++) {
            var response = original.call(request, host, port, target, min, color);
            if (response.isEmpty()) {
                mekexothermic$nextEjectDelay = rule.blockedTicks() - 1;
                return response;
            }
            // Commit each accepted amount exactly once before asking for another group.
            response.useAll();
            mekexothermic$nextEjectDelay = 0;
        }
        return request.getEmptyResponse();
    }

    @ModifyConstant(method = "onUpdateServer", constant = @Constant(intValue = MekanismUtils.TICKS_PER_HALF_SECOND))
    private int mekexothermic$ejectDelay(int original) {
        var rule = mekexothermic$miner().upgrades().ejection();
        int delay = mekexothermic$nextEjectDelay;
        mekexothermic$nextEjectDelay = -1;
        return rule == null ? original : delay < 0 ? rule.idleTicks() - 1 : delay;
    }

    @Inject(method = "start", at = @At("HEAD"), cancellable = true)
    private void mekexothermic$start(CallbackInfo ci) {
        if (mekexothermic$miner().virtual()) {
            mekexothermic$miner().start();
            ci.cancel();
        }
    }

    @Inject(method = "stop", at = @At("HEAD"), cancellable = true)
    private void mekexothermic$stop(CallbackInfo ci) {
        if (mekexothermic$miner().virtual()) {
            mekexothermic$miner().stop();
            ci.cancel();
        }
    }

    @Inject(method = "reset", at = @At("HEAD"))
    private void mekexothermic$reset(CallbackInfo ci) {
        if (mekexothermic$miner().virtual()) mekexothermic$miner().reset();
    }

    // The native running field remains false. MEK still charges its battery, handles overflow and ejects from the back.
    @ModifyArg(method = "onUpdateServer", at = @At(value = "INVOKE",
            target = "Lmekanism/common/tile/machine/TileEntityDigitalMiner;setActive(Z)V"), index = 0)
    private boolean mekexothermic$advance(boolean physicalActive) {
        return mekexothermic$miner().virtual() ? mekexothermic$miner().tick() : physicalActive;
    }

    @ModifyReturnValue(method = "isRunning", at = @At("RETURN"))
    private boolean mekexothermic$running(boolean physical) {
        return mekexothermic$miner().virtual() ? mekexothermic$miner().running() : physical;
    }

    @Inject(method = "setSilkTouch", at = @At("TAIL"))
    private void mekexothermic$refreshSilk(boolean setting, CallbackInfo ci) {
        if (mekexothermic$veins != null) mekexothermic$veins.invalidate();
    }

    @Inject(method = "toggleAutoPull", at = @At("HEAD"), cancellable = true)
    private void mekexothermic$disableReplacementPull(CallbackInfo ci) {
        if (mekexothermic$miner().virtual()) ci.cancel();
    }

    @ModifyReturnValue(method = "getDoPull", at = @At("RETURN"))
    private boolean mekexothermic$pullState(boolean physical) {
        return physical && !mekexothermic$miner().virtual();
    }

    @ModifyReturnValue(method = "isReplaceTarget", at = @At("RETURN"))
    private boolean mekexothermic$replace(boolean physical) {
        return physical && !mekexothermic$miner().virtual();
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void mekexothermic$save(CompoundTag nbt, HolderLookup.Provider registries, CallbackInfo ci) {
        var data = mekexothermic$miner().save();
        if (!data.isEmpty()) nbt.put(VirtualMiner.DATA, data);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void mekexothermic$load(CompoundTag nbt, HolderLookup.Provider registries, CallbackInfo ci) {
        mekexothermic$miner().load(nbt.getCompound(VirtualMiner.DATA));
        if (mekexothermic$miner().virtual()) running = false;
    }

    @Inject(method = "addConfigContainerTrackers", at = @At("TAIL"))
    private void mekexothermic$sync(MekanismContainer menu, CallbackInfo ci) {
        mekexothermic$miner().track(menu);
    }
}
