package com.zombieclient;

import java.util.ArrayList;
import java.util.List;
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
    private static boolean wasGround = true, wasClick;

    static void register() {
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

        double x = p.getX(), y = p.getY(), z = p.getZ();
        if (Module.AMBIENT.enabled && age % 3 == 0)
            level.addParticle(ParticleTypes.END_ROD, x + random(8), y + 1 + random(2), z + random(8), 0, 0.01, 0);
        if (Module.AURA.enabled) {
            double a = age * 0.35;
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, x + Math.cos(a) * 0.8, y + 1, z + Math.sin(a) * 0.8, 0, 0, 0);
        }
        if (Module.HAT.enabled && age % 4 == 0 && !mc.options.getCameraType().isFirstPerson()) {
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6;
                level.addParticle(ParticleTypes.WAX_ON, x + Math.cos(a) * 0.5, y + p.getBbHeight() + 0.15,
                        z + Math.sin(a) * 0.5, 0, 0, 0);
            }
        }
        if (Module.TRAILS.enabled && p.getDeltaMovement().horizontalDistanceSqr() > 0.005)
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.1, z, 0, 0, 0);
        if (Module.JUMP_FX.enabled && p.onGround() != wasGround) {
            for (int i = 0; i < 10; i++)
                level.addParticle(ParticleTypes.CLOUD, x + random(0.8), y + 0.05, z + random(0.8), 0, 0.01, 0);
        }
        wasGround = p.onGround();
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
