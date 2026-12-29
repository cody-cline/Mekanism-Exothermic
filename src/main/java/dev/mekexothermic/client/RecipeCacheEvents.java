package dev.mekexothermic.client;

import dev.mekexothermic.Exothermic;
import dev.mekexothermic.recipe.AdaptiveBrewingRecipes;
import dev.mekexothermic.recipe.AdaptiveMetalworkingRecipes;
import dev.mekexothermic.recipe.AdaptivePressingRecipes;
import dev.mekexothermic.recipe.AdaptiveProcessingRecipes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;

@EventBusSubscriber(modid = Exothermic.MOD_ID, value = Dist.CLIENT)
public final class RecipeCacheEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void recipesUpdated(RecipesUpdatedEvent event) {
        AdaptiveBrewingRecipes.invalidate(event.getRecipeManager());
        AdaptiveProcessingRecipes.invalidate(event.getRecipeManager());
        AdaptivePressingRecipes.invalidate(event.getRecipeManager());
        AdaptiveMetalworkingRecipes.invalidate(event.getRecipeManager());
    }
}
