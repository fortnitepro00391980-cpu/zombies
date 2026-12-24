package com.zombieclient.mixin;

import com.zombieclient.Module;
import com.zombieclient.ZombieClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zombie$zoom(Camera camera, float delta, boolean useSetting, CallbackInfoReturnable<Float> cir) {
        if (useSetting && ZombieClient.zooming()) cir.setReturnValue(cir.getReturnValue() / 4.0F);
    }

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void zombie$hurt(CallbackInfo ci) {
        if (Module.NO_HURT_CAM.enabled) ci.cancel();
    }

    @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
    private void zombie$totem(CallbackInfo ci) {
        if (Module.NO_TOTEM.enabled) ci.cancel();
    }
}
