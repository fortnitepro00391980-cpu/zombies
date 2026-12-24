package com.zombieclient.mixin;

import com.zombieclient.Badges;
import com.zombieclient.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerNameMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void zombie$name(CallbackInfoReturnable<Component> cir) {
        Player self = (Player) (Object) this;
        if (!self.level().isClientSide()) return;
        if ((Module.NICK.enabled || Module.STREAMER.enabled) && self == Minecraft.getInstance().player)
            cir.setReturnValue(Component.literal("Zombie"));
        boolean mine = self == Minecraft.getInstance().player && Module.MY_LOGO.enabled;
        boolean other = self != Minecraft.getInstance().player && Module.BADGES.enabled
                && Badges.USERS.contains(self.getUUID());
        if (!mine && !other) return;
        Component icon = Component.literal("\uE000").withStyle(Style.EMPTY.withColor(0xFFFFFF)
                .withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("zombieclient", "logo"))));
        cir.setReturnValue(Component.empty().append(icon).append(" ").append(cir.getReturnValue()));
    }
}
