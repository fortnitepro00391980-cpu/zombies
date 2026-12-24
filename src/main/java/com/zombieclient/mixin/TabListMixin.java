package com.zombieclient.mixin;

import com.zombieclient.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTabOverlay.class)
public class TabListMixin {
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void zombie$tab(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
        Component name = cir.getReturnValue();
        var me = Minecraft.getInstance().player;
        if (Module.MY_LOGO.enabled && me != null && me.getUUID().equals(info.getProfile().id())) {
            Component icon = Component.literal("\uE000").withStyle(Style.EMPTY.withColor(0xFFFFFF)
                    .withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("zombieclient", "logo"))));
            name = Component.empty().append(icon).append(" ").append(name);
        }
        if (Module.TAB_PING.enabled)
            name = Component.empty().append(name).append(" " + info.getLatency() + "ms");
        cir.setReturnValue(name);
    }
}
