package dev.mekexothermic.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mekexothermic.integration.mekanism.LaneStats;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TileEntityQIOFilterHandler.class, remap = false)
abstract class QIOTransferMixin {
    @ModifyReturnValue(method = "getMaxTransitCount", at = @At("RETURN"))
    private int mekexothermic$itemsPerTransfer(int nativeCount) {
        return (int) Math.round(nativeCount * mekexothermic$transferRate());
    }

    @ModifyReturnValue(method = "getMaxTransitTypes", at = @At("RETURN"))
    private int mekexothermic$typesPerTransfer(int nativeTypes) {
        return (int) Math.round(nativeTypes * mekexothermic$transferRate());
    }

    /** Mekanism's speed upgrades gave 5 times the transfer at 10 times the speed of other machines. */
    @Unique
    private double mekexothermic$transferRate() {
        var tile = (TileEntityMekanism) (Object) this;
        return LaneStats.active(tile) ? 1 + (LaneStats.of(tile).speed() - 1) * 4 / 9 : 1;
    }
}
