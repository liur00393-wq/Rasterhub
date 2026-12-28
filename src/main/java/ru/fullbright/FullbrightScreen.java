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
    private int selectedCategory = 0;

    public FullbrightScreen() { super(Text.literal("RasterHub")); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99000000);
        int left = width / 2 - 174, top = height / 2 - 119;
        int right = left + 348, bottom = top + 238;
        context.fill(left, top, right, bottom, PANEL);
        context.fill(left, top, right, top + 2, PURPLE);
        context.fill(left, top + 25, left + 96, bottom, 0xE0100F18);
        context.drawText(textRenderer, "RASTERHUB", left + 12, top + 10, 0xFFFFFFFF, false);
        context.drawText(textRenderer, "1.21.11", right - 48, top + 10, 0xFFAAA4B8, false);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = top + 38 + i * 31;
            boolean selected = selectedCategory == i;
            context.fill(left + 7, y - 4, left + 89, y + 18, selected ? BUTTON_ON : 0x00000000);
            context.drawText(textRenderer, CATEGORIES[i], left + 13, y + 3,
                    selected ? 0xFFFFFFFF : 0xFFAAA4B8, false);
        }

        int x = left + 111;
        context.drawText(textRenderer, CATEGORIES[selectedCategory], x, top + 39, PURPLE, false);
        int y = top + 62;
        switch (selectedCategory) {
            case 0 -> {
                drawModule(context, x, y, "KillAura", FullbrightClient.killAura, "Auto attack nearby players");
                drawModule(context, x, y + 39, "AimAssist", FullbrightClient.aimAssist, "Smoothly aim at nearby players");
            }
            case 1 -> {
                drawModule(context, x, y, "AutoSprint", FullbrightClient.autoSprint, "Sprint while moving forward");
                drawModule(context, x, y + 39, "Speed", FullbrightClient.speed, "Small ground movement boost");
                drawModule(context, x, y + 78, "NoFall", FullbrightClient.noFall, "Client fall-distance reset; server may override");
                drawModule(context, x, y + 117, "CreativeFly", FullbrightClient.creativeFly, "Works only when flight is allowed");
            }
            case 2 -> {
                drawModule(context, x, y, "Fullbright", FullbrightClient.enabled, "Maximum world brightness");
                drawModule(context, x, y + 39, "ESP", FullbrightClient.esp, "Outline nearby living entities");
                drawModule(context, x, y + 78, "PlayerGlow", FullbrightClient.playerGlow, "Highlight nearby living entities");
            }
            case 3 -> drawInfo(context, x, y, "InventoryMove is not implemented yet.");
            case 4 -> drawInfo(context, x, y, "More modules are still being added.");
        }
        context.drawText(textRenderer, "INSERT  -  close", left + 12, bottom - 17, 0xFFAAA4B8, false);
    }

    private void drawInfo(DrawContext context, int x, int y, String message) {
        context.drawText(textRenderer, message, x, y + 7, 0xFFAAA4B8, false);
    }

    private void drawModule(DrawContext context, int x, int y, String name, boolean active, String description) {
        context.fill(x, y, x + 220, y + 34, active ? BUTTON_ON : BUTTON);
        context.drawText(textRenderer, name, x + 10, y + 5, 0xFFFFFFFF, false);
        context.drawText(textRenderer, active ? "ON" : "OFF", x + 184, y + 5, PURPLE, false);
        context.drawText(textRenderer, description, x + 10, y + 19, 0xFFAAA4B8, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x(), my = click.y();
        if (click.button() == 0) {
            int left = width / 2 - 174, top = height / 2 - 119;
            for (int i = 0; i < CATEGORIES.length; i++) {
                int y = top + 38 + i * 31;
                if (mx >= left + 7 && mx <= left + 89 && my >= y - 4 && my <= y + 18) {
                    selectedCategory = i;
                    return true;
                }
            }
            int x = left + 111, y = top + 62;
            if (mx >= x && mx <= x + 220) {
                int row = (int) ((my - y) / 39);
                if (selectedCategory == 0 && row >= 0 && row <= 1 && my >= y + row * 39 && my <= y + row * 39 + 34) {
                    if (row == 0) FullbrightClient.toggleKillAura();
                    else FullbrightClient.toggleAimAssist();
                    return true;
                }
                if (selectedCategory == 1 && row >= 0 && row <= 3 && my >= y + row * 39 && my <= y + row * 39 + 34) {
                    switch (row) {
                        case 0 -> FullbrightClient.toggleAutoSprint();
                        case 1 -> FullbrightClient.toggleSpeed();
                        case 2 -> FullbrightClient.toggleNoFall();
                        case 3 -> FullbrightClient.toggleCreativeFly();
                    }
                    return true;
                }
                if (selectedCategory == 2) {
                    if (my >= y && my <= y + 34) { FullbrightClient.toggleFullbright(); return true; }
                    if (my >= y + 39 && my <= y + 73) { FullbrightClient.toggleEsp(); return true; }
                    if (my >= y + 78 && my <= y + 112) { FullbrightClient.togglePlayerGlow(); return true; }
                }
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean shouldPause() { return false; }
}
