package dev.mekexothermic.tests;

import dev.mekexothermic.Exothermic;
import dev.mekexothermic.machine.OrganicInfuserBlocks;
import dev.mekexothermic.machine.OrganicInfuserTile;
import dev.mekexothermic.upgrade.MachineUpgrades;
import dev.mekexothermic.upgrade.MachineUpgrades.InstallResult;
import java.util.List;
import mekanism.api.energy.IEnergyContainer;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.tier.FactoryTier;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.factory.TileEntityFactory;
import mekanism.common.tile.machine.TileEntityEnergizedSmelter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

@GameTestHolder("mekexothermicboostqa")
@PrefixGameTestTemplate(false)
public final class ProcessingBoostTest {
    private static final BlockPos MACHINE = new BlockPos(1, 1, 1);
    private static final String BASIC_AMPLIFIER = "machine_speed_augment";

    private record Tier(String component, String amplifier, double fullSpeed, double powerPerAmplifier) {
    }

    private static final List<Tier> TIERS = List.of(
            new Tier("hardened", BASIC_AMPLIFIER, 2.4, 1.1),
            new Tier("reinforced", "soul_infused_flux_linkage_amplifier", 3.325, 1.05),
            new Tier("resonant", "twinite_flux_linkage_amplifier", 4.4, 1),
            new Tier("dragonsteel", "shellite_flux_linkage_amplifier", 6.25, 0.95),
            new Tier("abyssal", "dragonsteel_flux_linkage_amplifier", 8.4, 0.95),
            new Tier("melodic", "abyssal_flux_linkage_amplifier", 11.9, 0.9),
            new Tier("stellar", "stellar_flux_linkage_amplifier", 16, 1.2));

    @GameTest(template = "phase2", batch = "speedLadder")
    public static void everyTierReachesItsSpeedAndPrice(GameTestHelper test) {
        for (var tier : TIERS) {
            test.setBlock(MACHINE, net.minecraft.world.level.block.Blocks.AIR);
            test.setBlock(MACHINE, MekanismBlocks.ENERGIZED_SMELTER.get());
            TileEntityEnergizedSmelter tile = test.getBlockEntity(MACHINE);
            long perItem = tile.getTicksRequired() * tile.getEnergyContainer().getEnergyPerTick();
            // Amplifiers add up and also work without a component.
            for (int slot = 0; slot < MachineUpgrades.SPEED_SOCKETS; slot++) {
                fit(test, tile, stack(tier.amplifier, 1));
            }
            var extra = stack(tier.amplifier, 1);
            test.assertTrue(MachineUpgrades.installMachinePart(tile, extra, -1) == InstallResult.NO_FREE_SOCKET && extra.getCount() == 1,
                    "A fourth amplifier must stay with the player");
            fit(test, tile, stack(tier.component + "_integral_component", 1));
            double speed = MachineUpgrades.speed(tile);
            test.assertTrue(Math.abs(speed - tier.fullSpeed) < 1e-6, tier.component + " set runs at x" + speed + ", expected x" + tier.fullSpeed);
            double cost = tile.getTicksRequired() * tile.getEnergyContainer().getEnergyPerTick() / (double) perItem;
            double price = tier.fullSpeed * Math.pow(tier.powerPerAmplifier, MachineUpgrades.SPEED_SOCKETS);
            test.assertTrue(Math.abs(cost / price - 1) < 0.01, tier.component + " set uses x" + cost + " energy per item, expected x" + price);
        }
        test.setBlock(MACHINE, net.minecraft.world.level.block.Blocks.AIR);
        test.setBlock(MACHINE, MekanismBlocks.ENERGIZED_SMELTER.get());
        TileEntityEnergizedSmelter tile = test.getBlockEntity(MACHINE);
        fit(test, tile, stack("abyssal_integral_component", 1));
        int ticks = dev.mekexothermic.integration.mekanism.LaneStats.of(tile).stats(0).processingTicks(60);
        test.assertTrue(ticks == 20, "x3 must turn 60 ticks into 20, got " + ticks);
        test.succeed();
    }

