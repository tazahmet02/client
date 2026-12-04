package com.haddinibilenler.client;

import java.util.Random;

import net.minecraft.client.gui.GuiScreen;

/** Hub ve paneller icin ortak arka plan: koyu gradyan + yukari suzulen yesil parcaciklar. */
public abstract class BaseScreen extends GuiScreen {
    private static final int N = 70;
    private static final float[] PX = new float[N];
    private static final float[] PY = new float[N];
    private static final float[] PS = new float[N];
    private static final float[] PZ = new float[N];

    static {
        Random r = new Random(7L);
        for (int i = 0; i < N; i++) {
            PX[i] = r.nextFloat();
            PY[i] = r.nextFloat();
            PS[i] = 0.01F + r.nextFloat() * 0.03F;
            PZ[i] = r.nextFloat();
        }
    }

    protected void drawBackdrop() {
        drawGradientRect(0, 0, width, height, 0xFF040705, 0xFF0A1F11);
        float t = (System.currentTimeMillis() % 1000000L) / 1000.0F;
        for (int i = 0; i < N; i++) {
            float y = (PY[i] - t * PS[i]) % 1.0F;
            if (y < 0.0F) y += 1.0F;
            float x = PX[i] + (float) Math.sin(t * 0.5F + i) * 0.01F;
            int sx = (int) (x * width);
            int sy = (int) (y * height);
            int size = PZ[i] > 0.7F ? 2 : 1;
            int alpha = (int) (40 + 90 * PZ[i]);
            drawRect(sx, sy, sx + size, sy + size, (alpha << 24) | 0x22C55E);
        }
        drawGradientRect(0, 0, width, 40, 0x90000000, 0x00000000);
        drawGradientRect(0, height - 40, width, height, 0x00000000, 0x90000000);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
