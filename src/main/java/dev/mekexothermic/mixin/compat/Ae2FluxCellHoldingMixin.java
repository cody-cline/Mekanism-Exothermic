package dev.mekexothermic.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mekexothermic.item.Holding;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.glodblock.github.appflux.common.items.ItemFECell", remap = false)
abstract class Ae2FluxCellHoldingMixin {
    @ModifyReturnValue(method = "getBytes(Lnet/minecraft/world/item/ItemStack;)J", at = @At("RETURN"))
    private long mekexothermic$expandStorageBytes(long bytes, ItemStack cell) {
        if (!Holding.canEnchantAe2Cell(cell)) {
            return bytes;
        }
        int fluxPerByte = Math.max(1, Ae2FluxRateAccessor.mekexothermic$fluxPerByte());
        // AppFlux stores FE in a long and rounds used bytes up by adding one byte's worth before dividing.
        long representableBytes = (Long.MAX_VALUE - (fluxPerByte - 1L)) / fluxPerByte;
        return Math.min(representableBytes, Holding.capacity(cell, bytes));
    }
}
