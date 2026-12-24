package com.zombieclient;

/** Customization options. Left click a row for the next choice, right click to go back. */
public enum Look {
    ACCENT("UI color", "Green", "Lime", "Mint", "Emerald", "Cyan", "Blue", "Purple", "Pink", "Red", "Orange", "Yellow", "White"),
    PANEL("Menu background", "Dark green", "Black", "Gray", "Navy", "Dark purple", "Dark red"),
    OPACITY("See-through", "Off", "A little", "Medium", "A lot"),
    HUD_BG("HUD background", "On", "Faint", "Off"),
    HUD_TEXT("HUD text color", "White", "Accent"),
    HUD_SIDE("HUD info side", "Left", "Right"),
    FONT("Font", "Bubble", "Minecraft");

    private static final int[] ACCENTS = {0xFF4ADE80, 0xFFA3E635, 0xFF6EE7B7, 0xFF10B981,
            0xFF22D3EE, 0xFF60A5FA, 0xFFC084FC, 0xFFF472B6, 0xFFF87171, 0xFFFB923C, 0xFFFACC15, 0xFFE5E7EB};
    private static final int[] PANELS = {0x0E1A13, 0x090B0A, 0x1C1F22, 0x0D1424, 0x170E24, 0x240E10};
    private static final int[] ALPHAS = {255, 205, 150, 95};

    public final String title;
    public final String[] choices;
    public int index;

    Look(String title, String... choices) {
        this.title = title;
        this.choices = choices;
    }

    public String value() {
        return choices[index];
    }

    public static int accent() {
        return ACCENTS[ACCENT.index];
    }

    // A darker version of the accent, used for the client name and highlights.
    public static int title() {
        return shade(accent(), 0.7F) | 0xFF000000;
    }

    private static int shade(int c, float f) {
        int r = Math.min(255, (int) ((c >> 16 & 255) * f));
        int g = Math.min(255, (int) ((c >> 8 & 255) * f));
        int b = Math.min(255, (int) ((c & 255) * f));
        return r << 16 | g << 8 | b;
    }

    private static int see(int rgb) {
        return ALPHAS[OPACITY.index] << 24 | rgb;
    }

    public static int panel() {
        return see(PANELS[PANEL.index]);
    }

    public static int side() {
        return see(shade(PANELS[PANEL.index], 0.7F));
    }

    public static int card() {
        return see(shade(PANELS[PANEL.index], 1.45F));
    }

    public static int selected() {
        return see(shade(accent(), 0.3F));
    }

    public static int hud() {
        if (HUD_BG.index == 2) return 0;
        return (HUD_BG.index == 1 ? 0x50 : 0xB0) << 24 | PANELS[PANEL.index];
    }
}
