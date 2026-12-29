package dev.mekexothermic.client;

import dev.mekexothermic.Exothermic;
import dev.mekexothermic.machine.FactoryGridLayout;
import dev.mekexothermic.machine.OrganicInfuserBlocks;
import dev.mekexothermic.machine.OrganicInfuserTile;
import dev.mekexothermic.machine.SingleMachineLayout;
import dev.mekexothermic.menu.OrganicInfuserMenu;
import mekanism.api.inventory.IInventorySlot;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.IProgressInfoHandler;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Exothermic.MOD_ID, value = Dist.CLIENT)
public final class OrganicInfuserScreen extends FactoryProcessingScreen<OrganicInfuserTile> {
    public OrganicInfuserScreen(MekanismTileContainer<OrganicInfuserTile> menu, Inventory inventory, Component title) {
        super(menu, inventory, title, menu.getTileEntity().lineCount(), FactoryGridLayout.ORGANIC_INFUSING);
    }

    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        event.register(OrganicInfuserBlocks.MENU.get(), OrganicInfuserScreen::new);
        event.register(OrganicInfuserBlocks.FACTORY_MENU.get(), OrganicInfuserScreen::new);
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiEnergyTab(this, tile.energy(), tile::energyUsed));
        addRenderableWidget(new SeedRecyclingTab(this, tile,
                () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, OrganicInfuserMenu.TOGGLE_RECYCLING)));
        if (factory) {
            addFactoryPower(tile.energy());
            addFactoryFluidTank(0, tile::liquid, Component.translatable("menu.mekexothermic.fluid_in"));
        } else {
            addSingleFluidGauge(tile::liquid, SingleMachineLayout.LEFT_X);
            addSinglePower(tile.energy());
            addRenderableWidget(new GuiProgress((IProgressInfoHandler) tile::scaledProgress, ProgressType.BAR, this,
                    SingleMachineLayout.PROGRESS_X, SingleMachineLayout.PROGRESS_Y) {
                @Override
                public void updateTooltip(int mouseX, int mouseY) {
                    setTooltip(tile.recoveringSeed() ? Tooltip.create(laneStatus(0)) : null);
                }
            });
        }
    }

    @Override
    protected double laneProgress(int line) {
        return tile.scaledProgress(line);
    }

    @Override
    protected Component laneStatus(int line) {
        return tile.recoveringSeed(line) ? Component.translatable("menu.mekexothermic.seed_reuse") : Component.empty();
    }

    @Override
    protected Component emptySlotTooltip(IInventorySlot slot) {
        if (tile.isSeedReturnSlot(slot)) {
            return Component.translatable("menu.mekexothermic.organic_seed_return");
        }
        return tile.isByproductSlot(slot) ? Component.translatable("menu.mekexothermic.byproduct_output") : null;
    }

    @Override
    protected void drawSingleMachine(GuiGraphics graphics) {
        graphics.drawString(font, Component.translatable("menu.mekexothermic.organic_seed"), 65, SingleMachineLayout.TOP_Y + 4, titleTextColor(), false);
        graphics.drawString(font, Component.translatable("menu.mekexothermic.organic_nutrient"), 65, SingleMachineLayout.BOTTOM_Y + 4, titleTextColor(), false);
    }
}
