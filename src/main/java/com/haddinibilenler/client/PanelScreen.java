package com.haddinibilenler.client;

import java.io.IOException;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Keyboard;

/** Ortada duran paneller (Modüller / Kozmetik) icin ortak iskelet. */
public abstract class PanelScreen extends BaseScreen {
    protected static final int PW = 320;
    protected static final int PH = 196;

    protected final GuiScreen parent;
    protected int px;
    protected int py;

    protected PanelScreen(GuiScreen parent) {
        this.parent = parent;
    }

    protected abstract int tabIndex();

    protected abstract void buildContent();

    protected abstract void onAction(GuiButton b) throws IOException;

    protected abstract void drawContent(int mouseX, int mouseY, float partialTicks);

    @Override
    public void initGui() {
        buttonList.clear();
        px = (width - PW) / 2;
        py = (height - PH) / 2;

        FlatButton t0 = new FlatButton(100, px + 8, py + 7, 74, 18, "Modüller");
        t0.primary = tabIndex() == 0;
        FlatButton t1 = new FlatButton(101, px + 86, py + 7, 74, 18, "Kozmetik");
        t1.primary = tabIndex() == 1;
        buttonList.add(t0);
        buttonList.add(t1);
        buttonList.add(new FlatButton(103, px + 164, py + 7, 74, 18, "Düzen"));
        buttonList.add(new FlatButton(102, px + PW - 62, py + 7, 54, 18, "Kapat"));
        buildContent();
    }

    @Override
    protected void actionPerformed(GuiButton b) throws IOException {
        if (b.id == 100) {
            if (tabIndex() != 0) mc.displayGuiScreen(new ModulesScreen(parent));
        } else if (b.id == 101) {
            if (tabIndex() != 1) mc.displayGuiScreen(new CosmeticsScreen(parent));
        } else if (b.id == 103) {
            mc.displayGuiScreen(new HudEditorScreen(parent));
        } else if (b.id == 102) {
            mc.displayGuiScreen(parent);
        } else {
            onAction(b);
        }
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == Keyboard.KEY_ESCAPE
                || (parent == null && key == HaddinibilenlerClient.MENU_KEY.getKeyCode())) {
            mc.displayGuiScreen(parent);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (mc.theWorld != null) {
            drawGradientRect(0, 0, width, height, 0xB0050805, 0xD0050805);
        } else {
            drawBackdrop();
        }
        drawRect(px, py, px + PW, py + PH, Theme.PANEL);
        Theme.border(px, py, PW, PH, Theme.LINE);
        drawRect(px, py + 31, px + PW, py + 32, Theme.LINE);
        drawRect(px, py, px + PW, py + 2, Theme.GREEN);

        drawContent(mouseX, mouseY, partialTicks);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
