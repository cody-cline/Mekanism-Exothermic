package dev.mekexothermic.mixin.compat;

import dev.mekexothermic.integration.mekanism.ForeignFactoryTiming;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = {"com.jerry.mekextras.common.tile.factory.TileEntityExtraFactory",
        "com.jerry.mekextras.common.integration.mekmm.tile.factory.TileEntityExtraMoreMachineFactory"}, remap = false)
abstract class ExtrasFactoryBatchesMixin implements ForeignFactoryTiming {
    @Shadow(remap = false) protected int upgradeMaxOperations;

    @Override
    public int mekexothermic$nativeBatches() {
        return upgradeMaxOperations;
    }
}
