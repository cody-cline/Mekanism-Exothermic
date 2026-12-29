package dev.mekexothermic.mixin;

import mekanism.common.tile.prefab.TileEntityProgressMachine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = TileEntityProgressMachine.class, remap = false)
public interface NativeProgressTimingAccessor {
    @Accessor("operatingTicks")
    void mekexothermic$restoreProgress(int ticks);

    @Accessor("baseTicksRequired")
    int mekexothermic$baseTicksRequired();
}
