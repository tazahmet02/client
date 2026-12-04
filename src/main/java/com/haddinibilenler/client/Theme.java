package com.haddinibilenler.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;

public class Theme {
    public static final int GREEN = 0xFF22C55E;
    public static final int GREEN_DARK = 0xFF16A34A;
    public static final int PANEL = 0xEE0A0F0B;
    public static final int LINE = 0xFF26382C;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFF9CA3AF;
    public static final int OFF = 0xFF9CA3AF;

    public static void border(int x, int y, int w, int h, int color) {
        Gui.drawRect(x, y, x + w, y + 1, color);
        Gui.drawRect(x, y + h - 1, x + w, y + h, color);
        Gui.drawRect(x, y, x + 1, y + h, color);
        Gui.drawRect(x + w - 1, y, x + w, y + h, color);
    }

    /** Buyutulmus ortalanmis yazi. */
    public static void bigText(FontRenderer fr, String s, float cx, float y, float scale, int color) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, y, 0.0F);
        GlStateManager.scale(scale, scale, 1.0F);
        fr.drawStringWithShadow(s, -fr.getStringWidth(s) / 2.0F, 0.0F, color);
        GlStateManager.popMatrix();
    }
}
