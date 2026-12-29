package dev.mekexothermic.mixin;

import dev.mekexothermic.integration.mekanism.MultiblockGeneratorSupport;
import dev.mekexothermic.upgrade.MultiblockUpgrades;
import mekanism.common.lib.multiblock.MultiblockCache;
import mekanism.common.lib.multiblock.MultiblockData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MultiblockCache.class, remap = false)
abstract class MultiblockPartsCacheMixin implements MultiblockUpgrades.Carrier {
    @Unique private final MultiblockUpgrades mekexothermic$parts = new MultiblockUpgrades();

    @Inject(method = "apply", at = @At("HEAD"))
    private void mekexothermic$restoreBeforeCapacityChecks(HolderLookup.Provider registries, MultiblockData data, CallbackInfo ci) {
        if (data instanceof MultiblockGeneratorSupport.Generator) {
            MultiblockGeneratorSupport.bindRuleHost(data);
            ((MultiblockUpgrades.Carrier) data).mekexothermic$multiblockParts().copyFrom(mekexothermic$parts);
        }
    }

    @Inject(method = "sync", at = @At("TAIL"))
    private void mekexothermic$recordParts(MultiblockData data, CallbackInfo ci) {
        if (data instanceof MultiblockGeneratorSupport.Generator) {
            mekexothermic$parts.copyFrom(((MultiblockUpgrades.Carrier) data).mekexothermic$multiblockParts());
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void mekexothermic$loadParts(HolderLookup.Provider registries, CompoundTag tag, CallbackInfo ci) {
        mekexothermic$parts.load(registries, tag);
    }

    @Inject(method = "save", at = @At("TAIL"))
    private void mekexothermic$saveParts(HolderLookup.Provider registries, CompoundTag tag, CallbackInfo ci) {
        mekexothermic$parts.save(registries, tag);
    }

    @Inject(method = "merge", at = @At("TAIL"))
    private void mekexothermic$mergeParts(MultiblockCache<?> other, MultiblockCache.RejectContents rejected, CallbackInfo ci) {
        mekexothermic$parts.merge(((MultiblockUpgrades.Carrier) other).mekexothermic$multiblockParts(), rejected.rejectedItems);
    }

    @Override
    public MultiblockUpgrades mekexothermic$multiblockParts() {
        return mekexothermic$parts;
    }
}
