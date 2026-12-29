package dev.mekexothermic.mixin;

import mekanism.common.tile.factory.TileEntityFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = TileEntityFactory.class, remap = false)
public interface NativeFactoryTimingAccessor {
    @Accessor("progress")
    int[] mekexothermic$laneProgress();

    @Accessor("BASE_TICKS_REQUIRED")
    static int mekexothermic$baseTicksRequired() {
        throw new AssertionError("Mixin accessor not applied");
    }
}
