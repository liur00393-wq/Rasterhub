package ru.fullbright;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class FullbrightScreen extends Screen {
    private static final int PURPLE = 0xFF9B5CFF;
    private static final int PANEL = 0xF0181722;
    private static final int BUTTON = 0xFF292536;
    private static final int BUTTON_ON = 0xFF56318A;
    private static final String[] CATEGORIES = {"Combat", "Movement", "Render", "Player", "Misc"};
    private int selectedCategory = 2;

    public FullbrightScreen() {
        super(Text.literal("RasterHub"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99000000);

        int left = width / 2 - 150;
        int top = height / 2 - 94;
        int right = left + 300;
        int bottom = top + 188;

        context.fill(left, top, right, bottom, PANEL);
        context.fill(left, top, right, top + 2, PURPLE);
        context.fill(left, top + 25, left + 88, bottom, 0xE0100F18);
        context.drawText(textRenderer, "RASTERHUB", left + 12, top + 10, 0xFFFFFFFF, false);
        context.drawText(textRenderer, "1.21.11", right - 48, top + 10, 0xFFAAA4B8, false);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = top + 36 + i * 27;
            boolean selected = selectedCategory == i;
            context.fill(left + 7, y - 4, left + 81, y + 17, selected ? BUTTON_ON : 0x00000000);
            context.drawText(textRenderer, CATEGORIES[i], left + 14, y + 2,
                    selected ? 0xFFFFFFFF : 0xFFAAA4B8, false);
        }

        int contentX = left + 102;
        context.drawText(textRenderer, CATEGORIES[selectedCategory], contentX, top + 39, PURPLE, false);

        if (selectedCategory == 2) {
            int bx = contentX;
            int by = top + 61;
            context.fill(bx, by, bx + 181, by + 34, FullbrightClient.enabled ? BUTTON_ON : BUTTON);
            context.drawText(textRenderer, "Fullbright", bx + 10, by + 6, 0xFFFFFFFF, false);
            context.drawText(textRenderer, FullbrightClient.enabled ? "ON" : "OFF",
                    bx + 145, by + 6, PURPLE, false);
            context.drawText(textRenderer, "Maximum world brightness", bx + 10, by + 20,
                    0xFFAAA4B8, false);
        } else {
            context.drawText(textRenderer, "Modules will appear here", contentX, top + 67,
                    0xFFAAA4B8, false);
        }

        context.drawText(textRenderer, "INSERT  -  close", left + 12, bottom - 17, 0xFFAAA4B8, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mouseX = click.x();
        double mouseY = click.y();
        if (click.button() == 0) {
            int left = width / 2 - 150;
            int top = height / 2 - 94;

            for (int i = 0; i < CATEGORIES.length; i++) {
                int y = top + 36 + i * 27;
                if (mouseX >= left + 7 && mouseX <= left + 81
                        && mouseY >= y - 4 && mouseY <= y + 17) {
                    selectedCategory = i;
                    return true;
                }
            }

            if (selectedCategory == 2) {
                int bx = left + 102;
                int by = top + 61;
                if (mouseX >= bx && mouseX <= bx + 181 && mouseY >= by && mouseY <= by + 34) {
                    FullbrightClient.toggle();
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
