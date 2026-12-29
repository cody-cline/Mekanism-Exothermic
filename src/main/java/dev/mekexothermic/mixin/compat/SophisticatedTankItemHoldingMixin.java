package dev.mekexothermic.mixin.compat;

import dev.mekexothermic.integration.sophisticatedstorage.SophisticatedHolding;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedstorage.block.TankItemStorageWrapper", remap = false)
abstract class SophisticatedTankItemHoldingMixin {
    @Shadow @Final private ItemStack stack;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void mekexothermic$bindTankItem(CallbackInfo ci) {
        ((SophisticatedHolding.Wrapper) this).mekexothermic$bindHolding(() -> stack.is(SophisticatedHolding.TANKS)
                ? stack.getEnchantments() : ItemEnchantments.EMPTY);
    }
}
