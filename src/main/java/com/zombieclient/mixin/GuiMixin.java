package com.zombieclient.mixin;

import com.zombieclient.Module;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void zombie$crosshair(CallbackInfo ci) {
        if (Module.CROSSHAIR.enabled) ci.cancel();
    }

    @Inject(method = "renderVignette", at = @At("HEAD"), cancellable = true)
    private void zombie$vignette(CallbackInfo ci) {
        if (Module.NO_VIGNETTE.enabled) ci.cancel();
    }

    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void zombie$scoreboard(CallbackInfo ci) {
        if (Module.NO_SCOREBOARD.enabled) ci.cancel();
    }

    @Inject(method = "renderTitle", at = @At("HEAD"), cancellable = true)
    private void zombie$title(CallbackInfo ci) {
        if (Module.NO_TITLES.enabled) ci.cancel();
    }
}
