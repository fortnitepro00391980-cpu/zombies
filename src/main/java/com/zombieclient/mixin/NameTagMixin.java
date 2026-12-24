package com.zombieclient.mixin;

import com.zombieclient.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AvatarRenderer.class)
public class NameTagMixin {
    // Vanilla never shows your own name tag, so turn it on for third person.
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z", at = @At("HEAD"), cancellable = true)
    private void zombie$own(Avatar avatar, double distance, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (Module.NAMETAG.enabled && avatar == mc.player && mc.screen == null && !mc.options.hideGui)
            cir.setReturnValue(true);
    }
}
