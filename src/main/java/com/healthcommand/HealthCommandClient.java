package com.healthcommand;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;

import java.util.Locale;

public class HealthCommandClient implements ClientModInitializer {
    private static boolean wasTriggered = false;
    private static long lastRunMillis = 0L;

    @Override
    public void onInitializeClient() {
        HealthCommandConfig.load();
    }

    /** Called every client tick from the Minecraft mixin. */
    public static void tick(Minecraft mc) {
        if (!HealthCommandConfig.enabled || mc.player == null || mc.level == null
                || mc.getConnection() == null || !mc.player.isAlive()) {
            wasTriggered = false;
            return;
        }

        String raw = HealthCommandConfig.command == null ? "" : HealthCommandConfig.command.trim();
        if (raw.isEmpty()) {
            wasTriggered = false;
            return;
        }

        float health = mc.player.getHealth();
        if (HealthCommandConfig.includeAbsorption) {
            health += mc.player.getAbsorptionAmount();
        }

        boolean hit = HealthCommandConfig.condition.test(health, HealthCommandConfig.threshold);
        if (!hit) {
            wasTriggered = false;
            return;
        }
        if (wasTriggered && !HealthCommandConfig.repeat) return;

        long now = System.currentTimeMillis();
        long cooldownMillis = HealthCommandConfig.cooldownSeconds * 1000L;
        if (now - lastRunMillis < cooldownMillis) return;

        String cmd = raw.startsWith("/") ? raw.substring(1).trim() : raw;
        cmd = cmd.replace("{health}", format(health))
                 .replace("{max_health}", format(mc.player.getMaxHealth()))
                 .replace("{threshold}", format(HealthCommandConfig.threshold));
        if (cmd.isEmpty()) return;

        mc.getConnection().sendCommand(cmd);
        lastRunMillis = now;
        wasTriggered = true;
    }

    private static String format(float value) {
        if (value == Math.floor(value)) return Integer.toString((int) value);
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
