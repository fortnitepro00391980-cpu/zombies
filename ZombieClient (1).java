package com.zombieclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;
import java.util.EnumSet;

public class ZombieClient implements ClientModInitializer {
    public static final ResourceLocation LOGO =
            ResourceLocation.fromNamespaceAndPath("zombieclient", "textures/logo.png");
    private static KeyMapping menuKey, zoomKey;
    private final EnumSet<Module> heldKeys = EnumSet.noneOf(Module.class);
    private boolean sprinting, brightening, sneaking;
    private final Toggles toggles = new Toggles();

    public static boolean zooming() {
        return Module.ZOOM.enabled && zoomKey != null && zoomKey.isDown();
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        Badges.register();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("Open Zombie Client",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "Zombie Client"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("Zoom",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "Zombie Client"));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ScreenEvents.AFTER_INIT.register((mc, screen, sw, sh) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterRender(screen).register((s, g, mx, my, delta) -> {
                    if (!Module.TITLE.enabled) return;
                    g.blit(LOGO, 8, 8, 0, 0, 48, 48, 48, 48);
                    g.drawString(Minecraft.getInstance().font, Bubble.of("Zombie Client"), 60, 28, Look.title());
                });
            }
        });
        HudRenderCallback.EVENT.register((g, delta) -> Hud.render(g));
    }

    private void tick(Minecraft mc) {
        while (menuKey.consumeClick()) mc.setScreen(new MenuScreen());
        if (mc.player == null) return;

        for (Module m : Module.values()) {
            boolean down = m.key >= 0 && InputConstants.isKeyDown(mc.getWindow().getWindow(), m.key);
            if (!down) heldKeys.remove(m);
            else if (heldKeys.add(m) && mc.screen == null) {
                m.enabled = !m.enabled;
                Config.save();
            }
        }

        // Skipped if vanilla "Sprint: Toggle" is on, since that already does this.
        if (Module.SPRINT.enabled && !mc.options.toggleSprint().get()) {
            mc.options.keySprint.setDown(true);
            sprinting = true;
        } else if (sprinting) {
            mc.options.keySprint.setDown(false);
            sprinting = false;
        }

        if (Module.SNEAK.enabled && !mc.options.toggleCrouch().get()) {
            mc.options.keyShift.setDown(true);
            sneaking = true;
        } else if (sneaking) {
            mc.options.keyShift.setDown(false);
            sneaking = false;
        }
        toggles.tick(mc);

        if (Module.FULLBRIGHT.enabled) {
            if (brightening || !mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
                brightening = true;
            }
        } else if (brightening) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            brightening = false;
        }
    }
}
