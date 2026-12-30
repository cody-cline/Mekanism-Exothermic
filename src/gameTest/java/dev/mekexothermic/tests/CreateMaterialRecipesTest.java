package dev.mekexothermic.tests;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Plates, alloys and crushed ores through Create's own machines and the Diesel Generators hammer. */
@GameTestHolder("mekexothermiccreateqa")
@PrefixGameTestTemplate(false)
public final class CreateMaterialRecipesTest {
    private static final String MKE = "mekexothermic:";
    private static final String MEK = "mekanism:";
    private static final String MC = "minecraft:";
    private static final String PRESS = "create/mechanical_press/";
    private static final String MIXER = "create/mechanical_mixer/";
    private static final String HAMMER = "createdieselgenerators/hammer/";
    private static final boolean CREATE = ModList.get().isLoaded("create");
    private static final boolean DIESEL = ModList.get().isLoaded("createdieselgenerators");
    private static final boolean ADDITION = ModList.get().isLoaded("createaddition");
    private static final boolean AD_ASTRA = ModList.get().isLoaded("ad_astra");
    private static final boolean IMMERSIVE = ModList.get().isLoaded("immersiveengineering");
    private static final Set<String> IMMERSIVE_PLATES = Set.of("constantan", "electrum", "lead", "nickel", "silver", "steel");
    private static final List<String> CRUSHED = List.of("nickel", "silver");
    private static final List<String> METALS = List.of("bronze", "constantan", "electrum", "enderium", "invar", "lead", "lumium",
            "nickel", "signalum", "silver", "steel");
    private static final List<Alloy> ALLOYS = List.of(
            new Alloy("electrum", 2, false, MC + "gold_ingot", MKE + "silver_ingot"),
            new Alloy("constantan", 2, false, MC + "copper_ingot", MKE + "nickel_ingot"),
            new Alloy("invar", 3, false, MC + "iron_ingot*2", MKE + "nickel_ingot"),
            new Alloy("signalum", 4, true, MC + "copper_ingot*3", MKE + "silver_ingot", MC + "redstone*4"),
            new Alloy("lumium", 4, true, MEK + "ingot_tin*3", MKE + "silver_ingot", MC + "glowstone_dust*2"),
            new Alloy("enderium", 2, true, MEK + "ingot_lead*3", MEK + "dust_diamond", MC + "ender_pearl*2"),
            new Alloy("soul_infused", 2, true, MKE + "soul_sand_dust*2", MC + "iron_ingot", MC + "copper_ingot"),
            new Alloy("twinite", 2, true, MEK + "ingot_tin*2", MC + "blaze_rod", MC + "obsidian"),
            new Alloy("shellite", 2, true, MC + "shulker_shell*2", MEK + "ingot_lead", MKE + "nickel_ingot"),
            new Alloy("melodium", 2, true, MC + "amethyst_shard*4", MC + "chorus_fruit*4", MC + "gold_ingot*2"),
            new Alloy("prismalium", 2, true, MC + "prismarine_crystals", MC + "prismarine_shard*3", MKE + "nickel_ingot*2"),
            new Alloy("dragonsteel", 2, true, MKE + "ancient_dust*2", MKE + "cinnabar", MKE + "enderium_ingot"),
            new Alloy("abyssal", 2, true, MKE + "ancient_dust*2", MC + "netherite_ingot", MC + "echo_shard"),
            new Alloy("stellarium", 4, true, MC + "netherite_ingot*4", MC + "nether_star", MC + "clay_ball*4"));

