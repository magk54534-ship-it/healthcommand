package com.healthcommand;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class HealthCommandConfig {
    public enum Condition {
        AT_OR_BELOW,
        BELOW,
        AT_OR_ABOVE,
        ABOVE;

        public boolean test(float health, float threshold) {
            return switch (this) {
                case AT_OR_BELOW -> health <= threshold;
                case BELOW -> health < threshold;
                case AT_OR_ABOVE -> health >= threshold;
                case ABOVE -> health > threshold;
            };
        }

        public static Condition fromName(String name) {
            if (name != null) {
                for (Condition c : values()) {
                    if (c.name().equalsIgnoreCase(name)) return c;
                }
            }
            return AT_OR_BELOW;
        }
    }

    public static boolean enabled = true;
    /** Health points, not hearts. 20 = full vanilla health, 6 = 3 hearts. */
    public static float threshold = 6.0f;
    public static Condition condition = Condition.AT_OR_BELOW;
    /** Command without the leading slash, e.g. "spawn" or "home". */
    public static String command = "";
    public static int cooldownSeconds = 10;
    /** false: fire once, then wait until the condition stops being true. */
    public static boolean repeat = false;
    public static boolean includeAbsorption = false;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("healthcommand.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            JsonObject o = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            if (o.has("enabled")) enabled = o.get("enabled").getAsBoolean();
            if (o.has("threshold")) threshold = o.get("threshold").getAsFloat();
            if (o.has("condition")) condition = Condition.fromName(o.get("condition").getAsString());
            if (o.has("command")) command = o.get("command").getAsString();
            if (o.has("cooldownSeconds")) cooldownSeconds = o.get("cooldownSeconds").getAsInt();
            if (o.has("repeat")) repeat = o.get("repeat").getAsBoolean();
            if (o.has("includeAbsorption")) includeAbsorption = o.get("includeAbsorption").getAsBoolean();
            clamp();
        } catch (Exception ignored) {
            // Broken config: keep defaults instead of crashing the game.
        }
    }

    public static void save() {
        clamp();
        try {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", enabled);
            o.addProperty("threshold", threshold);
            o.addProperty("condition", condition.name());
            o.addProperty("command", command == null ? "" : command);
            o.addProperty("cooldownSeconds", cooldownSeconds);
            o.addProperty("repeat", repeat);
            o.addProperty("includeAbsorption", includeAbsorption);
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            Files.createDirectories(file().getParent());
            Files.writeString(file(), gson.toJson(o));
        } catch (Exception ignored) {
        }
    }

    private static void clamp() {
        if (Float.isNaN(threshold) || Float.isInfinite(threshold)) threshold = 6.0f;
        threshold = Math.max(0.0f, Math.min(1000.0f, threshold));
        cooldownSeconds = Math.max(0, Math.min(3600, cooldownSeconds));
        if (command == null) command = "";
        if (condition == null) condition = Condition.AT_OR_BELOW;
    }
}
