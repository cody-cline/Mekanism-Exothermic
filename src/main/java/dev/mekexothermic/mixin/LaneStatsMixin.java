package dev.mekexothermic.mixin;

import dev.mekexothermic.integration.mekanism.LaneStats;
import mekanism.common.tile.base.TileEntityMekanism;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = TileEntityMekanism.class, remap = false)
abstract class LaneStatsMixin implements LaneStats.Host {
    @Unique private LaneStats mekexothermic$laneStats;

    @Override
    public LaneStats mekexothermic$laneStats() {
        if (mekexothermic$laneStats == null) mekexothermic$laneStats = new LaneStats((TileEntityMekanism) (Object) this);
        return mekexothermic$laneStats;
    }
}
