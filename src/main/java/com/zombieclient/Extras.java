package com.zombieclient;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

/** Hit tracking, particle effects, waypoints and other per-tick features. All client side only. */
public final class Extras {
    /** Each entry is "dimension;x;y;z". */
    public static final List<String> WAYPOINTS = new ArrayList<>();
    static double reach;
    static int combo;
    private static LivingEntity target;
    private static long lastHit, age;
    private static boolean wasGround = true, wasClick, borderless;
    private static long frozenTime = -1;
    private static final int[] OLD_WINDOW = new int[4];
    private static final Map<Integer, Vec3> LIT_TNT = new HashMap<>();

    static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (!Module.SHULKER.enabled) return;
            var contents = stack.get(DataComponents.CONTAINER);
            if (contents != null) contents.nonEmptyStream().forEach(item ->
                    lines.add(Component.literal(item.getCount() + "x ").append(item.getHoverName())));
        });
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            if (!Module.CHAT_TIME.enabled || overlay) return message;
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            return Component.literal("[" + time + "] ").append(message);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide() && entity instanceof LivingEntity living) {
                reach = hit == null ? player.distanceTo(entity)
                        : player.getEyePosition().distanceTo(hit.getLocation());
                combo++;
                target = living;
                lastHit = System.currentTimeMillis();
                if (Module.HIT_FX.enabled && world instanceof ClientLevel level)
                    burst(level, ParticleTypes.CRIT, living, 16);
            }
            return InteractionResult.PASS;
        });
    }

    static void saveWaypoint(Minecraft mc, boolean remove) {
        if (remove) {
            if (!WAYPOINTS.isEmpty()) WAYPOINTS.remove(WAYPOINTS.size() - 1);
        } else {
            var p = mc.player.blockPosition();
            WAYPOINTS.add(dimension(mc) + ";" + p.getX() + ";" + p.getY() + ";" + p.getZ());
        }
        Config.save();
    }

    static String dimension(Minecraft mc) {
        return mc.level.dimension().identifier().toString();
    }

    static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        ClientLevel level = mc.level;
        if (level == null) return;
        age++;

        if (p.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000) combo = 0;
        if (Module.TIME_CHANGER.enabled) level.setTimeFromServer(level.getGameTime(), 6000, false);
        if (Module.WEATHER.enabled) {
            level.setRainLevel(0);
            level.setThunderLevel(0);
        }

        boolean click = mc.screen == null
                && (mc.options.keyAttack.isDown() || mc.options.keyUse.isDown());
        if (Module.CLICK_SOUND.enabled && click && !wasClick)
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.6F));
        wasClick = click;

        if (target != null && (target.isDeadOrDying() || target.isRemoved())) {
            if (Module.KILL_FX.enabled && target.isDeadOrDying() && System.currentTimeMillis() - lastHit < 3000)
                burst(level, ParticleTypes.FIREWORK, target, 40);
            target = null;
        }

        if (Module.STATIC_SKY.enabled) {
            if (frozenTime < 0) frozenTime = level.getDayTime();
            level.setTimeFromServer(level.getGameTime(), frozenTime, false);
        } else frozenTime = -1;

        Map<Integer, Vec3> lit = new HashMap<>();
        for (Entity entity : level.entitiesForRendering()) {
            if (Module.DEATH_FX.enabled && entity instanceof LivingEntity dying && dying.deathTime == 1)
                burst(level, ParticleTypes.SOUL, dying, 20);
            if (entity instanceof PrimedTnt tnt) lit.put(tnt.getId(), tnt.position());
        }
        if (Module.BOOM_FX.enabled) {
            LIT_TNT.forEach((id, at) -> {
                if (lit.containsKey(id)) return;
                for (int i = 0; i < 40; i++)
                    level.addParticle(ParticleTypes.FIREWORK, at.x, at.y + 0.5, at.z, random(1.2), random(1.2), random(1.2));
            });
        }
        LIT_TNT.clear();
        LIT_TNT.putAll(lit);

        double x = p.getX(), y = p.getY(), z = p.getZ();
        if (Module.AMBIENT.enabled && age % 3 == 0)
            level.addParticle(ParticleTypes.END_ROD, x + random(8), y + 1 + random(2), z + random(8), 0, 0.01, 0);
        if (Module.AURA.enabled) {
            double a = age * 0.35;
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, x + Math.cos(a) * 0.8, y + 1, z + Math.sin(a) * 0.8, 0, 0, 0);
        }
        if (Module.TRAILS.enabled && p.getDeltaMovement().horizontalDistanceSqr() > 0.005)
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.1, z, 0, 0, 0);
        if (Module.JUMP_FX.enabled && p.onGround() != wasGround) {
            for (int i = 0; i < 10; i++)
                level.addParticle(ParticleTypes.CLOUD, x + random(0.8), y + 0.05, z + random(0.8), 0, 0.01, 0);
        }
        wasGround = p.onGround();
    }

    /** Runs even outside a world, so the window can be changed from the menu. */
    static void window(Minecraft mc) {
        if (Module.BORDERLESS.enabled == borderless || mc.getWindow().isFullscreen()) return;
        long window = mc.getWindow().handle();
        if (Module.BORDERLESS.enabled) {
            int[] x = new int[1], y = new int[1], w = new int[1], h = new int[1];
            GLFW.glfwGetWindowPos(window, x, y);
            GLFW.glfwGetWindowSize(window, w, h);
            OLD_WINDOW[0] = x[0];
            OLD_WINDOW[1] = y[0];
            OLD_WINDOW[2] = w[0];
            OLD_WINDOW[3] = h[0];
            long monitor = GLFW.glfwGetPrimaryMonitor();
            var mode = GLFW.glfwGetVideoMode(monitor);
            if (mode == null) return;
            GLFW.glfwGetMonitorPos(monitor, x, y);
            GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, GLFW.GLFW_FALSE);
            GLFW.glfwSetWindowPos(window, x[0], y[0]);
            // One pixel taller stops Windows treating it as exclusive fullscreen.
            GLFW.glfwSetWindowSize(window, mode.width(), mode.height() + 1);
        } else {
            GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, GLFW.GLFW_TRUE);
            GLFW.glfwSetWindowPos(window, OLD_WINDOW[0], OLD_WINDOW[1]);
            GLFW.glfwSetWindowSize(window, OLD_WINDOW[2], OLD_WINDOW[3]);
        }
        borderless = Module.BORDERLESS.enabled;
    }

    static boolean shiftDown(Minecraft mc) {
        return GLFW.glfwGetKey(mc.getWindow().handle(), GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS;
    }

    private static double random(double size) {
        return (Math.random() - 0.5) * size;
    }

    private static void burst(ClientLevel level, ParticleOptions type, LivingEntity e, int count) {
        for (int i = 0; i < count; i++)
            level.addParticle(type, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(),
                    random(0.6), random(0.6), random(0.6));
    }
}
