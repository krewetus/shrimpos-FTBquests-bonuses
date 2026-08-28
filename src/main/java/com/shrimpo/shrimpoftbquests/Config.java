package com.shrimpo.shrimpoftbquests;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class Config {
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
                .defineInList("alignment", "L", List.of("L", "C", "R"));
        CLIENT_SPEC = BUILDER.build();
    }

    public static String getAlignment() {
        String value = ALIGNMENT.get();
        if (value == null) {
            return "L";
        }
        return switch (value.toUpperCase()) {
            case "C", "R" -> value.toUpperCase();
            default -> "L";
        };
    }

    public static void register(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC);
    }
}
