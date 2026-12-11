package com.shrimpo.shrimpoftbquests.mixin;

import dev.ftb.mods.ftblibrary.client.util.ImageComponent;
import dev.ftb.mods.ftbquests.client.gui.quests.ViewQuestPanel;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = ViewQuestPanel.class, remap = false)
public interface ViewQuestPanelInvoker {
    @Invoker("findImageComponent")
    ImageComponent invokeFindImageComponent(Component component);
}