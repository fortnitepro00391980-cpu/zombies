package com.zombieclient;

public enum Module {
    FPS("FPS Counter", "Shows your frames per second", "HUD", true),
    CPS("CPS Counter", "Shows left and right clicks per second", "HUD", false),
    KEYSTROKES("Keystrokes", "Shows WASD, space and mouse buttons", "HUD", false),
    COORDS("Coordinates", "Shows your position and facing direction", "HUD", true),
    PING("Ping", "Shows your server latency", "HUD", false),
    CLOCK("Clock", "Shows your real-world time", "HUD", false),
    ARMOR("Armor Status", "Shows armor and held item durability", "HUD", false),
    SPRINT("Toggle Sprint", "Keeps sprint held for you", "PvP", false),
    ZOOM("Zoom", "Hold C to zoom in", "Visual", true),
    FULLBRIGHT("Fullbright", "Night vision on your screen (check server rules)", "Visual", false),
    DIRECTION("Direction", "Shows which way you face", "HUD", false),
    MEMORY("Memory", "Shows memory in use", "HUD", false),
    BIOME("Biome", "Shows your current biome", "HUD", false),
    SPEED("Speed", "Shows blocks per second", "HUD", false),
    WORLD_CLOCK("World Clock", "Shows in-game time", "HUD", false),
    SERVER("Server Info", "Shows the server address", "HUD", false),
    ITEMS("Item Counter", "Counts your held item", "HUD", false),
    POTS("Pot Counter", "Counts potions in your inventory", "HUD", false),
    EFFECTS("Potion Status", "Lists effects and time left", "HUD", false),
    INVENTORY("Inventory", "Shows your inventory on screen", "HUD", false),
    SNEAK("Toggle Sneak", "Keeps sneak held for you", "PvP", false),
    HITBOXES("Hitboxes", "Draws entity hitboxes (check server rules)", "PvP", false),
    STATIC_FOV("Static FOV", "Stops FOV changing with speed", "Visual", false),
    STEADY("Steady Camera", "Turns off view bobbing", "Visual", false),
    CHUNKS("Chunk Borders", "Shows chunk edges", "Visual", false),
    CLOUDS("Hide Clouds", "Turns clouds off", "Visual", false),
    PARTICLES("Particle Limiter", "Minimal particles", "Performance", false),
    TITLE("Zombie Title Screen", "Logo on the main menu", "Social", true),
    BADGES("Zombie Badges", "Logo by names of other users", "Social", true),
    FPS_BOOSTER("FPS Booster (display only)", "Shows 3x your FPS. Does NOT change performance", "Settings", false),

    // Visual
    CROSSHAIR("Crosshair", "Custom crosshair in your accent color", "Visual", false),
    TIME_CHANGER("Time Changer", "Always looks like noon (your screen only)", "Visual", false),
    NO_HURT_CAM("No Hurt Shake", "Stops the camera tilting when hit", "Visual", false),
    NO_TOTEM("No Totem Popup", "Hides the totem animation", "Visual", false),
    NO_WATER("No Water Effects", "Hides the underwater overlay", "Visual", false),
    NO_BLUR("No Menu Blur", "Turns off blur behind menus", "Visual", false),
    NICK("Your Name", "Shows 'Zombie' as your name (your screen only)", "Visual", false),
    LIGHT("Light Levels", "Block light where you stand", "Visual", false),
    // HUD
    REACH("Reach Display", "Distance of your last hit", "HUD", false),
    COMBO("Combo Counter", "Hits in a row without being hit", "HUD", false),
    COOLDOWNS("Cooldowns", "Cooldown left on your held item", "HUD", false),
    TARGET("Target Info", "Name and health of what you look at", "HUD", false),
    TNT("TNT Countdown", "Time left on the nearest lit TNT", "HUD", false),
    WAYPOINTS("Waypoints", "Press B to save a spot, Shift+B removes last", "HUD", false),
    FOOD("Food Preview", "Hunger restored by held food", "HUD", false),
    PACKS("Pack Display", "Shows your top resource pack", "HUD", false),
    PROFILE("Player Profile", "Your face and name on screen", "HUD", false),
    CLICK_SOUND("Click Sounds", "Plays a click when you click", "HUD", false),
    STREAMER("Streamer Mode", "Hides coordinates, server and waypoints", "HUD", false),
    NO_BOSSBAR("Hide Boss Bars", "Removes boss bars", "HUD", false),
    NO_SCOREBOARD("Hide Scoreboard", "Removes the sidebar", "HUD", false),
    NO_TITLES("Hide Titles", "Removes big on-screen titles", "HUD", false),
    // PvP
    WEATHER("Change Weather", "Clear skies on your screen", "PvP", false),
    LOW_FIRE("No Fire Overlay", "Hides fire on your screen", "PvP", false),
    LOW_HEALTH("Low Health Warning", "Warns at 3 hearts or less", "PvP", false),
    NO_VIGNETTE("No Vignette", "Removes dark screen edges", "PvP", false),
    SNAP_LOOK("Snap Look", "Press V to turn around", "PvP", false),
    // Enhanced
    AMBIENT("Ambient Particles", "Floating sparks around you", "Enhanced", false),
    AURA("Aura", "Ring of particles around you", "Enhanced", false),
    HAT("China Hat", "Straw hat on your head (see it with F5)", "Enhanced", false),
    TRAILS("Trails", "Particles behind you as you move", "Enhanced", false),
    HIT_FX("Hit Effects", "Sparks when you hit something", "Enhanced", false),
    KILL_FX("Kill Effects", "Burst when your target dies", "Enhanced", false),
    JUMP_FX("Jump and Land", "Dust puffs when you jump or land", "Enhanced", false),

    INVIS_ARMOR("Invisible Armor", "Hides worn armor (your screen only)", "Visual", false),
    MY_LOGO("Logo On My Name", "Zombie logo next to your name", "Social", true),
    NAMETAG("Nametags", "See your own name tag (F5)", "Social", true),
    TAB_PING("Tab List Ping", "Shows ping numbers in the tab list", "HUD", false),
    F3_LITE("Better F3", "Small panel with chunk and angles", "HUD", false),
    SHULKER("Shulker Preview", "Lists everything inside a shulker", "HUD", false),
    CHAT_TIME("Better Chat", "Times on server messages", "Social", false),
    BORDERLESS("Borderless Fullscreen", "Fills the screen without a border", "Visual", false),
    LOW_DETAIL("Lower Detail", "No shadows, blend or smooth lighting", "Performance", false),
    SLOW_SWING("Swing Speed", "Slower arm swing (looks only)", "Visual", false),
    STATIC_SKY("Static Sky", "Freezes the time of day you see", "PvP", false),
    DEATH_FX("Death Animations", "Soul puffs when mobs die", "Enhanced", false),
    BOOM_FX("Explosions", "Extra sparks when TNT blows up", "Enhanced", false);

    public final String title, description, category;
    public boolean enabled;
    public int key = -1;

    Module(String title, String description, String category, boolean enabled) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.enabled = enabled;
    }
}
