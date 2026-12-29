package dev.mekexothermic.mixin.compat;

import dev.mekexothermic.client.AdaptiveMachineTab;
import mekanism.client.gui.GuiMekanism;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** Keep the addon's render, click and JEI exclusion bounds together when a sidebar is clipped or occupied. */
@Pseudo
@Mixin(targets = {"com.beipuo.mekenergistics.client.overlay.MePatternWindowOverlay",
        "com.beipuo.mekenergistics.client.overlay.MeInterfaceWindowOverlay"}, remap = false)
abstract class MeFactoryOverlayMixin {
    @ModifyArgs(method = "buttonBounds", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/beipuo/mekenergistics/client/overlay/MePatternWindowOverlay$ButtonBounds;<init>(II)V"))
    private static void mekexothermic$pattern(Args args, GuiMekanism<?> screen) {
        mekexothermic$keepVisible(args, screen);
    }

    @ModifyArgs(method = "buttonBounds", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/beipuo/mekenergistics/client/overlay/MeInterfaceWindowOverlay$ButtonBounds;<init>(II)V"))
    private static void mekexothermic$interface(Args args, GuiMekanism<?> screen) {
        mekexothermic$keepVisible(args, screen);
    }

    @Unique
    private static void mekexothermic$keepVisible(Args args, GuiMekanism<?> screen) {
        var area = AdaptiveMachineTab.overlayArea(screen, args.get(0), args.get(1));
        if (area != null) {
            args.set(0, area.getX());
            args.set(1, area.getY());
        }
    }
}
