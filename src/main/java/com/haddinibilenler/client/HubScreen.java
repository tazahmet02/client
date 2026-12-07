package com.haddinibilenler.client;

import java.io.IOException;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;

import org.lwjgl.input.Keyboard;

/** Ana menu yerine gelen Haddinibilenler hub ekrani. */
public class HubScreen extends BaseScreen {
    private GuiTextField ipField;
    private String ipText;

    public HubScreen() {
        this.ipText = Settings.lastIp == null || Settings.lastIp.trim().isEmpty()
                ? HaddinibilenlerClient.SERVER_IP : Settings.lastIp;
    }

    private int top() {
        return Math.max(8, height / 2 - 105);
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        int cx = width / 2;
        int top = top();

        ipField = new GuiTextField(0, fontRendererObj, cx - 100, top + 56, 200, 20);
        ipField.setMaxStringLength(128);
        ipField.setText(ipText);
        ipField.setFocused(true);

        FlatButton play = new FlatButton(1, cx - 100, top + 82, 200, 24, "OYNA");
        play.primary = true;
        buttonList.add(play);

        buttonList.add(new FlatButton(2, cx - 100, top + 112, 98, 20, "Sunucu listesi"));
        buttonList.add(new FlatButton(3, cx + 2, top + 112, 98, 20, "Tek oyunculu"));
        buttonList.add(new FlatButton(4, cx - 100, top + 136, 98, 20, "Kozmetik"));
        buttonList.add(new FlatButton(5, cx + 2, top + 136, 98, 20, "Modüller"));
        buttonList.add(new FlatButton(6, cx - 100, top + 160, 98, 20, "Seçenekler"));
        buttonList.add(new FlatButton(7, cx + 2, top + 160, 98, 20, "Çıkış"));
    }

    private void connect() {
        String ip = ipField.getText().trim();
        if (ip.isEmpty()) return;
        Settings.lastIp = ip;
        Settings.save();
        mc.displayGuiScreen(new GuiConnecting(this, mc,
                new ServerData(HaddinibilenlerClient.SERVER_NAME, ip, false)));
    }

    @Override
    protected void actionPerformed(GuiButton b) throws IOException {
        ipText = ipField.getText();
        switch (b.id) {
            case 1: connect(); break;
            case 2: mc.displayGuiScreen(new GuiMultiplayer(this)); break;
            case 3: mc.displayGuiScreen(new GuiSelectWorld(this)); break;
            case 4: mc.displayGuiScreen(new CosmeticsScreen(this)); break;
            case 5: mc.displayGuiScreen(new ModulesScreen(this)); break;
            case 6: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
            case 7: mc.shutdown(); break;
            default: break;
        }
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (ipField.textboxKeyTyped(c, key)) return;
        if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) connect();
        // ESC bilerek yok sayilir: hub'dan oyun kapanmasin
    }

    @Override
    protected void mouseClicked(int x, int y, int btn) throws IOException {
        super.mouseClicked(x, y, btn);
        ipField.mouseClicked(x, y, btn);
    }

    @Override
    public void updateScreen() {
        ipField.updateCursorCounter();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawBackdrop();
        int cx = width / 2;
        int top = top();

        Theme.bigText(fontRendererObj, "HADDİNİBİLENLER", cx, top, 2.5F, Theme.GREEN);
        drawRect(cx - 30, top + 26, cx + 30, top + 28, Theme.GREEN);
        drawCenteredString(fontRendererObj, "Factions  •  Klasik PvP  •  1.8.8", cx, top + 34, Theme.MUTED);
        drawString(fontRendererObj, "SUNUCU ADRESİ", cx - 100, top + 45, Theme.MUTED);
        ipField.drawTextBox();

        drawString(fontRendererObj, "Oyuncu: " + mc.getSession().getUsername(), 8, height - 14, Theme.MUTED);
        String ver = "Haddinibilenler Client v2.2";
        drawString(fontRendererObj, ver, width - fontRendererObj.getStringWidth(ver) - 8, height - 14, Theme.GREEN);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
