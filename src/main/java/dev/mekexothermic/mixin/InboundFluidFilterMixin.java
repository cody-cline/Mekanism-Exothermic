package dev.mekexothermic.mixin;

import dev.mekexothermic.upgrade.MachineUpgrades;
import mekanism.api.Action;
import mekanism.api.fluid.ISidedFluidHandler;
import mekanism.common.capabilities.proxy.ProxyFluidHandler;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ProxyFluidHandler.class, remap = false)
abstract class InboundFluidFilterMixin {
    @Shadow @Final private ISidedFluidHandler fluidHandler;

    @Inject(method = "insertFluid(ILnet/neoforged/neoforge/fluids/FluidStack;Lmekanism/api/Action;)Lnet/neoforged/neoforge/fluids/FluidStack;",
            at = @At("HEAD"), cancellable = true)
    private void mekexothermic$filterTank(int tank, FluidStack stack, Action action, CallbackInfoReturnable<FluidStack> result) {
        if (mekexothermic$rejects(stack)) {
            result.setReturnValue(stack);
        }
    }

    @Inject(method = "insertFluid(Lnet/neoforged/neoforge/fluids/FluidStack;Lmekanism/api/Action;)Lnet/neoforged/neoforge/fluids/FluidStack;",
            at = @At("HEAD"), cancellable = true)
    private void mekexothermic$filterHandler(FluidStack stack, Action action, CallbackInfoReturnable<FluidStack> result) {
        if (mekexothermic$rejects(stack)) {
            result.setReturnValue(stack);
        }
    }

    @Inject(method = "isFluidValid", at = @At("HEAD"), cancellable = true)
    private void mekexothermic$filterValidity(int tank, FluidStack stack, CallbackInfoReturnable<Boolean> result) {
        if (mekexothermic$rejects(stack)) {
            result.setReturnValue(false);
        }
    }

    @Unique
    private boolean mekexothermic$rejects(FluidStack stack) {
        return !stack.isEmpty() && fluidHandler instanceof BlockEntity tile && !MachineUpgrades.admitsFluidInput(tile, stack);
    }
}