    @GameTest(template = "phase2", batch = "createMaterialRecipes")
    public static void everyRecipeFollowsItsModConditions(GameTestHelper test) {
        int loaded = 0;
        for (var metal : METALS) {
            boolean covered = IMMERSIVE && IMMERSIVE_PLATES.contains(metal) || ADDITION && metal.equals("electrum");
            loaded += check(test, PRESS + metal + "_plate", CREATE && !covered && !(AD_ASTRA && metal.equals("steel")),
                    "create:pressing", metal + "_plate", 1);
            // Diesel Generators has hammer recipes for every Immersive Engineering plate but lead.
            loaded += check(test, HAMMER + metal + "_plate", DIESEL && (metal.equals("lead") || !covered),
                    "createdieselgenerators:hammering", metal + "_plate", 1);
        }
        for (var alloy : ALLOYS) {
            boolean covered = ADDITION && (alloy.name().equals("electrum") || IMMERSIVE && alloy.name().equals("constantan"));
            loaded += check(test, MIXER + alloy.name(), CREATE && !covered, "create:mixing", alloy.name() + "_ingot", alloy.count());
        }
        for (var metal : CRUSHED) {
            boolean present = CREATE && !IMMERSIVE;
            loaded += check(test, "create/washing/crushed_raw_" + metal, present, "create:splashing", metal + "_nugget", 9);
            loaded += check(test, "create/smelting/crushed_raw_" + metal, present, "minecraft:smelting", metal + "_ingot", 1);
            loaded += check(test, "create/blasting/crushed_raw_" + metal, present, "minecraft:blasting", metal + "_ingot", 1);
        }
        LogUtils.getLogger().info("MKE_CREATE_MATERIAL_QA: {} recipes loaded, create {}, diesel generators {}, additions {}, ad astra {}, immersive {}",
                loaded, CREATE, DIESEL, ADDITION, AD_ASTRA, IMMERSIVE);
        test.succeed();
    }

