package com.shrimpo.shrimpoftbquests.client;

import com.mojang.datafixers.util.Pair;
import dev.ftb.mods.ftblibrary.client.gui.widget.BlankPanel;
import dev.ftb.mods.ftblibrary.client.gui.widget.Panel;
import dev.ftb.mods.ftblibrary.client.gui.theme.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ADTMHelper {
    public static final int DEFAULT_HRULE_COLOR = 0xFF6A6A98;
    public static final int COL_CODE_BG = 0xFF2B2D31;
    public static final int COL_CODE_BORDER = 0xFF3A3D41;
    public static final int COL_CODE_TEXT = 0xFFE3E5E8;
    public static final String CODE_INSERTION = "shrimpo_code";

    public record CodeBox(int relativeX, int width) {}

    public static class HeaderPanel extends BlankPanel {

        private final float scale;
        private final int textColor;
        private final int innerW;
        private final String align;
        private final int centeringWidth;
        private final List<CodeBox> boxes;
        private final Component text;
        private final List<ItemIconBox> itemIcons;

        public HeaderPanel(Panel parent, int line, int level, float scale, int textColor, int innerW, String align, int centeringWidth, List<CodeBox> boxes, int widgetH, int panelW, Component text, List<ItemIconBox> itemIcons) {
            super(parent, "H" + level);
            this.scale = scale;
            this.textColor = textColor;
            this.innerW = innerW;
            this.align = align;
            this.centeringWidth = centeringWidth;
            this.boxes = boxes;
            this.text = text;
            this.itemIcons = itemIcons;
            setSize(panelW, widgetH);
        }

        @Override
        public void drawBackground(GuiGraphics g, Theme t, int x, int y, int w, int h) {
            g.pose().pushMatrix();
            g.pose().translate(x + 3, y + 1);
            g.pose().scale(scale, scale);
            Font font = Minecraft.getInstance().font;
            int sw = (int)(innerW / scale);
            int textWidth = font.width(text);
            int textX = switch (align) {
                case "C" -> Math.max(0, (sw - centeringWidth) / 2);
                case "R" -> Math.max(0, sw - textWidth);
                default  -> 0;
            };

            for (CodeBox box : boxes) {
                int x0 = textX + box.relativeX() - 2;
                int x1 = textX + box.relativeX() + box.width() + 2;
                int y0 = -1;
                int y1 = 9 + 1;
                g.fill(x0, y0, x1, y1, COL_CODE_BG);
                g.fill(x0, y0, x1, y0 + 1, COL_CODE_BORDER);
                g.fill(x0, y1 - 1, x1, y1, COL_CODE_BORDER);
                g.fill(x0, y0, x0 + 1, y1, COL_CODE_BORDER);
                g.fill(x1 - 1, y0, x1, y1, COL_CODE_BORDER);
            }

            g.drawString(font, text, textX, 0, textColor, false);

            for (ItemIconBox icon : itemIcons) {
                float itemScale = icon.flat() ? 0.65F : 0.55F;
                int renderedSize = Math.round(16 * itemScale);

                float iconX = textX + icon.relativeX() + (float) (icon.width() - renderedSize) / 2;
                float iconY = (float) 9/2 - (float) renderedSize / 2;

                iconY += icon.flat() ? -1 : 0;
                iconX += icon.flat() ? 0 : 1;

                g.pose().pushMatrix();
                g.pose().translate(iconX, iconY);
                g.pose().scale(itemScale, itemScale);
                g.renderItem(icon.stack(), 0, 0);
                g.pose().popMatrix();
            }

            g.pose().popMatrix();
        }
    }


    public static boolean isHorizontalRule(Component component) {
        String plain = component.getString().trim();
        return plain.length() >= 3 && plain.chars().allMatch(ch -> ch == '-');
    }

    public static int extractHRuleColor(Component component) {
        AtomicInteger color = new AtomicInteger(DEFAULT_HRULE_COLOR);

        component.visit((style, text) -> {
            if (!text.isEmpty() && text.chars().allMatch(ch -> ch == '-')) {
                TextColor textColor = style.getColor();
                if (textColor != null) {
                    color.set(0xFF000000 | textColor.getValue());
                }
            }
            return Optional.empty();
        }, Style.EMPTY);

        return color.get();
    }

    @Unique
    public static Component stripPrefix(Component component, String prefix) {
        MutableComponent result = Component.empty();
        boolean[] done = {false};

        component.visit((style, s) -> {
            String out = s;
            if (!done[0] && out.startsWith(prefix)) {
                out = out.substring(prefix.length());
                done[0] = true;
            }
            if (!out.isEmpty()) {
                result.append(Component.literal(out).setStyle(style));
            }
            return Optional.<Void>empty();
        }, Style.EMPTY);

        return result;
    }

    public static int getCenteringWidth(Font font, Component component) {
        return font.width(component);
    }

    public static boolean hasInlineCode(Component component) {
        return component.visit((style, s) ->
                s.contains("`") ? Optional.of(Boolean.TRUE) : Optional.empty(),
                Style.EMPTY).isPresent();
    }

    public static Style codeStyle(Style base, boolean isCode) {
        if (!isCode) {
            return base;
        }
        Style styled = base.withInsertion(CODE_INSERTION);
        return styled.getColor() == null
                ? styled.withColor(TextColor.fromRgb(COL_CODE_TEXT & 0xFFFFFF))
                : styled;
    }

    public static Component processInlineCode(Component component) {
        if (!hasInlineCode(component)) {
            return component;
        }

        MutableComponent result = Component.empty();
        boolean[] inCode = { false };

        component.visit((style, s) -> {
            StringBuilder seg = new StringBuilder();
            int len = s.length();
            for (int ci = 0; ci < len; ci++) {
                char c = s.charAt(ci);

                if (c == '\\' && ci + 1 < len && s.charAt(ci + 1) == '`') {
                    seg.append('`');
                    ci++; // do not toggle ts please
                    continue;
                }

                if (c == '`') {
                    if (!seg.isEmpty()) {
                        result.append(Component.literal(seg.toString()).setStyle(codeStyle(style, inCode[0])));
                        seg.setLength(0);
                    }
                    inCode[0] = !inCode[0];
                } else {
                    seg.append(c);
                }
            }
            if (!seg.isEmpty()) {
                result.append(Component.literal(seg.toString()).setStyle(codeStyle(style, inCode[0])));
            }
            return Optional.empty();
        }, Style.EMPTY);

        return result;
    }

    public static List<CodeBox> precomputeCodeBoxes(Font font, Component text) {
        List<CodeBox> list = new ArrayList<>();
        int[] curX = { 0 };

        text.visit((style, s) -> {
            if (s.isEmpty()) {
                return Optional.empty();
            }
            int pw = font.width(Component.literal(s).setStyle(style));
            if (CODE_INSERTION.equals(style.getInsertion())) {
                list.add(new CodeBox(curX[0], pw));
            }
            curX[0] += pw;
            return Optional.empty();
        }, Style.EMPTY);

        return list;
    }

    public static Component formattedTextToComponent(FormattedText formattedText) {
        if (formattedText instanceof Component component) {
            return component;
        }

        MutableComponent result = Component.empty();
        formattedText.visit((style, string) -> {
            result.append(Component.literal(string).setStyle(style));
            return Optional.empty();
        }, Style.EMPTY);
        return result;
    }

    public record ItemIconBox(int relativeX, ItemStack stack, int width, boolean flat) {}

    private static final Pattern ITEM_PATTERN = Pattern.compile(":([a-z0-9_]+):([a-z0-9_]+):");

    public static Pair<Component, List<ItemIconBox>> processItemIcons(Component component) {
        List<ItemIconBox> icons = new ArrayList<>();
        MutableComponent result = Component.empty();

        component.visit((style, s) -> {
            Matcher matcher = ITEM_PATTERN.matcher(s);
            int lastIdx = 0;

            while (matcher.find()) {
                String mod = matcher.group(1);
                String item = matcher.group(2);
                Identifier rl = Identifier.tryBuild(mod, item);
                if (rl == null) continue;
                Optional<ItemStack> stack = resolveIconStack(rl);

                if (stack.isPresent()) {
                    ItemStack iconStack = stack.get();
                    boolean flat = isFlatItem(iconStack);

                    if (matcher.start() > lastIdx) {
                        result.append(Component.literal(s.substring(lastIdx, matcher.start())).setStyle(style));
                    }
                    icons.add(new ItemIconBox(0, iconStack, 10, flat));
                    result.append(Component.literal("   ").setStyle(style.withInsertion("shrimpo_item")));
                    lastIdx = matcher.end();
                }
            }
            if (lastIdx < s.length()) {
                result.append(Component.literal(s.substring(lastIdx)).setStyle(style));
            }
            return Optional.empty();
        }, Style.EMPTY);

        return Pair.of(result, icons);
    }

    public static List<ItemIconBox> precomputeItemIcons(Font font, Component text, List<ItemIconBox> candidateIcons) {
        List<ItemIconBox> list = new ArrayList<>();
        int[] curX = { 0 };

        text.visit((style, s) -> {
            if (s.isEmpty()) return Optional.empty();
            int pw = font.width(Component.literal(s).setStyle(style));

            if ("shrimpo_item".equals(style.getInsertion()) && !candidateIcons.isEmpty()) {
                ItemIconBox candidate = candidateIcons.remove(0);
                list.add(new ItemIconBox(curX[0], candidate.stack(), 10, candidate.flat()));
            }
            curX[0] += pw;
            return Optional.empty();
        }, Style.EMPTY);

        return list;
    }
    private static Optional<ItemStack> resolveIconStack(Identifier rl) {
        if (rl == null) {
            return Optional.empty();
        }
        return BuiltInRegistries.ITEM.get(rl)
                .map(ItemStack::new)
                .or(() -> BuiltInRegistries.BLOCK.get(rl)
                        .map(holder -> new ItemStack(holder.value()))
                        .filter(stack -> !stack.isEmpty()));
    }

    private static boolean isFlatItem(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        ItemStackRenderState state = new ItemStackRenderState();
        mc.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, mc.level, null, 0);
        return !state.usesBlockLight();
    }
}
