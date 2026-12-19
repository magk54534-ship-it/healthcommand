package com.healthcommand;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Component.translatable("healthcommand.config.title"))
                    .setSavingRunnable(HealthCommandConfig::save);
            ConfigEntryBuilder e = builder.entryBuilder();
            ConfigCategory general = builder.getOrCreateCategory(
                    Component.translatable("healthcommand.config.general"));

            general.addEntry(e.startBooleanToggle(
                            Component.translatable("healthcommand.config.enabled"),
                            HealthCommandConfig.enabled)
                    .setDefaultValue(true)
                    .setSaveConsumer(v -> HealthCommandConfig.enabled = v)
                    .build());

            general.addEntry(e.startFloatField(
                            Component.translatable("healthcommand.config.threshold"),
                            HealthCommandConfig.threshold)
                    .setDefaultValue(6.0f)
                    .setMin(0.0f)
                    .setMax(1000.0f)
                    .setTooltip(Component.translatable("healthcommand.config.threshold.tooltip"))
                    .setSaveConsumer(v -> HealthCommandConfig.threshold = v)
                    .build());

            general.addEntry(e.startEnumSelector(
                            Component.translatable("healthcommand.config.condition"),
                            HealthCommandConfig.Condition.class,
                            HealthCommandConfig.condition)
                    .setDefaultValue(HealthCommandConfig.Condition.AT_OR_BELOW)
                    .setEnumNameProvider(v -> Component.translatable(
                            "healthcommand.config.condition." + ((HealthCommandConfig.Condition) v).name().toLowerCase()))
                    .setSaveConsumer(v -> HealthCommandConfig.condition = v)
                    .build());

            general.addEntry(e.startStrField(
                            Component.translatable("healthcommand.config.command"),
                            HealthCommandConfig.command)
                    .setDefaultValue("")
                    .setTooltip(Component.translatable("healthcommand.config.command.tooltip"))
                    .setSaveConsumer(v -> HealthCommandConfig.command = v)
                    .build());

            general.addEntry(e.startIntField(
                            Component.translatable("healthcommand.config.cooldown"),
                            HealthCommandConfig.cooldownSeconds)
                    .setDefaultValue(10)
                    .setMin(0)
                    .setMax(3600)
                    .setSaveConsumer(v -> HealthCommandConfig.cooldownSeconds = v)
                    .build());

            general.addEntry(e.startBooleanToggle(
                            Component.translatable("healthcommand.config.repeat"),
                            HealthCommandConfig.repeat)
                    .setDefaultValue(false)
                    .setTooltip(Component.translatable("healthcommand.config.repeat.tooltip"))
                    .setSaveConsumer(v -> HealthCommandConfig.repeat = v)
                    .build());

            general.addEntry(e.startBooleanToggle(
                            Component.translatable("healthcommand.config.absorption"),
                            HealthCommandConfig.includeAbsorption)
                    .setDefaultValue(false)
                    .setSaveConsumer(v -> HealthCommandConfig.includeAbsorption = v)
                    .build());

            return builder.build();
        };
    }
}
