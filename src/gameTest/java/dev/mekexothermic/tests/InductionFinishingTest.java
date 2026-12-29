package dev.mekexothermic.tests;

import dev.mekexothermic.machine.InductionReclaimerBlocks.Variant;
import dev.mekexothermic.machine.InductionReclaimerTile;
import dev.mekexothermic.machine.SolidProcessorBlocks;
import dev.mekexothermic.machine.SolidProcessorTile;
import java.util.ArrayList;
import java.util.List;
import mekanism.api.RelativeSide;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder("mekexothermictest")
@PrefixGameTestTemplate(false)
public final class InductionFinishingTest {

    @GameTest(template = "phase2", templateNamespace = "mekexothermiccreateqa", batch = "inductionFinishingCatalog", timeoutTicks = 190)
    public static void dustAndPlateReturnThroughInduction(GameTestHelper test) {
        var pos = origin(test, 313);
        var level = test.getLevel();
        var melts = new ArrayList<>(List.of(
                new Melt("mekanism:dust_iron", "minecraft:iron_ingot"), new Melt("mekanism:dust_gold", "minecraft:gold_ingot"),
                new Melt("mekanism:dust_copper", "minecraft:copper_ingot"), new Melt("mekexothermic:signalum_dust", "mekexothermic:signalum_ingot"),
                new Melt("mekexothermic:lumium_dust", "mekexothermic:lumium_ingot"), new Melt("mekexothermic:enderium_dust", "mekexothermic:enderium_ingot"),
                new Melt("mekexothermic:iron_plate", "minecraft:iron_ingot"), new Melt("mekexothermic:signalum_plate", "mekexothermic:signalum_ingot"),
                new Melt("mekexothermic:lumium_plate", "mekexothermic:lumium_ingot"), new Melt("mekexothermic:enderium_plate", "mekexothermic:enderium_ingot")
        ));
        for (String metal : List.of("tin", "lead", "bronze", "silver", "nickel", "invar", "electrum", "constantan")) {
            boolean nativeMetal = List.of("tin", "lead", "bronze").contains(metal);
            String dust = nativeMetal ? "mekanism:dust_" + metal : "mekexothermic:" + metal + "_dust";
            String ingot = nativeMetal ? "mekanism:ingot_" + metal : "mekexothermic:" + metal + "_ingot";
            melts.add(new Melt(dust, ingot));
            if (!metal.equals("tin")) melts.add(new Melt("mekexothermic:" + metal + "_plate", ingot));
        }
        var machines = new ArrayList<InductionReclaimerTile>();
        for (int i = 0; i < melts.size(); i++) {
            var tile = place(test, pos.offset((i % 3) * 2, (i / 3) * 2, 0), Variant.MACHINE);
            put(test, tile, RelativeSide.LEFT, 0, stack(melts.get(i).input(), 1));
            tile.energy().setEnergy(melts.get(i).output().startsWith("mekexothermic:") ? 4_000 : 2_400);
            machines.add(tile);
        }
        var gearInputs = List.of(new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_LEGGINGS), new ItemStack(Items.GOLDEN_AXE),
                new ItemStack(Items.WOODEN_HOE), new ItemStack(Items.LEATHER_HELMET));
        var gearOutputs = List.of(new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.GOLD_INGOT),
                new ItemStack(Items.COPPER_INGOT), new ItemStack(Items.COPPER_INGOT, 3));
        var recyclers = new ArrayList<InductionReclaimerTile>();
        for (int i = 0; i < gearInputs.size(); i++) {
            var tile = place(test, pos.south(6).offset(2 * (i % 2), 2 * (i / 2), 0), Variant.MACHINE);
            put(test, tile, RelativeSide.LEFT, 0, gearInputs.get(i));
            tile.energy().setEnergy(4_800);
            recyclers.add(tile);
        }

        var presses = new ArrayList<SolidProcessorTile>();
        var metals = List.of("copper", "iron");
        for (int i = 0; i < metals.size(); i++) {
            var at = pos.south(2).above(2 * i);
            level.setBlockAndUpdate(at, SolidProcessorBlocks.Variant.PRESS.block().defaultBlockState());
            var press = (SolidProcessorTile) level.getBlockEntity(at);
            press.getInventorySlots(null).getFirst().setStack(stack("minecraft:" + metals.get(i) + "_ingot", 1));
            press.energy().setEnergy(6_000);
            presses.add(press);
        }
        test.runAfterDelay(125, () -> {
            for (int i = 0; i < melts.size(); i++) {
                checkOutput(test, machines.get(i), stack(melts.get(i).output(), 1));
            }
            var returns = new ArrayList<InductionReclaimerTile>();
            for (int i = 0; i < metals.size(); i++) {
                var press = presses.get(i);
                var plate = test.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, press.getBlockPos(),
                        RelativeSide.FRONT.getDirection(press.getDirection())).extractItem(0, 64, false);
                test.assertTrue(ItemStack.matches(plate, stack("mekexothermic:" + metals.get(i) + "_plate", 1))
                                && press.energy().getEnergy() == 0,
                        "The mechanical press must make each plate without a die");
                var remelt = place(test, press.getBlockPos().east(2), Variant.MACHINE);
                put(test, remelt, RelativeSide.LEFT, 0, plate);
                remelt.energy().setEnergy(2_400);
                returns.add(remelt);
            }
            test.runAfterDelay(45, () -> {
                for (int i = 0; i < metals.size(); i++) {
                    checkOutput(test, returns.get(i), stack("minecraft:" + metals.get(i) + "_ingot", 1));
                }
                for (int i = 0; i < recyclers.size(); i++) {
                    checkOutput(test, recyclers.get(i), gearOutputs.get(i));
                }
                test.succeed();
            });
        });
    }

    @GameTest(template = "phase2", batch = "inductionEnchantedRecycling", timeoutTicks = 205)
    public static void aDamagedEnchantedHelmetRecyclesIntoItsIngots(GameTestHelper test) {
        var tile = place(test, origin(test, 324), Variant.MACHINE);
        var helmet = new ItemStack(Items.GOLDEN_HELMET);
        helmet.setDamageValue(helmet.getMaxDamage() - 1);
        var enchants = test.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        helmet.enchant(enchants.getHolderOrThrow(Enchantments.PROTECTION), 2);
        put(test, tile, RelativeSide.LEFT, 0, helmet);
        tile.energy().setEnergy(4_800);
        test.runAfterDelay(86, () -> {
            checkOutput(test, tile, new ItemStack(Items.GOLD_INGOT, 3));
            test.succeed();
        });
    }

    @GameTest(template = "phase2", batch = "inductionBlockedOutput", timeoutTicks = 200)
    public static void aBlockedOutputPausesWithoutSpendingAnything(GameTestHelper test) {
        var tile = place(test, origin(test, 331), Variant.MACHINE);
        put(test, tile, RelativeSide.LEFT, 0, new ItemStack(Items.GRAVEL));
        tile.energy().setEnergy(6_400);
        var blocked = tile.getInventorySlots(null).get(2);
        blocked.setStack(new ItemStack(Items.FLINT, 64));
        test.runAfterDelay(6, () -> {
            test.assertTrue(tile.progressTicks() == 0 && tile.energy().getEnergy() == 6_400
                            && tile.getInventorySlots(null).getFirst().getCount() == 1 && blocked.getCount() == 64,
                    "A real output blockage must still pause without spending energy or inputs");
            blocked.setEmpty();
            test.runAfterDelay(86, () -> {
                checkOutput(test, tile, new ItemStack(Items.FLINT));
                test.succeed();
            });
        });
    }

    private static void checkOutput(GameTestHelper test, InductionReclaimerTile tile, ItemStack expected) {
        var output = port(test, tile, RelativeSide.FRONT).extractItem(0, 64, false);
        test.assertTrue(ItemStack.matches(output, expected) && tile.energy().getEnergy() == 0 && tile.getInventorySlots(null).getFirst().isEmpty(),
                "Induction must finish exactly " + expected + " for the supplied inputs and energy");
    }

    private static ItemStack stack(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElseThrow(), count);
    }

    private static BlockPos origin(GameTestHelper test, int height) {
        var at = test.absolutePos(new BlockPos(1, 1, 1));
        var chunk = new ChunkPos(at);
        return new BlockPos(chunk.getMinBlockX() + 4, at.getY() + height, chunk.getMinBlockZ() + 6);
    }

    private static InductionReclaimerTile place(GameTestHelper test, BlockPos pos, Variant variant) {
        // Another test may have left a filled machine here.
        test.getLevel().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        test.getLevel().setBlockAndUpdate(pos, variant.block().defaultBlockState());
        return (InductionReclaimerTile) test.getLevel().getBlockEntity(pos);
    }

    private static IItemHandler port(GameTestHelper test, InductionReclaimerTile tile, RelativeSide side) {
        return test.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, tile.getBlockPos(), side.getDirection(tile.getDirection()));
    }

    private static void put(GameTestHelper test, InductionReclaimerTile tile, RelativeSide side, int lane, ItemStack stack) {
        test.assertTrue(port(test, tile, side).insertItem(lane, stack, false).isEmpty(), "Native input must accept " + stack);
    }

    private record Melt(String input, String output) {
    }
}
