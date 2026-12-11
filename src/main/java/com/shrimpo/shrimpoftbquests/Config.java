package com.shrimpo.shrimpoftbquests;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    public enum Alignment { L, C, R }
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec.EnumValue<Alignment> ALIGNMENT;

    static {
        ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
        ALIGNMENT = BUILDER
                .comment("Choose the text alignment", "L - left, C - center, R - right")
                .defineEnum("alignment", Alignment.L);
        CLIENT_SPEC = BUILDER.build();
    }

    public static String getAlignment() {
        return ALIGNMENT.get().name();
    }

    public static void register(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC);
    }
}
