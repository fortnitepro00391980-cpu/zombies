package com.zombieclient;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.EnumSet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class ZombieClient implements ClientModInitializer {
    public static final Identifier LOGO =
            Identifier.fromNamespaceAndPath("zombieclient", "textures/logo.png");
    private static KeyMapping menuKey, zoomKey, waypointKey, snapKey;
    private final EnumSet<Module> heldKeys = EnumSet.noneOf(Module.class);
    private boolean sprinting, brightening, sneaking;
    private final Toggles toggles = new Toggles();

    public static boolean zooming() {
        return Module.ZOOM.enabled && zoomKey != null && zoomKey.isDown();
    }

    private static KeyMapping bind(String name, int key, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(name, InputConstants.Type.KEYSYM, key, category));
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        Badges.register();
        Extras.register();
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?> avatar) helper.register(new HatLayer(avatar));
        });
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("zombieclient", "main"));
        menuKey = bind("Open Zombie Client", GLFW.GLFW_KEY_Z, category);
        zoomKey = bind("Zoom", GLFW.GLFW_KEY_C, category);
        waypointKey = bind("Save Waypoint", GLFW.GLFW_KEY_B, category);
        snapKey = bind("Snap Look", GLFW.GLFW_KEY_V, category);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ScreenEvents.AFTER_INIT.register((mc, screen, sw, sh) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterRender(screen).register((s, g, mx, my, delta) -> {
                    if (!Module.TITLE.enabled) return;
                    g.blit(RenderPipelines.GUI_TEXTURED, LOGO, 8, 8, 0, 0, 48, 48, 48, 48);
                    g.drawString(Minecraft.getInstance().font, Bubble.of("Zombie Client"), 60, 28, Look.title(), true);
                });
            }
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("zombieclient", "hud"),
                (g, delta) -> Hud.render(g));
    }

    private void tick(Minecraft mc) {
        while (menuKey.consumeClick()) mc.setScreen(new MenuScreen());
        Extras.window(mc);
        if (mc.player == null) return;

        while (waypointKey.consumeClick())
            if (Module.WAYPOINTS.enabled) Extras.saveWaypoint(mc, Extras.shiftDown(mc));
        while (snapKey.consumeClick())
            if (Module.SNAP_LOOK.enabled) mc.player.setYRot(mc.player.getYRot() + 180);

        for (Module m : Module.values()) {
            boolean down = m.key >= 0 && InputConstants.isKeyDown(mc.getWindow(), m.key);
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
        Extras.tick(mc);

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
