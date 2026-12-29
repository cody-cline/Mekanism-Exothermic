package dev.mekexothermic.mixin;

import dev.mekexothermic.integration.mekanism.MultiblockCapacities;
import dev.mekexothermic.upgrade.MultiblockUpgrades;
import mekanism.common.lib.multiblock.MultiblockData;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MultiblockData.class, remap = false)
abstract class MultiblockPartsMixin implements MultiblockUpgrades.LiveCarrier, MultiblockCapacities.Holder {
    @Unique private final MultiblockUpgrades mekexothermic$parts = new MultiblockUpgrades();
    @Unique private final MultiblockCapacities mekexothermic$capacities = new MultiblockCapacities();
    @Unique private BlockEntity mekexothermic$host;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mekexothermic$rememberFormationHost(BlockEntity tile, CallbackInfo ci) {
        mekexothermic$host = tile;
    }

    @Override
    public MultiblockUpgrades mekexothermic$multiblockParts() {
        return mekexothermic$parts;
    }

    @Override
    public BlockEntity mekexothermic$formationHost() {
        return mekexothermic$host;
    }

    @Override
    public void mekexothermic$setFormationHost(BlockEntity host) {
        mekexothermic$host = host;
    }

    @Override
    public MultiblockCapacities mekexothermic$capacities() {
        return mekexothermic$capacities;
    }
}
