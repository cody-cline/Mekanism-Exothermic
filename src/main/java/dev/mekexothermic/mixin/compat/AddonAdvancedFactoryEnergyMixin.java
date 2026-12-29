package dev.mekexothermic.mixin.compat;

import dev.mekexothermic.integration.mekanism.AugmentableEnergyBuffer;
import dev.mekexothermic.integration.mekanism.LaneStats;
import dev.mekexothermic.integration.mekanism.MagicMachineHost;
import dev.mekexothermic.upgrade.MachineUpgrades;
import java.util.function.Predicate;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableLong;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.util.MekanismUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = {"com.jerry.mekaf.common.capabilities.energy.AdvancedFactoryEnergyContainer",
        "com.jerry.mekextras.common.integration.mekaf.capabilities.energy.ExtraAdvancedFactoryEnergyContainer",
        "com.beipuo.mekenergistics.blockentity.support.MeNetworkEnergyHelper$NetworkBackedEnergyContainer",
        "mekanism.common.capabilities.energy.PRCEnergyContainer",
        "mekanism.common.capabilities.energy.FixedUsageEnergyContainer",
        "fr.iglee42.evolvedmekanism.tiles.machine.SolidifierEnergyContainer",
        "com.example.mekanismmagic.integration.common.energy.MeteredMachineEnergyContainer"}, remap = false)
abstract class AddonAdvancedFactoryEnergyMixin extends MachineEnergyContainer<TileEntityMekanism> implements AugmentableEnergyBuffer {
    @Unique private boolean mekexothermic$restoring;
    @Unique private long mekexothermic$clientCapacity;

    protected AddonAdvancedFactoryEnergyMixin(long capacity, long usage, Predicate<AutomationType> canExtract,
            Predicate<AutomationType> canInsert, TileEntityMekanism host, IContentsListener listener) {
        super(capacity, usage, canExtract, canInsert, host, listener);
    }

    @Override
    public long getMaxEnergy() {
        long nativeCapacity = super.getMaxEnergy();
        if (mekexothermic$onServer() && MachineUpgrades.hasInstalledParts(tile)) {
            return LaneStats.of(tile).energyCapacity(nativeCapacity, super.getEnergyPerTick());
        }
        return tile != null && tile.getLevel() != null && tile.getLevel().isClientSide() && mekexothermic$clientCapacity > 0
                ? mekexothermic$clientCapacity : nativeCapacity;
    }

    @Override
    public long getEnergyPerTick() {
        long nativeCost = super.getEnergyPerTick();
        return tile == null || tile instanceof MagicMachineHost || !LaneStats.active(tile)
                ? nativeCost : LaneStats.of(tile).energy(0, nativeCost);
    }

    @Override
    public long nativeCapacity() {
        return MekanismUtils.getMaxEnergy(tile, getBaseMaxEnergy());
    }

    @Override
    public void trackCapacity(MekanismContainer menu) {
        menu.track(SyncableLong.create(this::getMaxEnergy, value -> mekexothermic$clientCapacity = value));
    }

    @Override
    public long getNeeded() {
        return Math.max(0, super.getNeeded());
    }

    @Override
    protected long clampEnergy(long energy) {
        return mekexothermic$restoring || energy <= getEnergy()
                || tile != null && tile.getLevel() != null && tile.getLevel().isClientSide() ? energy : super.clampEnergy(energy);
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        mekexothermic$restoring = true;
        try {
            super.deserializeNBT(registries, tag);
        } finally {
            mekexothermic$restoring = false;
        }
    }

    @Override
    public void restoreEnergy(long energy) {
        mekexothermic$restoring = true;
        try {
            setEnergy(energy);
        } finally {
            mekexothermic$restoring = false;
        }
    }

    @Unique
    private boolean mekexothermic$onServer() {
        return tile != null && tile.getLevel() instanceof ServerLevel level && level.getServer().isSameThread() && !tile.isRemoved();
    }
}
