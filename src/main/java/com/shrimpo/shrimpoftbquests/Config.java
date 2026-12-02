package com.shrimpo.shrimpoftbquests;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Set;

public class Config {
    private static final Set<String> ALIGNMENT_OPTIONS = Set.of("L", "C", "R");

    public static final ModConfigSpec CLIENT_SPEC;

    public static final ModConfigSpec.ConfigValue<String> ALIGNMENT;

    static {
        ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
        ALIGNMENT = BUILDER
                .comment(
                        "Which alignment should all the text use?",
                        "L - left align, C - center, R - right align",
                        "Default: L"
                )
                .define(
                        "alignment",
                        "L",
                        value -> value != null && ALIGNMENT_OPTIONS.contains(value.toString().trim().toUpperCase())
                );
        CLIENT_SPEC = BUILDER.build();
    }

    public static String getAlignment() {
        String value = ALIGNMENT.get();
        if (value == null) {
            return "L";
        }
        return switch (value.trim().toUpperCase()) {
            case "C", "R" -> value.trim().toUpperCase();
            default -> "L";
        };
    }

    public static void register(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC);
    }
}
