package com.zombieclient.mixin;

import com.zombieclient.Module;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    private static void zombie$fire(CallbackInfo ci) {
        if (Module.LOW_FIRE.enabled) ci.cancel();
    }

    @Inject(method = "renderWater", at = @At("HEAD"), cancellable = true)
    private static void zombie$water(CallbackInfo ci) {
        if (Module.NO_WATER.enabled) ci.cancel();
    }
}
