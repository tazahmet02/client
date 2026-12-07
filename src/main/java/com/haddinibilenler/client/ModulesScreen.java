package com.haddinibilenler.client;

import java.io.IOException;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Keyboard;

public class ModulesScreen extends PanelScreen {
    private static final int COUNT = 15;
    private static final int PER_PAGE = 4;
    private static final int PAGES = (COUNT + PER_PAGE - 1) / PER_PAGE;
    private static final int STYLE_ROW = 4;

    private static final String[] NAMES = {
        "Parlaklık", "1.7 animasyonları", "FPS / CPS göstergesi", "Özel ana menü",
        "Kılıç vuruş stili", "1.7 yeme animasyonu", "Zoom", "Otomatik koşma",
        "Combo göstergesi", "Ping (ms)", "Tuş göstergesi", "Zırh göstergesi",
        "Koordinat ve yön", "İksir efektleri", "Alçak ateş"
    };
    private static final String[] DESCS = {
        "Her yeri aydınlık yapar (fullbright)",
        "Kılıçla blok yaparken vurma animasyonu",
        "Ekranın köşesinde FPS ve CPS",
        "Oyun açılınca Haddinibilenler hub ekranı",
        "Kılıç vuruşunun şekli (tıkla, değiştir)",
        "Yerken ve içerken de vurma animasyonu",
        "Basılı tutunca yakınlaşır",
        "Tuşla açılır, ileri giderken hep koşar",
        "Art arda kaç vuruş yaptığını sayar",
        "Sunucuya gecikmeni gösterir",
        "WASD ve fare tuşları ekranda görünür",
        "Zırh ve eldeki eşyanın dayanıklılığı",
        "Ekranda XYZ ve baktığın yön",
        "Aktif iksir efektleri ve kalan süre",
        "Yanarken ekrandaki ateşi aşağı indirir"
    };

    private int page;
    private final FlatButton[] toggles = new FlatButton[PER_PAGE];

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
            case 3: return Settings.hub;
            case 4: return Settings.swingStyle != 0;
            case 5: return Settings.oldEating;
            case 6: return Settings.zoom;
            case 7: return Settings.toggleSprint;
            case 8: return Settings.combo;
            case 9: return Settings.ping;
            case 10: return Settings.keystrokes;
            case 11: return Settings.armorHud;
            case 12: return Settings.coords;
            case 13: return Settings.potionHud;
            default: return Settings.lowFire;
        }
    }

    private static void flip(int i) {
        switch (i) {
            case 0: Settings.fullbright = !Settings.fullbright; break;
            case 1: Settings.oldAnimations = !Settings.oldAnimations; break;
            case 2: Settings.hud = !Settings.hud; break;
            case 3: Settings.hub = !Settings.hub; break;
            case 4: Settings.swingStyle = (Settings.swingStyle + 1) % OldItemRenderer.STYLE_NAMES.length; break;
            case 5: Settings.oldEating = !Settings.oldEating; break;
            case 6: Settings.zoom = !Settings.zoom; break;
            case 7: Settings.toggleSprint = !Settings.toggleSprint; break;
            case 8: Settings.combo = !Settings.combo; break;
            case 9: Settings.ping = !Settings.ping; break;
            case 10: Settings.keystrokes = !Settings.keystrokes; break;
            case 11: Settings.armorHud = !Settings.armorHud; break;
            case 12: Settings.coords = !Settings.coords; break;
            case 13: Settings.potionHud = !Settings.potionHud; break;
            default: Settings.lowFire = !Settings.lowFire; break;
        }
    }

    private static String desc(int i) {
        if (i == 6) {
            return DESCS[i] + " (tuş: " + Keyboard.getKeyName(HaddinibilenlerClient.ZOOM_KEY.getKeyCode()) + ")";
        }
        if (i == 7) {
            return DESCS[i] + " (tuş: " + Keyboard.getKeyName(HaddinibilenlerClient.SPRINT_KEY.getKeyCode()) + ")";
        }
        return DESCS[i];
    }

    private int first() {
        return page * PER_PAGE;
    }

    @Override
    protected void buildContent() {
        for (int slot = 0; slot < PER_PAGE; slot++) {
            int idx = first() + slot;
            toggles[slot] = null;
            if (idx >= COUNT) continue;
            toggles[slot] = new FlatButton(idx, px + PW - 16 - 70, py + 44 + slot * 32, 70, 20, "");
            buttonList.add(toggles[slot]);
        }
        int bx = px + PW - 16 - 70;
        buttonList.add(new FlatButton(50, bx, py + PH - 26, 20, 18, "<"));
        buttonList.add(new FlatButton(51, bx + 50, py + PH - 26, 20, 18, ">"));
        refresh();
    }

    private void refresh() {
        for (int slot = 0; slot < PER_PAGE; slot++) {
            if (toggles[slot] == null) continue;
            int idx = first() + slot;
            boolean on = get(idx);
            if (idx == STYLE_ROW) {
                toggles[slot].displayString = OldItemRenderer.STYLE_NAMES[Settings.swingStyle];
            } else {
                toggles[slot].displayString = on ? "AÇIK" : "KAPALI";
            }
            toggles[slot].textColor = on ? Theme.GREEN : Theme.OFF;
        }
    }

    @Override
    protected void onAction(GuiButton b) throws IOException {
        if (b.id == 50) {
            page = (page + PAGES - 1) % PAGES;
            initGui();
        } else if (b.id == 51) {
            page = (page + 1) % PAGES;
            initGui();
        } else if (b.id >= 0 && b.id < COUNT) {
            flip(b.id);
            Settings.save();
            refresh();
        }
    }

    @Override
    protected void drawContent(int mouseX, int mouseY, float partialTicks) {
        for (int slot = 0; slot < PER_PAGE; slot++) {
            int idx = first() + slot;
            if (idx >= COUNT) break;
            int y = py + 44 + slot * 32;
            drawString(fontRendererObj, NAMES[idx], px + 16, y + 1, Theme.TEXT);
            drawString(fontRendererObj, fontRendererObj.trimStringToWidth(desc(idx), 212), px + 16, y + 12, Theme.MUTED);
        }
        int bx = px + PW - 16 - 70;
        drawCenteredString(fontRendererObj, (page + 1) + "/" + PAGES, bx + 35, py + PH - 21, Theme.MUTED);
        String key = Keyboard.getKeyName(HaddinibilenlerClient.MENU_KEY.getKeyCode());
        drawString(fontRendererObj, "Menü tuşu: " + key, px + 16, py + PH - 16, Theme.MUTED);
    }
}
