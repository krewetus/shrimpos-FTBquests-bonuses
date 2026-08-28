package com.shrimpo.shrimpoftbquests;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    public static final ModConfigSpec CLIENT_SPEC;

    public static final ModConfigSpec.ConfigValue ALIGNMENT;

    static {
        ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
        ALIGNMENT = BUILDER.comment(new String[] { "Which alignment should all the text use?", "L - left align, C - center, R - right align", "Default: L"}).define("alignment", "L");
        CLIENT_SPEC = BUILDER.build();
    }

    public static void register(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC);
    }
}
