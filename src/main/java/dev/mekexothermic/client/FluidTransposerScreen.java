package dev.mekexothermic.client;

import dev.mekexothermic.Exothermic;
import dev.mekexothermic.machine.FactoryGridLayout;
import dev.mekexothermic.machine.FluidTransposerBlocks;
import dev.mekexothermic.machine.FluidTransposerTile;
import dev.mekexothermic.machine.SingleMachineLayout;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.IProgressInfoHandler;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Exothermic.MOD_ID, value = Dist.CLIENT)
public final class FluidTransposerScreen extends FactoryProcessingScreen<FluidTransposerTile> {
    public FluidTransposerScreen(MekanismTileContainer<FluidTransposerTile> menu, Inventory inventory, Component title) {
        super(menu, inventory, title, menu.getTileEntity().lineCount(), FactoryGridLayout.FLUID_TRANSPOSING);
    }

    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        event.register(FluidTransposerBlocks.MENU.get(), FluidTransposerScreen::new);
        event.register(FluidTransposerBlocks.FACTORY_MENU.get(), FluidTransposerScreen::new);
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiEnergyTab(this, tile.energy(), tile::energyUsed));
        if (factory) {
            addFactoryPower(tile.energy());
            addFactoryFluidTank(0, tile::inputTank, Component.translatable("menu.mekexothermic.fluid_in"));
            addFactoryFluidTank(1, tile::outputTank, Component.translatable("menu.mekexothermic.fluid_out"));
        } else {
            addSingleFluidGauge(tile::inputTank, SingleMachineLayout.LEFT_X);
            addSingleFluidGauge(tile::outputTank, SingleMachineLayout.RIGHT_X);
            addSinglePower(tile.energy());
            addRenderableWidget(new GuiProgress((IProgressInfoHandler) tile::scaledProgress, ProgressType.BAR, this,
                    SingleMachineLayout.PROGRESS_X, SingleMachineLayout.PROGRESS_Y) {
                @Override
                public void updateTooltip(int mouseX, int mouseY) {
                    if (tile.mode() == 0) {
                        super.updateTooltip(mouseX, mouseY);
                        return;
                    }
                    String amount = tile.mode() == FluidTransposerTile.INFUSION ? "input_mb" : "output_mb";
                    setTooltip(Tooltip.create(laneStatus(0).copy().append("\n").append(
                            Component.translatable("menu.mekexothermic.transposer_" + amount, tile.fluidAmount()))));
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
        return switch (tile.mode(line)) {
            case FluidTransposerTile.INFUSION -> Component.translatable("menu.mekexothermic."
                    + (tile.metered(line) ? "transposer_metered_infusion" : "transposer_infusion"));
            case FluidTransposerTile.EXTRACTION -> Component.translatable("menu.mekexothermic.transposer_extraction");
            default -> Component.empty();
        };
    }

}