    @GameTest(template = "phase2", batch = "createMaterialRecipes")
    public static void everyInputHasExactlyOneRecipe(GameTestHelper test) {
        if (!CREATE) {
            test.succeed();
            return;
        }
        for (var metal : METALS) {
            for (var ingot : BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.create(ResourceLocation.parse("c:ingots/" + metal)))) {
                one(test, lookup(test, "create:pressing", new ItemStack(ingot)), "Pressing " + ingot);
                if (DIESEL) {
                    one(test, lookup(test, "createdieselgenerators:hammering", new ItemStack(ingot)), "Hammering " + ingot);
                }
            }
        }
        for (var metal : CRUSHED) {
            for (var type : List.of("create:splashing", "minecraft:smelting", "minecraft:blasting")) {
                one(test, lookup(test, type, stack("create:crushed_raw_" + metal)), type + " of crushed " + metal);
            }
        }
        // A mixer also runs shapeless crafting recipes, whatever the heat.
        for (var alloy : ALLOYS) {
            var single = new ArrayList<ItemStack>();
            alloy.inputs().forEach(input -> {
                for (int i = 0; i < input.getCount(); i++) {
                    single.add(input.copyWithCount(1));
                }
            });
            one(test, test.getLevel().getRecipeManager().getRecipes().stream()
                    .filter(recipe -> type(recipe).equals("create:mixing")
                            || recipe.value() instanceof CraftingRecipe && !(recipe.value() instanceof ShapedRecipe))
                    .filter(recipe -> recipe.value().getIngredients().size() == single.size()
                            && RecipeMatcher.findMatches(single, recipe.value().getIngredients()) != null)
                    .toList(), "Mixing " + alloy.name());
        }
        test.succeed();
    }

    @GameTest(template = "phase2", batch = "createMaterialRecipes", timeoutTicks = 400)
    public static void poweredPressesMakeEveryPlate(GameTestHelper test) {
        if (!CREATE) {
            test.succeed();
            return;
        }
        var origin = origin(test, 68);
        for (int i = 0; i < METALS.size(); i++) {
            var depot = grid(origin, i, 6, 2, 3);
            place(test, depot, "create:depot");
            place(test, depot.above(2), "create:mechanical_press[facing=north]");
            motor(test, depot.above(2).north(), "south");
            insert(test, depot, List.of(stack(ingot(METALS.get(i)))));
        }
        test.succeedWhen(() -> {
            for (int i = 0; i < METALS.size(); i++) {
                var metal = METALS.get(i);
                made(test, PRESS + metal + "_plate", contents(test, grid(origin, i, 6, 2, 3)), metal + "_plate", "c:plates/" + metal, 1);
            }
        });
    }

    @GameTest(template = "phase2", batch = "createMaterialRecipes", timeoutTicks = 400)
    public static void poweredMixersMakeEveryAlloyAtItsHeat(GameTestHelper test) {
        if (!CREATE) {
            test.succeed();
            return;
        }
        var origin = origin(test, 74);
        for (int i = 0; i < ALLOYS.size(); i++) {
            mixer(test, grid(origin, i, 4, 3, 2), ALLOYS.get(i), ALLOYS.get(i).superheated() ? "seething" : "kindled");
        }
        var signalum = ALLOYS.get(3);
        var tooCold = grid(origin, ALLOYS.size(), 4, 3, 2);
        mixer(test, tooCold, signalum, "kindled");
        test.succeedWhen(() -> {
            for (int i = 0; i < ALLOYS.size(); i++) {
                var alloy = ALLOYS.get(i);
                made(test, MIXER + alloy.name(), contents(test, grid(origin, i, 4, 3, 2)), alloy.name() + "_ingot",
                        "c:ingots/" + alloy.name(), alloy.count());
            }
            test.assertTrue(contents(test, tooCold).size() == signalum.inputs().size(), "Signalum must not mix without superheating");
        });
    }

    @GameTest(template = "phase2", batch = "createMaterialRecipes", timeoutTicks = 600)
    public static void crushedOresWashAndSmelt(GameTestHelper test) {
        if (!CREATE) {
            test.succeed();
            return;
        }
        var origin = origin(test, 80);
        for (int i = 0; i < CRUSHED.size(); i++) {
            var crushed = stack("create:crushed_raw_" + CRUSHED.get(i));
            var fan = grid(origin, i, 1, 1, 4);
            var water = fan.east();
            for (var side : List.of(water.below(), water.north(), water.south())) {
                place(test, side, MC + "glass");
            }
            place(test, fan.east(2), "create:depot");
            place(test, water, MC + "water");
            place(test, fan, "create:encased_fan[facing=east]");
            motor(test, fan.west(), "east");
            insert(test, fan.east(2), List.of(crushed));
            for (var furnace : List.of(fan.east(4), fan.east(6))) {
                place(test, furnace, MC + (furnace.equals(fan.east(4)) ? "furnace" : "blast_furnace"));
                var slots = test.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, furnace, null);
                slots.insertItem(0, crushed.copy(), false);
                slots.insertItem(1, new ItemStack(Items.COAL), false);
            }
        }
        test.succeedWhen(() -> {
            for (int i = 0; i < CRUSHED.size(); i++) {
                var metal = CRUSHED.get(i);
                var fan = grid(origin, i, 1, 1, 4);
                made(test, "create/washing/crushed_raw_" + metal, contents(test, fan.east(2)), metal + "_nugget", "c:nuggets/" + metal, 9);
                made(test, "create/smelting/crushed_raw_" + metal, contents(test, fan.east(4)), metal + "_ingot", "c:ingots/" + metal, 1);
                made(test, "create/blasting/crushed_raw_" + metal, contents(test, fan.east(6)), metal + "_ingot", "c:ingots/" + metal, 1);
            }
        });
    }

    @GameTest(template = "phase2", batch = "createMaterialRecipes")
    public static void hammerBeatsEveryIngotIntoOnePlate(GameTestHelper test) {
        if (!DIESEL) {
            test.succeed();
            return;
        }
        for (var metal : METALS) {
            var player = test.makeMockPlayer(GameType.SURVIVAL);
            var hammer = stack("createdieselgenerators:hammer");
            player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
            player.setItemInHand(InteractionHand.OFF_HAND, stack(ingot(metal)));
            hammer.use(test.getLevel(), player, InteractionHand.MAIN_HAND);
            hammer.finishUsingItem(test.getLevel(), player);
            test.assertTrue(player.getOffhandItem().isEmpty() && hammer.getDamageValue() == 1, "The hammer must work the ingot once");
            made(test, HAMMER + metal + "_plate",
                    player.getInventory().items.stream().filter(held -> !held.isEmpty() && held != hammer).toList(),
                    metal + "_plate", "c:plates/" + metal, 1);
        }
        test.succeed();
    }

    private static int check(GameTestHelper test, String path, boolean present, String type, String result, int count) {
        var recipe = test.getLevel().getRecipeManager().byKey(id(path));
        test.assertTrue(recipe.isPresent() == present, path + (present ? " must load" : " must not load"));
        if (present) {
            var ingredients = recipe.get().value().getIngredients();
            test.assertTrue(type(recipe.get()).equals(type), path + " must be a " + type + " recipe");
            test.assertTrue(!ingredients.isEmpty() && ingredients.stream().noneMatch(Ingredient::hasNoItems),
                    path + " must have an item for every ingredient");
            test.assertTrue(ItemStack.matches(recipe.get().value().getResultItem(test.getLevel().registryAccess()),
                    stack(MKE + result + "*" + count)), path + " must make " + count + " " + result);
        }
        return present ? 1 : 0;
    }

    private static List<RecipeHolder<?>> lookup(GameTestHelper test, String type, ItemStack input) {
        return test.getLevel().getRecipeManager().getRecipes().stream().filter(recipe -> type(recipe).equals(type)
                && recipe.value().getIngredients().size() == 1 && recipe.value().getIngredients().getFirst().test(input)).toList();
    }

    private static void one(GameTestHelper test, List<RecipeHolder<?>> recipes, String use) {
        test.assertTrue(recipes.size() == 1, use + " must match one recipe, found " + recipes.stream().map(RecipeHolder::id).toList());
    }

    /** Our item if our recipe is loaded, otherwise the item of the mod that already covers this input. */
    private static void made(GameTestHelper test, String recipe, List<ItemStack> found, String result, String tag, int count) {
        boolean ours = test.getLevel().getRecipeManager().byKey(id(recipe)).isPresent();
        test.assertTrue(found.size() == 1 && found.getFirst().getCount() == count
                        && found.getFirst().is(ItemTags.create(ResourceLocation.parse(tag)))
                        && found.getFirst().is(stack(MKE + result).getItem()) == ours,
                recipe + " must leave only its " + count + " " + result + ", found " + found);
    }

    private static void mixer(GameTestHelper test, BlockPos basin, Alloy alloy, String heat) {
        place(test, basin.below(), "create:blaze_burner[blaze=" + heat + "]");
        var fuel = new CompoundTag();
        fuel.putBoolean("isCreative", true);
        test.getLevel().getBlockEntity(basin.below()).loadWithComponents(fuel, test.getLevel().registryAccess());
        place(test, basin, "create:basin");
        place(test, basin.above(2), "create:mechanical_mixer");
        place(test, basin.above(2).east(), "create:cogwheel[axis=y]");
        motor(test, basin.above(3).east(), "down");
        insert(test, basin, alloy.inputs());
    }

    private static void motor(GameTestHelper test, BlockPos at, String facing) {
        place(test, at, "create:creative_motor[facing=" + facing + "]");
        var speed = new CompoundTag();
        speed.putInt("ScrollValue", 256);
        test.getLevel().getBlockEntity(at).loadWithComponents(speed, test.getLevel().registryAccess());
    }

    private static void place(GameTestHelper test, BlockPos at, String state) {
        try {
            test.getLevel().setBlockAndUpdate(at, BlockStateParser.parseForBlock(test.getLevel().holderLookup(Registries.BLOCK),
                    state, false).blockState());
        } catch (CommandSyntaxException broken) {
            throw new IllegalArgumentException(state, broken);
        }
    }

    private static IItemHandler items(GameTestHelper test, BlockPos at) {
        var handler = test.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, at, null);
        test.assertTrue(handler != null, "Expected an inventory at " + at);
        return handler;
    }

    private static void insert(GameTestHelper test, BlockPos at, List<ItemStack> stacks) {
        for (var stack : stacks) {
            test.assertTrue(ItemHandlerHelper.insertItem(items(test, at), stack.copy(), false).isEmpty(), at + " must accept " + stack);
        }
    }

    private static List<ItemStack> contents(GameTestHelper test, BlockPos at) {
        var handler = items(test, at);
        var found = new ArrayList<ItemStack>();
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            if (!handler.getStackInSlot(slot).isEmpty()) {
                found.add(handler.getStackInSlot(slot));
            }
        }
        return found;
    }

    private static String ingot(String metal) {
        return Set.of("bronze", "lead", "steel").contains(metal) ? MEK + "ingot_" + metal : MKE + metal + "_ingot";
    }

    private static String type(RecipeHolder<?> recipe) {
        return BuiltInRegistries.RECIPE_TYPE.getKey(recipe.value().getType()).toString();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("mekexothermic", "integration/" + path);
    }

    /** {@code id} or {@code id*count}. */
    private static ItemStack stack(String text) {
        var parts = text.split("\\*");
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(parts[0])).orElseThrow(),
                parts.length == 1 ? 1 : Integer.parseInt(parts[1]));
    }

    private static BlockPos origin(GameTestHelper test, int height) {
        var base = test.absolutePos(new BlockPos(1, 1, 1));
        var chunk = new ChunkPos(base);
        return new BlockPos(chunk.getMinBlockX() + 2, base.getY() + height, chunk.getMinBlockZ() + 2);
    }

    private static BlockPos grid(BlockPos origin, int index, int columns, int x, int z) {
        return origin.offset(x * (index % columns), 0, z * (index / columns));
    }

    private record Alloy(String name, int count, boolean superheated, String... items) {
        List<ItemStack> inputs() {
            return Arrays.stream(items).map(CreateMaterialRecipesTest::stack).toList();
        }
    }
}
