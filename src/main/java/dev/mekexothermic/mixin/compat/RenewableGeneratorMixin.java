package dev.mekexothermic.mixin.compat;

import dev.mekexothermic.integration.mekanism.NativeGenerator;
import mekanism.api.math.MathUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {"mekanism.generators.common.tile.TileEntitySolarGenerator", "mekanism.generators.common.tile.TileEntityWindGenerator",
        "com.jerry.meklg.common.tile.generator.TileEntityLargeWindGenerator",
        "com.CompactMekanismMachines.common.tile.TileEntityCompressedWindGenerator", "jp.example.mekanismgizmo.block.WindFusionBlockEntity",
        "com.pockyl.mekanismadvancedgenerators.blockentity.SolarGeneratorBlockEntity"}, remap = false)
abstract class RenewableGeneratorMixin implements NativeGenerator.ProductionMeter {
    @Unique private long mekexothermic$lastProduction;

    @Inject(method = "onUpdateServer", at = @At("HEAD"))
    private void mekexothermic$beginGenerationTick(CallbackInfoReturnable<Boolean> callback) {
        mekexothermic$lastProduction = 0;
    }

    @Override
    public void mekexothermic$recordProduction(long accepted) {
        mekexothermic$lastProduction = MathUtils.addClamped(mekexothermic$lastProduction, accepted);
    }

    @Override
    public long mekexothermic$lastProduction() {
        return mekexothermic$lastProduction;
    }
}
