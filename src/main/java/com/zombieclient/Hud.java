package com.zombieclient;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public final class Hud {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean leftWas, rightWas;
    private static int y;

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        trackClicks(mc);
        y = Look.HUD_SIDE.index == 1 && Module.KEYSTROKES.enabled ? 98 : 4;

        if (Module.FPS.enabled || Module.FPS_BOOSTER.enabled) {
            // Display only: the multiplier never touches rendering.
            int shown = mc.getFps() * (Module.FPS_BOOSTER.enabled ? 3 : 1);
            line(g, mc, "FPS " + shown);
        }
        if (Module.CPS.enabled) line(g, mc, "CPS " + LEFT.size() + " | " + RIGHT.size());
        if (Module.COORDS.enabled && !Module.STREAMER.enabled) line(g, mc, String.format("XYZ %d %d %d (%s)", mc.player.getBlockX(),
                mc.player.getBlockY(), mc.player.getBlockZ(), mc.player.getDirection().getName()));
        if (Module.PING.enabled && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) line(g, mc, "Ping " + info.getLatency() + " ms");
        }
        if (Module.CLOCK.enabled) line(g, mc, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        var player = mc.player;
        if (Module.DIRECTION.enabled) line(g, mc, "Facing " + player.getDirection().getName());
        if (Module.MEMORY.enabled) {
            Runtime r = Runtime.getRuntime();
            line(g, mc, "Memory " + (r.totalMemory() - r.freeMemory()) / 1048576 + " MB");
        }
        if (Module.BIOME.enabled) line(g, mc, "Biome " + mc.level.getBiome(player.blockPosition())
                .unwrapKey().map(k -> k.identifier().getPath()).orElse("unknown"));
        if (Module.SPEED.enabled) line(g, mc, String.format("%.1f blocks/s",
                Math.hypot(player.getX() - player.xo, player.getZ() - player.zo) * 20));
        if (Module.WORLD_CLOCK.enabled) {
            long t = (mc.level.getDayTime() + 6000) % 24000;
            line(g, mc, String.format("World %02d:%02d", t / 1000, t % 1000 * 60 / 1000));
        }
        if (Module.SERVER.enabled && !Module.STREAMER.enabled) line(g, mc,
                mc.getCurrentServer() == null ? "Singleplayer" : mc.getCurrentServer().ip);
        if (Module.ITEMS.enabled && !player.getMainHandItem().isEmpty())
            line(g, mc, "Held x" + player.getInventory().countItem(player.getMainHandItem().getItem()));
        if (Module.POTS.enabled) line(g, mc, "Pots " + player.getInventory().getNonEquipmentItems().stream()
                .filter(s -> s.is(Items.POTION) || s.is(Items.SPLASH_POTION)).count());
        if (Module.EFFECTS.enabled) {
            for (var e : player.getActiveEffects()) {
                if (!e.isVisible()) continue;
                line(g, mc, e.getEffect().value().getDisplayName().getString() + " "
                        + (e.isInfiniteDuration() ? "" : e.getDuration() / 20 + "s"));
            }
        }
        extraLines(g, mc);
        if (Module.INVENTORY.enabled) {
            int top = g.guiHeight() - 60;
            g.fill(2, top - 2, 166, top + 54, background());
            for (int i = 0; i < 27; i++) {
                ItemStack stack = player.getInventory().getNonEquipmentItems().get(i + 9);
                int x = 4 + i % 9 * 18, sy = top + i / 9 * 18;
                g.renderItem(stack, x, sy);
                g.renderItemDecorations(mc.font, stack, x, sy);
            }
        }
        if (Module.ARMOR.enabled) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
                item(g, mc, player.getItemBySlot(slot));
            item(g, mc, player.getMainHandItem());
        }
        if (Module.KEYSTROKES.enabled) keystrokes(g, mc);
        overlays(g, mc);
    }

    private static void extraLines(GuiGraphics g, Minecraft mc) {
        var player = mc.player;
        ItemStack held = player.getMainHandItem();
        if (Module.REACH.enabled) line(g, mc, String.format("Reach %.2f", Extras.reach));
        if (Module.COMBO.enabled) line(g, mc, "Combo " + Extras.combo);
        if (Module.LIGHT.enabled)
            line(g, mc, "Light " + mc.level.getBrightness(LightLayer.BLOCK, player.blockPosition()));
        if (Module.COOLDOWNS.enabled) {
            float left = player.getCooldowns().getCooldownPercent(held, 0);
            if (left > 0) line(g, mc, "Cooldown " + Math.round(left * 100) + "%");
        }
        if (Module.FOOD.enabled) {
            var food = held.get(DataComponents.FOOD);
            if (food != null) line(g, mc, "Food +" + food.nutrition());
        }
        if (Module.TARGET.enabled && mc.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity e)
            line(g, mc, e.getName().getString() + " " + (int) Math.ceil(e.getHealth()) + "/" + (int) e.getMaxHealth() + " HP");
        if (Module.TNT.enabled) {
            PrimedTnt nearest = null;
            for (var e : mc.level.entitiesForRendering())
                if (e instanceof PrimedTnt tnt && (nearest == null || tnt.distanceTo(player) < nearest.distanceTo(player)))
                    nearest = tnt;
            if (nearest != null) line(g, mc, String.format("TNT %.1fs", nearest.getFuse() / 20.0));
        }
        if (Module.F3_LITE.enabled && !Module.STREAMER.enabled) {
            var at = player.blockPosition();
            line(g, mc, "Chunk " + (at.getX() >> 4) + " " + (at.getZ() >> 4));
            line(g, mc, String.format("Yaw %.1f Pitch %.1f", Mth.wrapDegrees(player.getYRot()), player.getXRot()));
        }
        if (Module.PACKS.enabled) {
            var packs = new ArrayList<>(mc.getResourcePackRepository().getSelectedIds());
            if (!packs.isEmpty()) line(g, mc, "Pack " + packs.get(packs.size() - 1).replace("file/", ""));
        }
        if (Module.WAYPOINTS.enabled && !Module.STREAMER.enabled) {
            int n = 1;
            for (String point : Extras.WAYPOINTS) {
                String[] p = point.split(";");
                if (p.length == 4 && p[0].equals(Extras.dimension(mc))) {
                    int x = Integer.parseInt(p[1]), py = Integer.parseInt(p[2]), z = Integer.parseInt(p[3]);
                    int far = (int) Math.sqrt(player.distanceToSqr(x, py, z));
                    line(g, mc, "WP" + n + " " + x + " " + py + " " + z + " (" + far + "m)");
                }
                n++;
            }
        }
    }

    private static void overlays(GuiGraphics g, Minecraft mc) {
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        if (Module.CROSSHAIR.enabled && mc.options.getCameraType().isFirstPerson()) {
            int c = Look.accent();
            g.fill(cx - 5, cy, cx - 1, cy + 1, c);
            g.fill(cx + 2, cy, cx + 6, cy + 1, c);
            g.fill(cx, cy - 5, cx + 1, cy - 1, c);
            g.fill(cx, cy + 2, cx + 1, cy + 6, c);
        }
        if (Module.LOW_HEALTH.enabled && mc.player.getHealth() <= 6 && mc.player.getHealth() > 0)
            g.drawCenteredString(mc.font, Bubble.of("LOW HEALTH"), cx, cy + 20, 0xFFFF4444);
        if (Module.PROFILE.enabled) {
            int y0 = g.guiHeight() - 40, x0 = g.guiWidth() - 100;
            g.fill(x0, y0, x0 + 96, y0 + 22, background());
            PlayerFaceRenderer.draw(g, mc.player.getSkin(), x0 + 3, y0 + 3, 16);
            String name = Module.NICK.enabled || Module.STREAMER.enabled ? "Zombie" : mc.player.getName().getString();
            g.drawString(mc.font, Bubble.of(name), x0 + 23, y0 + 7, 0xFFFFFFFF, false);
        }
    }

    private static void line(GuiGraphics g, Minecraft mc, String text) {
        int w = mc.font.width(Bubble.of(text)) + 8;
        int x = Look.HUD_SIDE.index == 0 ? 4 : g.guiWidth() - w - 4;
        if (Look.HUD_BG.index != 2) g.fill(x, y, x + w, y + 13, background());
        g.drawString(mc.font, Bubble.of(text), x + 4, y + 3,
                Look.HUD_TEXT.index == 1 ? Look.accent() : 0xFFFFFFFF, false);
        y += 15;
    }

    private static int background() {
        return Look.hud();
    }

    private static void item(GuiGraphics g, Minecraft mc, ItemStack stack) {
        if (stack.isEmpty()) return;
        int x = Look.HUD_SIDE.index == 0 ? 4 : g.guiWidth() - 20;
        g.renderItem(stack, x, y);
        g.renderItemDecorations(mc.font, stack, x, y);
        y += 18;
    }

    private static void trackClicks(Minecraft mc) {
        long window = mc.getWindow().handle(), now = System.currentTimeMillis();
        boolean l = mc.screen == null && GLFW.glfwGetMouseButton(window, 0) == GLFW.GLFW_PRESS;
        boolean r = mc.screen == null && GLFW.glfwGetMouseButton(window, 1) == GLFW.GLFW_PRESS;
        if (l && !leftWas) LEFT.add(now);
        if (r && !rightWas) RIGHT.add(now);
        leftWas = l;
        rightWas = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
    }

    private static void keystrokes(GuiGraphics g, Minecraft mc) {
        int x = g.guiWidth() - 68, top = 6;
        key(g, mc, mc.options.keyUp, "W", x + 22, top, 20);
        key(g, mc, mc.options.keyLeft, "A", x, top + 22, 20);
        key(g, mc, mc.options.keyDown, "S", x + 22, top + 22, 20);
        key(g, mc, mc.options.keyRight, "D", x + 44, top + 22, 20);
        key(g, mc, mc.options.keyAttack, "LMB", x, top + 44, 31);
        key(g, mc, mc.options.keyUse, "RMB", x + 33, top + 44, 31);
        key(g, mc, mc.options.keyJump, "SPACE", x, top + 66, 64);
    }

    private static void key(GuiGraphics g, Minecraft mc, KeyMapping k, String label, int x, int y, int w) {
        g.fill(x, y, x + w, y + 20, k.isDown() ? Look.accent() : background());
        g.drawCenteredString(mc.font, Bubble.of(label), x + w / 2, y + 6, 0xFFFFFFFF);
    }
}
