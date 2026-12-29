package dev.mekexothermic.mixin.compat;

import dev.mekexothermic.integration.sophisticatedstorage.SophisticatedHolding;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedstorage.item.StackStorageWrapper", remap = false)
abstract class SophisticatedItemWrapperMixin {
    @Shadow private ItemStack storageStack;

    @Inject(method = "setStorageStack", at = @At("RETURN"))
    private void mekexothermic$applyItemEnchantments(CallbackInfo ci) {
        var wrapper = (SophisticatedHolding.Wrapper) this;
        wrapper.mekexothermic$bindHolding(() -> storageStack.is(SophisticatedHolding.CONTAINERS)
                ? storageStack.getEnchantments() : ItemEnchantments.EMPTY);
        wrapper.mekexothermic$refreshHoldingLimit();
    }
}
