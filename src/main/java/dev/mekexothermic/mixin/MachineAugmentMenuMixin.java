package dev.mekexothermic.mixin;

import dev.mekexothermic.integration.mekanism.MekanismMachineSupport;
import dev.mekexothermic.integration.mekanism.MultiblockGeneratorSupport;
import dev.mekexothermic.menu.MachineAugmentControl;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.tile.EmptyTileContainer;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MekanismTileContainer.class, remap = false)
abstract class MachineAugmentMenuMixin extends MekanismContainer implements MachineAugmentControl.MenuView {
    protected MachineAugmentMenuMixin(ContainerTypeRegistryObject<?> type, int id, Inventory inventory) {
        super(type, id, inventory);
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        var menu = (MekanismTileContainer<?>) (Object) this;
        if (mekexothermic$view != null && MachineAugmentControl.handleNativePartClick(menu, slot, button, type, player)) return;
        super.clicked(slot, button, type, player);
    }

    @Unique
    private MachineAugmentControl.View mekexothermic$view;

    @Inject(method = "addContainerTrackers", at = @At("TAIL"))
    private void mekexothermic$trackParts(CallbackInfo callback) {
        var menu = (MekanismTileContainer<?>) (Object) this;
        if (MekanismMachineSupport.supports(menu.getTileEntity())
                && (!(menu instanceof EmptyTileContainer<?>) || !MultiblockGeneratorSupport.isPart(menu.getTileEntity()))) {
            mekexothermic$view = new MachineAugmentControl.View(menu);
        }
    }

    @Override
    public MachineAugmentControl.View mekexothermic$parts() {
        return mekexothermic$view;
    }
}
