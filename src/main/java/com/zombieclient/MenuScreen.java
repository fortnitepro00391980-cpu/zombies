package com.zombieclient;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int TEXT = 0xFFE9F7EE, MUTED = 0xFF93AB9B;
    private static final String[] TABS = {"Modules", "Keybinds", "Customize"};
    private static final String[] CATEGORIES = {"Visual", "HUD", "Enhanced", "PvP", "Social", "Performance", "Skin", "Profiles", "Settings"};
    private static final String[][] PROFILES = {
            {"Default", "FPS, coordinates and zoom"},
            {"Full HUD", "Turns on every on-screen item"},
            {"Clean", "Hides all on-screen items"}};

    private String tab = "Modules", category = "Visual", search = "";
    private boolean inUseOnly;
    private Module binding;
    private int left, top, w, h, scroll;

    public MenuScreen() {
        super(Component.literal("Zombie Client"));
    }

    @Override
    protected void init() {
        w = Math.min(440, width - 10);
        h = Math.min(240, height - 10);
        left = (width - w) / 2;
        top = (height - h) / 2;
    }

    private List<Module> visible() {
        List<Module> list = new ArrayList<>();
        for (Module m : Module.values()) {
            if (tab.equals("Customize")) break;
            boolean inPlace = switch (tab) {
                case "Keybinds" -> true;
                default -> !search.isEmpty() || m.category.equals(category);
            };
            if (inPlace && (!inUseOnly || m.enabled)
                    && m.title.toLowerCase().contains(search.toLowerCase())) list.add(m);
        }
        return list;
    }

    private boolean page(String name) {
        return tab.equals("Modules") && search.isEmpty() && category.equals(name);
    }

    private int rows() {
        if (tab.equals("Customize")) return Look.values().length * 28;
        if (page("Skin")) return PlayerModelPart.values().length * 22;
        if (page("Profiles")) return PROFILES.length * 36;
        return (visible().size() + soon().size()) * 36;
    }

    private void apply(int profile) {
        for (Module m : Module.values()) {
            if (!m.category.equals("HUD")) continue;
            m.enabled = profile == 1 || (profile == 0 && (m == Module.FPS || m == Module.COORDS));
        }
        if (profile == 0) Module.ZOOM.enabled = true;
        Config.save();
    }

    // Unbuilt features for the current page or search. They are listed after working modules.
    private List<String> soon() {
        List<String> list = new ArrayList<>();
        if (!tab.equals("Modules") || inUseOnly) return list;
        Planned.ALL.forEach((c, names) -> {
            if (search.isEmpty() && !c.equals(category)) return;
            for (String name : names.split("\\|"))
                if (name.toLowerCase().contains(search.toLowerCase())) list.add(name);
        });
        return list;
    }

    private static boolean inside(double mx, double my, int x, int y, int bw, int bh) {
        return mx >= x && mx < x + bw && my >= y && my < y + bh;
    }

    // Box with clipped corners for a soft, rounded look.
    private static void box(GuiGraphics g, int x, int y, int bw, int bh, int color) {
        g.fill(x + 2, y, x + bw - 2, y + bh, color);
        g.fill(x, y + 2, x + 2, y + bh - 2, color);
        g.fill(x + bw - 2, y + 2, x + bw, y + bh - 2, color);
    }

    // Trims text to a width, measured in the bubble font.
    private String fit(String s, int max) {
        while (!s.isEmpty() && font.width(Bubble.of(s)) > max) s = s.substring(0, s.length() - 1);
        return s;
    }

    private void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font, Bubble.of(s), x, y, color, false);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        // Lighter dimming when see-through is on, so the world shows behind the menu.
        g.fill(0, 0, width, height, Look.OPACITY.index == 0 ? 0x80000000 : 0x30000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        box(g, left, top, w, h, Look.panel());
        box(g, left, top, 110, h, Look.side());
        g.blit(RenderPipelines.GUI_TEXTURED, ZombieClient.LOGO, left + 6, top + 4, 0, 0, 24, 24, 24, 24);
        text(g, "ZOMBIE", left + 34, top + 12, Look.title());

        for (int i = 0; i < TABS.length; i++) {
            int x = left + 120 + i * 62;
            if (tab.equals(TABS[i])) box(g, x, top + 6, 60, 18, Look.selected());
            g.drawCenteredString(font, Bubble.of(TABS[i]), x + 30, top + 11, TEXT);
        }
        text(g, "x", left + w - 14, top + 10, MUTED);

        box(g, left + 6, top + 32, 98, 18, Look.card());
        text(g, search.isEmpty() ? "Search modules" : search + "_", left + 12, top + 37,
                search.isEmpty() ? MUTED : TEXT);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = top + 30 + 24 + i * 18;
            if (tab.equals("Modules") && category.equals(CATEGORIES[i])) box(g, left + 6, y, 98, 17, Look.selected());
            text(g, CATEGORIES[i], left + 14, y + 5, TEXT);
            String c = CATEGORIES[i];
            long count = java.util.Arrays.stream(Module.values()).filter(m -> m.category.equals(c)).count();
            if (count > 0) text(g, String.valueOf(count), left + 88, y + 5, MUTED);
        }

        if (minecraft.player != null)
            PlayerFaceRenderer.draw(g, minecraft.player.getSkin(), left + 8, top + h - 20, 14);
        text(g, fit(minecraft.getUser().getName(), 76), left + 28, top + h - 17, TEXT);

        String heading = tab.equals("Modules") ? category : tab;
        text(g, heading, left + 120, top + 34, TEXT);
        text(g, tab.equals("Customize") || page("Skin") || page("Profiles") ? "Click to change"
                : visible().size() + " modules", left + 120, top + 47, MUTED);
        if (!tab.equals("Customize") && !page("Skin") && !page("Profiles")) {
            box(g, left + w - 90, top + 34, 84, 18, Look.card());
            box(g, left + w - (inUseOnly ? 48 : 90), top + 34, 42, 18, Look.selected());
            g.drawCenteredString(font, Bubble.of("All"), left + w - 69, top + 39, TEXT);
            g.drawCenteredString(font, Bubble.of("In Use"), left + w - 27, top + 39, TEXT);
        }

        g.enableScissor(left + 116, top + 60, left + w - 4, top + h - 6);
        int y = top + 60 - scroll, x = left + 118, cw = w - 124;
        if (tab.equals("Customize")) {
            for (Look l : Look.values()) {
                box(g, x, y, cw, 24, Look.card());
                text(g, l.title, x + 8, y + 8, TEXT);
                String value = "< " + l.value() + " >";
                text(g, value, x + cw - 8 - font.width(Bubble.of(value)), y + 8, Look.accent());
                y += 28;
            }
        }
        if (page("Skin") && minecraft.player != null) {
            box(g, x, top + 62, 90, h - 70, Look.card());
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, x, top + 62, x + 90, top + h - 8,
                    60, 0.0625F, mx, my, minecraft.player);
            for (PlayerModelPart part : PlayerModelPart.values()) {
                boolean on = minecraft.options.isModelPartEnabled(part);
                box(g, x + 96, y, cw - 96, 20, Look.card());
                g.drawString(font, part.getName(), x + 104, y + 6, TEXT, false);
                text(g, on ? "On" : "Off", x + cw - 24, y + 6, on ? Look.accent() : MUTED);
                y += 22;
            }
        }
        if (page("Profiles")) {
            for (String[] profile : PROFILES) {
                box(g, x, y, cw, 32, Look.card());
                text(g, profile[0], x + 8, y + 6, TEXT);
                text(g, profile[1], x + 8, y + 19, MUTED);
                y += 36;
            }
        }
        for (Module m : visible()) {
            box(g, x, y, cw, 32, Look.card());
            text(g, m.title, x + 8, y + 6, TEXT);
            text(g, fit(m.description, cw - 66), x + 8, y + 19, MUTED);
            if (tab.equals("Keybinds")) {
                String name = binding == m ? "Press..." : m.key < 0 ? "None"
                        : InputConstants.Type.KEYSYM.getOrCreate(m.key).getDisplayName().getString();
                text(g, name, x + cw - 8 - font.width(Bubble.of(name)), y + 12, binding == m ? Look.accent() : TEXT);
            } else {
                box(g, x + cw - 36, y + 10, 24, 12, m.enabled ? Look.accent() : Look.selected());
                box(g, x + cw - (m.enabled ? 22 : 34), y + 12, 8, 8, TEXT);
            }
            y += 36;
        }
        for (String name : soon()) {
            box(g, x, y, cw, 32, Look.card());
            text(g, name, x + 8, y + 12, MUTED);
            text(g, "Soon", x + cw - 30, y + 12, MUTED);
            y += 36;
        }
        g.disableScissor();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int button = event.button();
        if (inside(mx, my, left + w - 20, top + 4, 18, 18)) {
            onClose();
            return true;
        }
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, left + 120 + i * 62, top + 6, 60, 18)) {
                tab = TABS[i];
                scroll = 0;
                binding = null;
                return true;
            }
        }
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (inside(mx, my, left + 6, top + 30 + 24 + i * 18, 98, 17)) {
                category = CATEGORIES[i];
                tab = "Modules";
                search = "";
                scroll = 0;
                return true;
            }
        }
        if (tab.equals("Customize")) {
            if (inside(mx, my, left + 118, top + 60, w - 124, h - 66)) {
                int row = (int) (my - top - 60 + scroll) / 28;
                if (row < Look.values().length) {
                    Look l = Look.values()[row];
                    // Left click goes forward, right click goes back.
                    l.index = Math.floorMod(l.index + (button == 1 ? -1 : 1), l.choices.length);
                    Config.save();
                }
            }
            return true;
        }
        if (page("Skin") || page("Profiles")) {
            if (inside(mx, my, left + 118, top + 60, w - 124, h - 66)) {
                int offset = (int) (my - top - 60 + scroll);
                if (page("Profiles")) {
                    if (offset / 36 < PROFILES.length) apply(offset / 36);
                } else if (mx >= left + 214 && offset / 22 < PlayerModelPart.values().length) {
                    PlayerModelPart part = PlayerModelPart.values()[offset / 22];
                    minecraft.options.setModelPart(part, !minecraft.options.isModelPartEnabled(part));
                    minecraft.options.broadcastOptions();
                }
            }
            return true;
        }
        if (inside(mx, my, left + w - 90, top + 34, 84, 18)) {
            inUseOnly = mx >= left + w - 48;
            scroll = 0;
            return true;
        }
        if (inside(mx, my, left + 118, top + 60, w - 124, h - 66)) {
            int index = (int) (my - top - 60 + scroll) / 36;
            List<Module> list = visible();
            if (index < list.size()) {
                Module m = list.get(index);
                if (tab.equals("Keybinds")) binding = m;
                else {
                    m.enabled = !m.enabled;
                    Config.save();
                }
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int max = Math.max(0, rows() - (h - 66));
        scroll = Math.max(0, Math.min(max, scroll - (int) (sy * 18)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (binding != null) {
            // Escape or Delete clears the bind.
            binding.key = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE ? -1 : key;
            binding = null;
            Config.save();
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (binding == null && search.length() < 14) {
            search += event.codepointAsString();
            scroll = 0;
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
