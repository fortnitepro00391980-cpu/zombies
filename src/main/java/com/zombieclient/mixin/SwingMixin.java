package com.zombieclient.mixin;

import com.zombieclient.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class SwingMixin {
    @Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true)
    private void zombie$swing(CallbackInfoReturnable<Integer> cir) {
        if (Module.SLOW_SWING.enabled && (Object) this == Minecraft.getInstance().player)
            cir.setReturnValue(cir.getReturnValue() * 2);
    }
}
