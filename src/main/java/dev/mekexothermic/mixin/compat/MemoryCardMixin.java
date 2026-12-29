package dev.mekexothermic.mixin.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.mekexothermic.integration.mekanism.NativeStorageHolding;
import dev.mekexothermic.machine.ExothermicConfigurableTile;
import mekanism.common.util.MekanismUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Mekanism Card 2.4.2 compares registry strings before passing settings to IConfigCardAccess. */
@Pseudo
@Mixin(targets = "com.mekanism.card.item.MemoryCard", remap = false)
abstract class MemoryCardMixin {
    @WrapOperation(method = {"handlePasteStatic", "handleBatchPasteStatic"}, require = 0,
            at = @At(value = "INVOKE", target = "Ljava/lang/String;equals(Ljava/lang/Object;)Z"))
    private static boolean mekexothermic$matchTierFamily(String saved, Object placed, Operation<Boolean> original) {
        if (original.call(saved, placed)) return true;
        if (!(placed instanceof String destination)) return false;
        var sourceId = ResourceLocation.tryParse(saved);
        var targetId = ResourceLocation.tryParse(destination);
        if (sourceId == null || targetId == null) return false;
        var source = BuiltInRegistries.BLOCK.getOptional(sourceId).orElse(null);
        var target = BuiltInRegistries.BLOCK.getOptional(targetId).orElse(null);
        if (source == null || target == null) return false;
        if (ExothermicConfigurableTile.sameConfigurationFamily(target, source)) return true;
        if (NativeStorageHolding.supportsEnergyCube(source.asItem()) && NativeStorageHolding.supportsEnergyCube(target.asItem())) return true;
        return sourceId.getPath().endsWith("_factory") && targetId.getPath().endsWith("_factory")
                && MekanismUtils.isSameTypeFactory(target.builtInRegistryHolder(), source);
    }
}
