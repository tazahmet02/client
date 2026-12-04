package com.haddinibilenler.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;

/** Duz, koyu-yesil temali buton. */
public class FlatButton extends GuiButton {
    public boolean primary;
    public int textColor = Theme.TEXT;

    public FlatButton(int id, int x, int y, int w, int h, String text) {
        super(id, x, y, w, h, text);
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition
                && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;

        int bg;
        int border;
        if (primary) {
            bg = hovered ? Theme.GREEN : Theme.GREEN_DARK;
            border = 0xFF4ADE80;
        } else {
            bg = hovered ? 0xEE1F2D24 : 0xBB101712;
            border = hovered ? Theme.GREEN : Theme.LINE;
        }
        Gui.drawRect(xPosition, yPosition, xPosition + width, yPosition + height, bg);
        Theme.border(xPosition, yPosition, width, height, border);

        FontRenderer fr = mc.fontRendererObj;
        int tc = !enabled ? 0xFF6B7280 : (primary ? 0xFF04130A : textColor);
        int tx = xPosition + (width - fr.getStringWidth(displayString)) / 2;
        int ty = yPosition + (height - 8) / 2;
        if (primary) fr.drawString(displayString, tx, ty, tc);
        else fr.drawStringWithShadow(displayString, tx, ty, tc);
    }
}
