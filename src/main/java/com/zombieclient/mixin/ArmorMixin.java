package com.zombieclient.mixin;

import com.zombieclient.Module;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public class ArmorMixin {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void zombie$armor(CallbackInfo ci) {
        if (Module.INVIS_ARMOR.enabled) ci.cancel();
    }
}
