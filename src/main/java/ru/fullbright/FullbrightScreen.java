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

    public FullbrightScreen() {
        super(Text.literal("Fullbright"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Avoid renderBackground(): its blur conflicts with the superclass screen render path.
        context.fill(0, 0, width, height, 0x99000000);

        int left = width / 2 - 105;
        int top = height / 2 - 62;

        context.fill(left, top, left + 210, top + 124, PANEL);
        context.fill(left, top, left + 210, top + 2, PURPLE);
        context.drawText(textRenderer, "FULLBRIGHT", left + 14, top + 13, 0xFFFFFFFF, false);
        context.drawText(textRenderer, "Visual module", left + 14, top + 30, 0xFFAAA4B8, false);

        int bx = left + 14, by = top + 55;
        context.fill(bx, by, bx + 182, by + 28, FullbrightClient.enabled ? BUTTON_ON : BUTTON);
        String state = FullbrightClient.enabled ? "ON" : "OFF";
        context.drawText(textRenderer, "Fullbright", bx + 9, by + 9, 0xFFFFFFFF, false);
        context.drawText(textRenderer, state, bx + 151, by + 9, PURPLE, false);

        context.drawText(textRenderer, "INSERT  -  close menu", left + 14, top + 101, 0xFFAAA4B8, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        int left = width / 2 - 105;
        int top = height / 2 - 62;
        if (button == 0 && mouseX >= left + 14 && mouseX <= left + 196
                && mouseY >= top + 55 && mouseY <= top + 83) {
            FullbrightClient.toggle();
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
