package dev.mekexothermic;

import com.mojang.logging.LogUtils;
import dev.mekexothermic.config.UpgradeServerConfig;
import dev.mekexothermic.crop.CultivationBlocks;
import dev.mekexothermic.fluid.ExothermicFluids;
import dev.mekexothermic.integration.mekanism.CarriedMachineLoot;
import dev.mekexothermic.integration.mekanism.AddonStorageUpgrades;
import dev.mekexothermic.integration.mekanism.EngineeringVision;
import dev.mekexothermic.item.ExothermicCreativeTab;
import dev.mekexothermic.item.CultivationItems;
import dev.mekexothermic.item.ExothermicItems;
import dev.mekexothermic.item.Holding;
import dev.mekexothermic.item.filter.IngressFilterItem;
import dev.mekexothermic.item.innovation.InnovationItems;
import dev.mekexothermic.item.portable.PortableEquipment;
import dev.mekexothermic.menu.MachineAugmentControl;
import dev.mekexothermic.miner.VirtualMining;
import dev.mekexothermic.material.FoundationMaterials;
import dev.mekexothermic.material.OrganicResources;
import dev.mekexothermic.material.Rockwool;
import dev.mekexothermic.machine.AlchemyDeviceBlocks;
import dev.mekexothermic.machine.EnvironmentalGeneratorBlocks;
import dev.mekexothermic.machine.FlowRegulatorBlocks;
import dev.mekexothermic.machine.HarvestDeviceBlocks;
import dev.mekexothermic.machine.LogisticsDeviceBlocks;
import dev.mekexothermic.machine.WorkbenchBlocks;
import dev.mekexothermic.machine.FluidTransposerBlocks;
import dev.mekexothermic.machine.InductionReclaimerBlocks;
import dev.mekexothermic.machine.OrganicInfuserBlocks;
import dev.mekexothermic.machine.RockMelterBlocks;
import dev.mekexothermic.machine.SolidProcessorBlocks;
import dev.mekexothermic.machine.HigherFactories;
import dev.mekexothermic.recipe.AdaptiveProcessingRule;
import dev.mekexothermic.recipe.BulkBrewingRecipe;
import dev.mekexothermic.recipe.DiffuserReagentRecipe;
import dev.mekexothermic.recipe.FluidTransposingRecipe;
import dev.mekexothermic.recipe.FishingBaitRecipe;
import dev.mekexothermic.recipe.HiveHarvestRecipe;
import dev.mekexothermic.recipe.InductionCatalystRecipe;
import dev.mekexothermic.recipe.MetalReclaimingRecipe;
import dev.mekexothermic.recipe.NativeSmeltingRecipe;
import dev.mekexothermic.recipe.OrganicCatalystRecipe;
import dev.mekexothermic.recipe.OrganicInfusingRecipe;
import dev.mekexothermic.recipe.OptionalModCondition;
import dev.mekexothermic.recipe.FunctionalStorageRecipe;
import dev.mekexothermic.recipe.ReclaimingSawingRecipe;
import dev.mekexothermic.recipe.RockMeltingRecipe;
import dev.mekexothermic.recipe.RockGeneratingRecipe;
import dev.mekexothermic.recipe.SolidProcessingRecipe;
import dev.mekexothermic.upgrade.MachineUpgrades;
import dev.mekexothermic.upgrade.UpgradeTooltips;
import mekanism.api.MekanismAPI;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(Exothermic.MOD_ID)
public final class Exothermic {
    public static final String MOD_ID = "mekexothermic";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Exothermic(IEventBus modBus, ModContainer mod) {
        UpgradeServerConfig.register(modBus, mod);
        CultivationBlocks.register(modBus);
        ExothermicItems.register(modBus);
        if (ModList.get().isLoaded("ae2ltpp")) {
            dev.mekexothermic.integration.ae2lt.PackagedProcessing.register(modBus);
        }
        CultivationItems.register(modBus);
        InnovationItems.register(modBus);
        Holding.register(modBus);
        IngressFilterItem.register(modBus);
        PortableEquipment.register(modBus);
        FoundationMaterials.register(modBus);
        OrganicResources.register(modBus);
        Rockwool.register(modBus);
        ExothermicCreativeTab.register(modBus);
        MachineUpgrades.register(modBus);
        UpgradeTooltips.register(modBus);
        CarriedMachineLoot.register(modBus);
        EngineeringVision.register(modBus);
        MachineAugmentControl.register(modBus);
        VirtualMining.register(modBus);
        ExothermicFluids.register(modBus);
        OrganicInfusingRecipe.register(modBus);
        OrganicCatalystRecipe.register(modBus);
        OptionalModCondition.register(modBus);
        FunctionalStorageRecipe.register(modBus);
        OrganicInfuserBlocks.register(modBus);
        FluidTransposingRecipe.register(modBus);
        FluidTransposerBlocks.register(modBus);
        AdaptiveProcessingRule.register(modBus);
        MetalReclaimingRecipe.register(modBus);
        InductionCatalystRecipe.register(modBus);
        InductionReclaimerBlocks.register(modBus);
        RockMeltingRecipe.register(modBus);
        RockGeneratingRecipe.register(modBus);
        EnvironmentalGeneratorBlocks.register(modBus);
        HiveHarvestRecipe.register(modBus);
        FishingBaitRecipe.register(modBus);
        HarvestDeviceBlocks.register(modBus);
        LogisticsDeviceBlocks.register(modBus);
        FlowRegulatorBlocks.register(modBus);
        DiffuserReagentRecipe.register(modBus);
        AlchemyDeviceBlocks.register(modBus);
        WorkbenchBlocks.register(modBus);
        dev.mekexothermic.machine.AutomationBlocks.register(modBus);
        dev.mekexothermic.item.CreatureCapsules.register(modBus);
        dev.mekexothermic.recipe.ArcaneRecipe.register(modBus);
        RockMelterBlocks.register(modBus);
        ReclaimingSawingRecipe.register(modBus);
        NativeSmeltingRecipe.register(modBus);
        SolidProcessingRecipe.register(modBus);
        BulkBrewingRecipe.register(modBus);
        SolidProcessorBlocks.register(modBus);
        HigherFactories.register(modBus);
        modBus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        AddonStorageUpgrades.onCommonSetup(event);
        LOGGER.info("Mekanism: Exothermic initialized with Mekanism chemical registry key {}",
                MekanismAPI.CHEMICAL_REGISTRY_NAME.location());
    }
}
