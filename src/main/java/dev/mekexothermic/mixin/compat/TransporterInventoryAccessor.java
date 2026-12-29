package dev.mekexothermic.mixin.compat;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "mekanism.common.content.transporter.TransporterManager$InventoryInfo", remap = false)
public interface TransporterInventoryAccessor {
    @Accessor("inventory")
    ItemStack[] mekexothermic$items();

    @Accessor("actualStackSizes")
    int[] mekexothermic$actualCounts();

    @Accessor("stackSizes")
    int[] mekexothermic$predictedCounts();
}
