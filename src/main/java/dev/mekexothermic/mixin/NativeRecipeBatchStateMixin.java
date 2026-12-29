package dev.mekexothermic.mixin;

import dev.mekexothermic.integration.mekanism.ExternalMachineBatch;
import mekanism.api.recipes.cache.CachedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = CachedRecipe.class, remap = false)
abstract class NativeRecipeBatchStateMixin implements ExternalMachineBatch {
    @Unique private boolean mekexothermic$externalBatch;

    @Override
    public void mekexothermic$markExternalBatch() {
        mekexothermic$externalBatch = true;
    }

    @Override
    public boolean mekexothermic$hasExternalBatch() {
        return mekexothermic$externalBatch;
    }
}
