package dev.mekexothermic.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.mekexothermic.integration.mekanism.NativeGenerator;
import dev.mekexothermic.upgrade.MachineUpgrades;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.energy.IEnergyContainer;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableDouble;
import mekanism.common.inventory.container.sync.SyncableLong;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.CompactMekanismMachines.common.tile.TileEntityCompactIndustrialTurbine", remap = false)
abstract class CompactTurbineEfficiencyMixin implements NativeGenerator.SteamTurbine {
    @Shadow(remap = false) public long clientFlow;
    @Shadow(remap = false) public static double getEnergyMultiplier() { throw new AssertionError(); }
    @Shadow(remap = false) public static double getRate() { throw new AssertionError(); }

    @Unique private long mekexothermic$production;
    @Unique private double mekexothermic$clientMaximum;

    @Inject(method = "onUpdateServer", at = @At("HEAD"))
    private void mekexothermic$resetMeters(CallbackInfoReturnable<Boolean> callback) {
        // The addon's early exit for an empty tank or a redstone stop leaves the old flow on screen.
        clientFlow = 0;
        mekexothermic$production = 0;
    }

    @ModifyExpressionValue(method = "onUpdateServer", at = @At(value = "INVOKE",
            target = "Lcom/CompactMekanismMachines/common/tile/TileEntityCompactIndustrialTurbine;getEnergyMultiplier()D"))
    private double mekexothermic$boostYield(double perSteam) {
        return mekexothermic$steamYield(perSteam);
    }

    @Unique
    private double mekexothermic$steamYield(double perSteam) {
        // Change the conversion before the addon's headroom check, steam debit and condensate credit.
        var tile = (TileEntityMekanism) (Object) this;
        if (perSteam < 1.0E-5 || !Double.isFinite(perSteam) || !MachineUpgrades.hasInstalledParts(tile)) return perSteam;
        double boosted = perSteam * MachineUpgrades.stats(tile).generatorEfficiencyMultiplier().doubleValue();
        return Double.isFinite(boosted) ? boosted : perSteam;
    }

    @WrapOperation(method = "onUpdateServer", at = @At(value = "INVOKE",
            target = "Lmekanism/api/energy/IEnergyContainer;insert(JLmekanism/api/Action;Lmekanism/api/AutomationType;)J"))
    private long mekexothermic$meterOutput(IEnergyContainer buffer, long amount, Action action, AutomationType automation,
            Operation<Long> original) {
        long remainder = original.call(buffer, amount, action, automation);
        if (action.execute()) mekexothermic$production = amount - remainder;
        return remainder;
    }

    @ModifyReturnValue(method = "getProductionRate", at = @At("RETURN"))
    private long mekexothermic$actualProduction(long nominal) {
        return mekexothermic$production;
    }

    @ModifyReturnValue(method = "getMaxProduction", at = @At("RETURN"))
    private double mekexothermic$maxProduction(double nominal) {
        var tile = (TileEntityMekanism) (Object) this;
        if (tile.getLevel() instanceof ServerLevel world && world.getServer().isSameThread() && !tile.isRemoved()) {
            return Math.min(Double.MAX_VALUE, getRate() * mekexothermic$steamYield(getEnergyMultiplier()));
        }
        return mekexothermic$clientMaximum;
    }

    @Override
    public void mekexothermic$trackOutput(MekanismContainer menu) {
        menu.track(SyncableLong.create(this::getProductionRate, value -> mekexothermic$production = value));
        menu.track(SyncableDouble.create(this::getMaxProduction, value -> mekexothermic$clientMaximum = value));
    }
}
