package com.shrimpo.shrimpoftbquests.mixin;

import com.mojang.datafixers.util.Pair;
import com.shrimpo.shrimpoftbquests.Config;
import com.shrimpo.shrimpoftbquests.client.ADTMHelper;
import com.shrimpo.shrimpoftbquests.client.CustomTextField;
import com.shrimpo.shrimpoftbquests.client.HRuleWidget;
import dev.ftb.mods.ftblibrary.client.gui.widget.*;
import dev.ftb.mods.ftblibrary.client.util.ImageComponent;
import dev.ftb.mods.ftbquests.client.gui.ImageComponentWidget;
import dev.ftb.mods.ftbquests.client.gui.quests.ViewQuestPanel;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.util.TextUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Objects;

import static com.shrimpo.shrimpoftbquests.client.ADTMHelper.stripPrefix;

@Mixin(value = ViewQuestPanel.class, remap = false)
public abstract class AddDescriptionTextMixin {

    @Shadow @Final private List<Pair<Integer, Integer>> pageIndices;
    @Shadow private BlankPanel panelText;
    @Shadow private Quest quest;
    @Shadow private int getCurrentPage() { return 0; }


    @Inject(method = "addDescriptionText", at = @At("HEAD"), cancellable = true)
    private void addDescriptionText(boolean canEdit, Component subtitle, CallbackInfo callinfo) {
        callinfo.cancel();

        Pair<Integer, Integer> pageSpan = pageIndices.get(getCurrentPage());
        if (!TextUtils.isComponentEmpty(subtitle)) {
            panelText.add(new VerticalSpaceWidget(panelText, 7));
        }

        Font font = Minecraft.getInstance().font;
        ViewQuestPanelInvoker self = (ViewQuestPanelInvoker) this; // invoke the images back (they didnt work previously, oopsies)

        for (int i = pageSpan.getFirst(); i <= pageSpan.getSecond() && i < quest.getDescription().size(); i++) {
            Component component = quest.getDescription().get(i);

            ImageComponent img = self.invokeFindImageComponent(component);
            if (img != null) {
                ImageComponentWidget widget = new ImageComponentWidget((ViewQuestPanel) (Object) this, panelText, img, i);
                int x = switch (img.getAlign()) {
                    case CENTER -> (panelText.width - widget.width) / 2;
                    case RIGHT  -> panelText.width - widget.width;
                    default     -> 0;
                };
                widget.setX(x);
                panelText.add(widget);
                continue;
            }

            String plain = component.getString();

            if (plain.isBlank()) {
                panelText.add(new VerticalSpaceWidget(panelText, font.lineHeight));
                continue;
            }

            String align = Config.getAlignment();
            int headerLevel = 0;

            if (ADTMHelper.isHorizontalRule(component)) {
                panelText.add(new HRuleWidget(panelText, ADTMHelper.extractHRuleColor(component)));
                continue;
            }

            if (plain.startsWith("= ")) {
                align = "L";
                component = stripPrefix(component, "= ");
                plain = component.getString();
            } else if (plain.startsWith("-= ")) {
                align = "C";
                component = stripPrefix(component, "-= ");
                plain = component.getString();
            } else if (plain.startsWith("== ")) {
                align = "R";
                component = stripPrefix(component, "== ");
                plain = component.getString();
            }

            if (plain.startsWith("### ")) {
                headerLevel = 3;
                component = stripPrefix(component, "### ");
            } else if (plain.startsWith("## ")) {
                headerLevel = 2;
                component = stripPrefix(component, "## ");
            } else if (plain.startsWith("# ")) {
                headerLevel = 1;
                component = stripPrefix(component, "# ");
            }

            component = ADTMHelper.processInlineCode(component);

            if (headerLevel > 0) {
                addHeader(canEdit, i, component, align, font, headerLevel);
                continue;
            }

            addNormal(component, align, font);
        }
    }

    @Unique
    private void addNormal(Component text, String align, Font font) {
        int usableWidth = this.panelText.width - 6;

        Pair<Component, List<ADTMHelper.ItemIconBox>> iconPair = ADTMHelper.processItemIcons(text);
        Component processedText = iconPair.getFirst();
        List<ADTMHelper.ItemIconBox> candidateIcons = iconPair.getSecond();

        for (FormattedText fl : font.getSplitter().splitLines(processedText, usableWidth, Style.EMPTY)) {
            Component lc = ADTMHelper.formattedTextToComponent(fl);
            List<ADTMHelper.CodeBox> boxes = ADTMHelper.precomputeCodeBoxes(font, lc);

            List<ADTMHelper.ItemIconBox> lineIcons = ADTMHelper.precomputeItemIcons(font, lc, candidateIcons);

            int centeringWidth = ADTMHelper.getCenteringWidth(font, lc);

            this.panelText.add(new CustomTextField(
                    this.panelText,
                    lc,
                    align,
                    centeringWidth,
                    boxes,
                    lineIcons, // new icons
                    font,
                    usableWidth,
                    3,
                    0
            ));
        }
    }

    @Unique
    public void addHeader(boolean canEdit, int line, Component text, String align, Font font, int level) {
        Pair<Component, List<ADTMHelper.ItemIconBox>> iconPair = ADTMHelper.processItemIcons(text);
        Component processedText = iconPair.getFirst();
        List<ADTMHelper.ItemIconBox> candidateIcons = iconPair.getSecond();

        List<ADTMHelper.CodeBox> boxes = ADTMHelper.precomputeCodeBoxes(font, processedText);
        List<ADTMHelper.ItemIconBox> itemIcons = ADTMHelper.precomputeItemIcons(font, processedText, candidateIcons);
        int centeringWidth = ADTMHelper.getCenteringWidth(font, processedText);

        float scale = (level == 1) ? 1.5F : ((level == 2) ? 1.25F : 1.1F);
        int textColor = -1;
        int innerW = this.panelText.width - 6;
        int widgetH = (int)(9.0F * scale) + ((level == 1) ? 6 : 3);
        int panelW = this.panelText.width;
        Objects.requireNonNull(font);

        this.panelText.add(new ADTMHelper.HeaderPanel(
                this.panelText,
                line,
                level,
                scale,
                textColor,
                innerW,
                align,
                centeringWidth,
                boxes,
                widgetH,
                panelW,
                processedText,
                itemIcons
        ));
    }
}
