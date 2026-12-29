package dev.mekexothermic.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.mekexothermic.integration.sophisticatedstorage.SophisticatedHolding;
import dev.mekexothermic.item.Holding;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedstorage.block.StorageBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedstorage.item.StorageTierUpgradeItem$StorageTierUpgradeDefinition", remap = false)
abstract class SophisticatedTierUpgradeHoldingMixin {
    @ModifyReturnValue(method = "upgradeStorageBlock", at = @At("RETURN"))
    private StorageBlockEntity mekexothermic$keepTierUpgradeHolding(StorageBlockEntity result, BlockPos pos, Level level,
                                                                  StorageBlockEntity previous) {
        var enchantments = SophisticatedHolding.enchantments(previous);
        if (SophisticatedHolding.supports(result) && Holding.present(enchantments)) {
            SophisticatedHolding.setEnchantments(result, enchantments);
        }
        return result;
    }
}
