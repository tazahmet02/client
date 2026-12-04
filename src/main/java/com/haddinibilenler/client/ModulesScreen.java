package com.haddinibilenler.client;

import java.io.IOException;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Keyboard;

public class ModulesScreen extends PanelScreen {
    private static final String[] NAMES = {
        "Parlaklık", "1.7 animasyonları", "FPS / CPS göstergesi", "Özel ana menü"
    };
    private static final String[] DESCS = {
        "Her yeri aydınlık yapar (fullbright)",
        "Kılıçla blok yaparken vurma animasyonu",
        "Ekranın köşesinde FPS ve CPS",
        "Oyun açılınca Haddinibilenler hub ekranı"
    };

    private final FlatButton[] toggles = new FlatButton[4];

    public ModulesScreen(GuiScreen parent) {
        super(parent);
    }

    @Override
    protected int tabIndex() {
        return 0;
    }

    private static boolean get(int i) {
        switch (i) {
            case 0: return Settings.fullbright;
            case 1: return Settings.oldAnimations;
            case 2: return Settings.hud;
            default: return Settings.hub;
        }
    }

    private static void flip(int i) {
        switch (i) {
            case 0: Settings.fullbright = !Settings.fullbright; break;
            case 1: Settings.oldAnimations = !Settings.oldAnimations; break;
            case 2: Settings.hud = !Settings.hud; break;
            default: Settings.hub = !Settings.hub; break;
        }
    }

    @Override
    protected void buildContent() {
        for (int i = 0; i < 4; i++) {
            toggles[i] = new FlatButton(i, px + PW - 16 - 70, py + 44 + i * 32, 70, 20, "");
            buttonList.add(toggles[i]);
        }
        refresh();
    }

    private void refresh() {
        for (int i = 0; i < 4; i++) {
            boolean on = get(i);
            toggles[i].displayString = on ? "AÇIK" : "KAPALI";
            toggles[i].textColor = on ? Theme.GREEN : Theme.OFF;
        }
    }

    @Override
    protected void onAction(GuiButton b) throws IOException {
        if (b.id >= 0 && b.id < 4) {
            flip(b.id);
            Settings.save();
            refresh();
        }
    }

    @Override
    protected void drawContent(int mouseX, int mouseY, float partialTicks) {
        for (int i = 0; i < 4; i++) {
            int y = py + 44 + i * 32;
            drawString(fontRendererObj, NAMES[i], px + 16, y + 1, Theme.TEXT);
            drawString(fontRendererObj, DESCS[i], px + 16, y + 12, Theme.MUTED);
        }
        String key = Keyboard.getKeyName(HaddinibilenlerClient.MENU_KEY.getKeyCode());
        drawString(fontRendererObj, "Menü tuşu: " + key, px + 16, py + PH - 16, Theme.MUTED);
    }
}