    @GameTest(template = "phase2", batch = "speedLanes", timeoutTicks = 160)
    public static void factoryLanesShareTheirSpeedEvenlyAndSurviveReload(GameTestHelper test) {
        test.setBlock(MACHINE, MekanismBlocks.getFactory(FactoryTier.BASIC, FactoryType.SMELTING).get());
        TileEntityFactory<?> placed = test.getBlockEntity(MACHINE);
        long perItem = placed.getTicksRequired() * placed.getEnergyContainer().getEnergyPerTick();
        fit(test, placed, stack("reinforced_integral_component", 2));
        fit(test, placed, stack(BASIC_AMPLIFIER, 1));
        // The stacks are enough for x2.1, x1.75 and x1.
        assertSpeed(test, placed, 4.85 / 3);

        var tooMany = stack("reinforced_integral_component", 5);
        test.assertTrue(MachineUpgrades.installComponent(placed, tooMany) == InstallResult.INSTALLED && tooMany.getCount() == 4
                && MachineUpgrades.installComponent(placed, tooMany) == InstallResult.OCCUPIED_SLOT && tooMany.getCount() == 4,
                "A three-lane factory takes three components in total");
        assertSpeed(test, placed, 5.6 / 3);
        var returned = MachineUpgrades.removeComponent(placed);
        test.assertTrue(returned.getCount() == 3, "Removing the component must return the whole stack");
        assertSpeed(test, placed, 3.2 / 3);
        returned.setCount(2);
        fit(test, placed, returned);

        placed.getInventorySlots(null).stream().filter(InputInventorySlot.class::isInstance).forEach(slot -> slot.setStack(new ItemStack(Items.RAW_IRON)));
        var meter = new long[1];
        test.onEachTick(() -> {
            var energy = energy(test);
            meter[0] += energy.getMaxEnergy() - energy.getEnergy();
            energy.setEnergy(energy.getMaxEnergy());
        });
        energy(test).setEnergy(energy(test).getMaxEnergy());
        test.runAfterDelay(20, () -> {
            var level = test.getLevel();
            TileEntityFactory<?> before = test.getBlockEntity(MACHINE);
            int paid = before.getProgress(0);
            var restored = (TileEntityFactory<?>) BlockEntity.loadStatic(before.getBlockPos(), before.getBlockState(),
                    before.saveWithFullMetadata(level.registryAccess()), level.registryAccess());
            level.setBlockEntity(restored);
            assertSpeed(test, restored, 4.85 / 3);
            test.assertTrue(paid > 0 && restored.getProgress(0) == paid
                            && MachineUpgrades.component(restored).getCount() == 2 && MachineUpgrades.speedAmplifier(restored, 0).getCount() == 1,
                    "Counts, speeds and work in progress must survive a reload");
        });
        // 200 ticks at x1.617 are 123.7.
        test.runAfterDelay(120, () -> test.assertTrue(finished(test) == 0, "No lane may be faster than the others, finished " + finished(test)));
        test.runAfterDelay(128, () -> {
            test.assertTrue(finished(test) == 3, "All three lanes must finish together, got " + finished(test));
            // x2.1 at 1.1 times the power, x1.75 and x1.
            double used = meter[0] / (double) perItem;
            test.assertTrue(Math.abs(used - 5.06) < 0.14, "The three lanes must pay for 5.06 normal items in total, paid x" + used);
            test.succeed();
        });
    }

    @GameTest(template = "phase2", batch = "speedMigration")
    public static void speedAugmentsFromOlderSavesMoveToTheSpeedSlots(GameTestHelper test) {
        test.setBlock(MACHINE, MekanismBlocks.ENERGIZED_SMELTER.get());
        TileEntityEnergizedSmelter tile = test.getBlockEntity(MACHINE);
        fit(test, tile, stack("resonant_integral_component", 1));
        fit(test, tile, stack(BASIC_AMPLIFIER, 1));
        fit(test, tile, stack(BASIC_AMPLIFIER, 1));
        var level = test.getLevel();
        var saved = tile.saveWithFullMetadata(level.registryAccess());
        CompoundTag installed = saved.getCompound("neoforge:attachments").getCompound("mekexothermic:installed_upgrades");
        installed.putInt("version", 2);
        installed.put("augments", installed.get("speed"));
        installed.remove("speed");
        var restored = BlockEntity.loadStatic(tile.getBlockPos(), tile.getBlockState(), saved, level.registryAccess());
        level.setBlockEntity(restored);
        test.assertTrue(MachineUpgrades.speedAmplifier(restored, 0).is(item(BASIC_AMPLIFIER))
                        && MachineUpgrades.speedAmplifier(restored, 1).is(item(BASIC_AMPLIFIER))
                        && MachineUpgrades.augment(restored, 0).isEmpty() && Math.abs(MachineUpgrades.speed(restored) - 2.8) < 1e-6,
                "Both old speed augments must work from the speed slots");
        test.succeed();
    }

