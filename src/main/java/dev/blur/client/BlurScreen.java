package dev.blur.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class BlurScreen extends Screen {
    private static final int PURPLE = 0xFFB99AFF;
    private static final int PANEL = 0xF0181720;
    private static final int ROW = 0xFF282432;
    private static final int ACTIVE = 0xFF8E6BC4;
    private int panelX, panelY, panelW = 330, panelH = 300;

    public BlurScreen() { super(Text.literal("Blur Client")); }

    @Override protected void init() {
        clearChildren();
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        int y = panelY + 68;
        for (String name : CombatModules.NAMES) {
            final String module = name;
            addDrawableChild(ButtonWidget.builder(
                Text.literal((CombatModules.enabled(module) ? "ON  " : "OFF  ") + module),
                b -> { CombatModules.toggle(module); b.setMessage(Text.literal((CombatModules.enabled(module) ? "ON  " : "OFF  ") + module)); }
            ).dimensions(panelX + 18, y, panelW - 36, 19).build());
            y += 20;
        }
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 3, PURPLE);
        ctx.drawTextWithShadow(textRenderer, "BLUR CLIENT", panelX + 18, panelY + 14, PURPLE);
        ctx.drawTextWithShadow(textRenderer, "COMBAT", panelX + 18, panelY + 34, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Right Shift  •  Light theme", panelX + 18, panelY + 48, 0xFFB9B4C4);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
