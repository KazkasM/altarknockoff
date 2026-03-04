package tsg.shadowblade;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Simple JSON-based config to replace Bukkit's config.yml.
 * Stored at config/shadowblade.json on the server.
 */
public class ShadowBladeConfig {

    private final Path configPath;
    private JsonObject root;

    public ShadowBladeConfig() {
        configPath = FabricLoader.getInstance().getConfigDir().resolve("shadowblade.json");
        load();
    }

    private void load() {
        if (Files.exists(configPath)) {
            try (Reader reader = Files.newBufferedReader(configPath)) {
                root = JsonParser.parseReader(reader).getAsJsonObject();
            } catch (Exception e) {
                ShadowBladeMod.LOGGER.warn("Failed to load config, using defaults: " + e.getMessage());
                root = createDefaults();
            }
        } else {
            root = createDefaults();
            save();
        }
    }

    public void save() {
        try {
            Files.createDirectories(configPath.getParent());
            try (Writer writer = Files.newBufferedWriter(configPath)) {
                new GsonBuilder().setPrettyPrinting().create().toJson(root, writer);
            }
        } catch (Exception e) {
            ShadowBladeMod.LOGGER.error("Failed to save config: " + e.getMessage());
        }
    }

    private JsonObject createDefaults() {
        JsonObject obj = new JsonObject();

        // Weapon crafted flags and cooldowns
        String[] weapons = {"shadow_blade","wind_mace","gambit","zephyr","firebrand",
                "inferna","riptide","monsoon","lament","life"};
        for (String w : weapons) {
            JsonObject weapon = new JsonObject();
            weapon.addProperty("crafted", false);
            weapon.addProperty("cooldown", 30);
            obj.add(w, weapon);
        }

        // Shadow blade specific
        obj.getAsJsonObject("shadow_blade").addProperty("dash_blocks", 30.0);
        obj.getAsJsonObject("shadow_blade").addProperty("cooldown", 30);
        obj.getAsJsonObject("lament").addProperty("cooldown", 45);
        obj.getAsJsonObject("life").addProperty("cooldown", 240);

        // Void ascension
        JsonObject voidAsc = new JsonObject();
        voidAsc.addProperty("unlocked", false);
        voidAsc.addProperty("active", false);
        voidAsc.addProperty("stage", 0);
        voidAsc.addProperty("endermen_killed", 0);
        voidAsc.addProperty("withers_killed", 0);
        voidAsc.addProperty("travel_distance", 0.0);
        voidAsc.addProperty("shulkers_killed", 0);
        voidAsc.addProperty("total_hostile_kills", 0);
        voidAsc.addProperty("crystals_placed", 0);
        obj.add("void_ascension", voidAsc);

        return obj;
    }

    // ---- Generic getters ----

    public boolean getBoolean(String path, boolean def) {
        return getNestedElement(path)
                .map(e -> e.getAsBoolean())
                .orElse(def);
    }

    public int getInt(String path, int def) {
        return getNestedElement(path)
                .map(e -> e.getAsInt())
                .orElse(def);
    }

    public double getDouble(String path, double def) {
        return getNestedElement(path)
                .map(e -> e.getAsDouble())
                .orElse(def);
    }

    public void set(String path, Object value) {
        String[] parts = path.split("\\.");
        JsonObject current = root;
        for (int i = 0; i < parts.length - 1; i++) {
            if (!current.has(parts[i]) || !current.get(parts[i]).isJsonObject()) {
                current.add(parts[i], new JsonObject());
            }
            current = current.getAsJsonObject(parts[i]);
        }
        String key = parts[parts.length - 1];
        if (value instanceof Boolean b) current.addProperty(key, b);
        else if (value instanceof Integer i) current.addProperty(key, i);
        else if (value instanceof Double d) current.addProperty(key, d);
        else if (value instanceof Long l) current.addProperty(key, l);
        else if (value instanceof String s) current.addProperty(key, s);
    }

    private Optional<JsonElement> getNestedElement(String path) {
        String[] parts = path.split("\\.");
        JsonObject current = root;
        for (int i = 0; i < parts.length - 1; i++) {
            if (!current.has(parts[i])) return Optional.empty();
            JsonElement el = current.get(parts[i]);
            if (!el.isJsonObject()) return Optional.empty();
            current = el.getAsJsonObject();
        }
        String key = parts[parts.length - 1];
        return current.has(key) ? Optional.of(current.get(key)) : Optional.empty();
    }
}