    @GameTest(template = "phase2", batch = "speedMigration")
    @SuppressWarnings("removal")
    public static void theFormerFourthAmplifierGoesBackToThePlayer(GameTestHelper test) {
        test.setBlock(MACHINE, MekanismBlocks.ENERGIZED_SMELTER.get());
        TileEntityEnergizedSmelter tile = test.getBlockEntity(MACHINE);
        for (int slot = 0; slot < MachineUpgrades.SPEED_SOCKETS; slot++) fit(test, tile, stack(BASIC_AMPLIFIER, 1));
        var level = test.getLevel();
        var saved = tile.saveWithFullMetadata(level.registryAccess());
        var sockets = saved.getCompound("neoforge:attachments").getCompound("mekexothermic:installed_upgrades").getList("speed", Tag.TAG_COMPOUND);
        var fourth = sockets.getCompound(0).copy();
        fourth.putInt("slot", 3);
        sockets.add(fourth);
        var restored = (TileEntityMekanism) BlockEntity.loadStatic(tile.getBlockPos(), tile.getBlockState(), saved, level.registryAccess());
        level.setBlockEntity(restored);
        assertSpeed(test, restored, 1.6);
        var player = test.makeMockServerPlayerInLevel();
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        try {
            for (int i = 0; i < 2; i++) {
                restored.openGui(player);
                test.assertTrue(player.getInventory().countItem(item(BASIC_AMPLIFIER)) == 1, "Opening the machine must hand back the fourth amplifier once");
                player.closeContainer();
            }
            assertSpeed(test, restored, 1.6);
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        test.succeed();
    }

    @GameTest(template = "phase2", batch = "growerWithoutFertilizer", timeoutTicks = 160)
    public static void growerRunsOnSeedWaterAndPowerAlone(GameTestHelper test) {
        test.setBlock(MACHINE, OrganicInfuserBlocks.BLOCK.get());
        OrganicInfuserTile tile = test.getBlockEntity(MACHINE);
        fit(test, tile, stack("stellar_integral_component", 1));
        test.onEachTick(() -> tile.energy().setEnergy(tile.energy().getMaxEnergy()));
        tile.liquid().setStack(new FluidStack(Fluids.WATER, 250));
        tile.getInventorySlots(null).getFirst().setStack(new ItemStack(Items.WHEAT_SEEDS));
        // 500 ticks at x4 speed.
        test.runAfterDelay(135, () -> {
            test.assertTrue(tile.getInventorySlots(null).stream().anyMatch(slot -> slot.getStack().is(Items.WHEAT)) && tile.liquid().isEmpty(),
                    "The grower must harvest wheat without any fertilizer");
            test.succeed();
        });
    }

    private static IEnergyContainer energy(GameTestHelper test) {
        return ((TileEntityMekanism) test.getBlockEntity(MACHINE)).getEnergyContainers(null).getFirst();
    }

    private static long finished(GameTestHelper test) {
        return ((TileEntityMekanism) test.getBlockEntity(MACHINE)).getInventorySlots(null).stream()
                .filter(slot -> slot instanceof OutputInventorySlot && slot.getStack().is(Items.IRON_INGOT)).count();
    }

    private static void assertSpeed(GameTestHelper test, BlockEntity tile, double expected) {
        double speed = MachineUpgrades.speed(tile);
        test.assertTrue(Math.abs(speed - expected) < 1e-6, "Runs at x" + speed + ", expected x" + expected);
    }

    private static void fit(GameTestHelper test, BlockEntity tile, ItemStack part) {
        var name = part.toString();
        var result = MachineUpgrades.installMachinePart(tile, part, -1);
        test.assertTrue(result == InstallResult.INSTALLED && part.isEmpty(), "Could not install " + name + ": " + result);
    }

    private static Item item(String path) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(Exothermic.MOD_ID, path))
                .orElseThrow(() -> new IllegalStateException("Missing item " + path));
    }

    private static ItemStack stack(String path, int count) {
        return new ItemStack(item(path), count);
    }
}
