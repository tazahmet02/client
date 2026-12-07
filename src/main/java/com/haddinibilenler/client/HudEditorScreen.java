package com.haddinibilenler.client;

import java.io.IOException;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Keyboard;

/** Gostergeleri surukleyerek ekranda istedigin yere yerlestirdigin ekran. */
public class HudEditorScreen extends BaseScreen {
    private final GuiScreen parent;
    private Hud.Element dragging;
    private int grabX;
    private int grabY;

    public HudEditorScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        FlatButton reset = new FlatButton(1, width / 2 - 102, 8, 100, 20, "Sıfırla");
        FlatButton done = new FlatButton(2, width / 2 + 2, 8, 100, 20, "Bitti");
        done.primary = true;
        buttonList.add(reset);
        buttonList.add(done);
    }

    private void close() {
        Settings.save();
        mc.displayGuiScreen(new ModulesScreen(parent));
    }

    @Override
    protected void actionPerformed(GuiButton b) throws IOException {
        if (b.id == 1) {
            Hud.reset();
            Settings.save();
        } else if (b.id == 2) {
            close();
        }
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == Keyboard.KEY_ESCAPE) close();
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        super.mouseClicked(mx, my, btn);
        if (btn != 0) return;
        for (int i = Hud.ELEMENTS.size() - 1; i >= 0; i--) {
            Hud.Element e = Hud.ELEMENTS.get(i);
            int[] b = Hud.bounds(e, mc, width, height, true);
            if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) {
                dragging = e;
                grabX = mx - b[0];
                grabY = my - b[1];
                break;
            }
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int btn, long time) {
        if (dragging == null) return;
        int[] b = Hud.bounds(dragging, mc, width, height, true);
        int nx = Math.max(0, Math.min(mx - grabX, Math.max(0, width - b[2])));
        int ny = Math.max(0, Math.min(my - grabY, Math.max(0, height - b[3])));
        Hud.setAbsolute(dragging, nx, ny, b[2], b[3], width, height);
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        super.mouseReleased(mx, my, state);
        if (dragging != null) {
            dragging = null;
            Settings.save();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (mc.theWorld != null) {
            drawGradientRect(0, 0, width, height, 0x90000000, 0x90000000);
        } else {
            drawBackdrop();
        }
        // orta kilavuz cizgileri
        drawRect(width / 2, 0, width / 2 + 1, height, 0x3322C55E);
        drawRect(0, height / 2, width, height / 2 + 1, 0x3322C55E);

        for (Hud.Element e : Hud.ELEMENTS) {
            int[] b = Hud.bounds(e, mc, width, height, true);
            if (b[2] <= 0 || b[3] <= 0) continue;
            boolean on = e.enabled();
            e.draw(mc, b[0], b[1], b[2], b[3], Hud.position(e).right, true);
            if (!on) drawRect(b[0], b[1], b[0] + b[2], b[1] + b[3], 0xB0000000);
            int border = e == dragging ? Theme.GREEN : (on ? 0xFF4ADE80 : 0xFF6B7280);
            Theme.border(b[0] - 1, b[1] - 1, b[2] + 2, b[3] + 2, border);
            String label = on ? e.name : e.name + " (kapalı)";
            int ly = b[1] >= 12 ? b[1] - 11 : b[1] + b[3] + 3;
            drawString(fontRendererObj, label, b[0], ly, on ? Theme.TEXT : Theme.MUTED);
        }

        drawCenteredString(fontRendererObj, "Göstergeleri sürükleyip istediğin yere bırak", width / 2, 34, Theme.MUTED);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
