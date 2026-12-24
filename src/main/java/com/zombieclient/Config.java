package com.zombieclient;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zombieclient.json");

    public static void load() {
        try {
            JsonObject root = new Gson().fromJson(Files.readString(FILE), JsonObject.class);
            for (Module m : Module.values()) {
                JsonObject o = root.getAsJsonObject(m.name());
                if (o == null) continue;
                m.enabled = o.get("enabled").getAsBoolean();
                m.key = o.get("key").getAsInt();
            }
            for (Look l : Look.values()) {
                if (root.has("look_" + l.name()))
                    l.index = Math.floorMod(root.get("look_" + l.name()).getAsInt(), l.choices.length);
            }
            if (root.has("waypoints"))
                root.getAsJsonArray("waypoints").forEach(e -> Extras.WAYPOINTS.add(e.getAsString()));
        } catch (Exception ignored) { // first launch or broken file: keep defaults
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : Module.values()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            root.add(m.name(), o);
        }
        for (Look l : Look.values()) root.addProperty("look_" + l.name(), l.index);
        com.google.gson.JsonArray points = new com.google.gson.JsonArray();
        Extras.WAYPOINTS.forEach(points::add);
        root.add("waypoints", points);
        try {
            Files.writeString(FILE, root.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
