package com.haddinibilenler.client;

import java.awt.Desktop;
import java.io.IOException;
import java.util.List;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class CosmeticsScreen extends PanelScreen {

    public CosmeticsScreen(GuiScreen parent) {
        super(parent);
    }

    @Override
    protected int tabIndex() {
        return 1;
    }

    @Override
    protected void buildContent() {
        int x = px + 16;
        buttonList.add(new FlatButton(2, x, py + 56, 20, 20, "<"));
        buttonList.add(new FlatButton(3, x + 130, py + 56, 20, 20, ">"));
        buttonList.add(new FlatButton(4, x, py + 104, 20, 20, "<"));
        buttonList.add(new FlatButton(5, x + 130, py + 104, 20, 20, ">"));
        buttonList.add(new FlatButton(6, x, py + 136, 150, 20, "Dosyaları yenile"));
        buttonList.add(new FlatButton(7, x, py + 160, 150, 20, "Klasörü aç"));
    }

    private static String cycle(List<String> list, String cur, int dir) {
        int i = list.indexOf(cur);
        if (i < 0) i = 0;
        i = (i + dir + list.size()) % list.size();
        return list.get(i);
    }

    @Override
    protected void onAction(GuiButton b) throws IOException {
        switch (b.id) {
            case 2: Settings.cape = cycle(Textures.listCapes(), Settings.cape, -1); break;
            case 3: Settings.cape = cycle(Textures.listCapes(), Settings.cape, 1); break;
            case 4: Settings.skin = cycle(Textures.listSkins(), Settings.skin, -1); break;
            case 5: Settings.skin = cycle(Textures.listSkins(), Settings.skin, 1); break;
            case 6: Textures.clear(); break;
            case 7:
                try {
                    Desktop.getDesktop().open(Textures.baseDir);
                } catch (Throwable t) {
                    // klasor acilamadi
                }
                break;
            default: break;
        }
        Settings.save();
    }

    @Override
    protected void drawContent(int mouseX, int mouseY, float partialTicks) {
        int x = px + 16;
        drawString(fontRendererObj, "PELERİN", x, py + 44, Theme.MUTED);
        drawCenteredString(fontRendererObj,
                fontRendererObj.trimStringToWidth(Textures.label(Settings.cape), 100), x + 75, py + 62, Theme.TEXT);
        drawString(fontRendererObj, "SKİN", x, py + 92, Theme.MUTED);
        drawCenteredString(fontRendererObj,
                fontRendererObj.trimStringToWidth(Textures.label(Settings.skin), 100), x + 75, py + 110, Theme.TEXT);

        // Onizleme kutusu
        int bx = px + 184;
        int by = py + 40;
        int bw = PW - 184 - 12;
        int bh = PH - 40 - 12;
        drawRect(bx, by, bx + bw, by + bh, 0x99000000);
        Theme.border(bx, by, bw, bh, Theme.LINE);

        if (mc.thePlayer != null) {
            float spin = (System.currentTimeMillis() % 7200L) / 20.0F;
            drawPlayer(bx + bw / 2, by + bh - 20, 58, spin);
        } else {
            drawFlatPreview(bx, by, bw, bh);
        }
    }

    /** Dunyada degilken: skin'in yuzu ve pelerinin arkasi duz resim olarak gorunur. */
    private void drawFlatPreview(int bx, int by, int bw, int bh) {
        ResourceLocation skin = Textures.skin(Settings.skin);
        ResourceLocation cape = Textures.cape(Settings.cape);

        if (skin != null) {
            region(skin, bx + 12, by + 28, 48, 48, 8, 8, 8, 8, 64, 64);
            region(skin, bx + 12, by + 28, 48, 48, 40, 8, 8, 8, 64, 64);
        } else {
            drawRect(bx + 12, by + 28, bx + 60, by + 76, 0xFF1F2D24);
            drawCenteredString(fontRendererObj, "?", bx + 36, by + 48, Theme.MUTED);
        }
        if (cape != null) {
            region(cape, bx + 72, by + 28, 30, 48, 1, 1, 10, 16, 64, 32);
        } else {
            drawRect(bx + 72, by + 28, bx + 102, by + 76, 0xFF1F2D24);
            drawCenteredString(fontRendererObj, "?", bx + 87, by + 48, Theme.MUTED);
        }
        drawCenteredString(fontRendererObj, "Skin", bx + 36, by + 82, Theme.MUTED);
        drawCenteredString(fontRendererObj, "Pelerin", bx + 87, by + 82, Theme.MUTED);
        drawCenteredString(fontRendererObj, "3D önizleme için", bx + bw / 2, by + bh - 24, Theme.MUTED);
        drawCenteredString(fontRendererObj, "bir sunucuya gir", bx + bw / 2, by + bh - 14, Theme.MUTED);
    }

    private void region(ResourceLocation rl, int x, int y, int w, int h,
                        float u, float v, int uw, int vh, float tw, float th) {
        mc.getTextureManager().bindTexture(rl);
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        Gui.drawScaledCustomSizeModalRect(x, y, u, v, uw, vh, w, h, tw, th);
    }

    /** Oyuncuyu kendi ekseninde donen 3D model olarak cizer (envanterdeki gibi). */
    private void drawPlayer(int x, int y, int scale, float yaw) {
        EntityPlayerSP ent = mc.thePlayer;
        if (ent == null) return;
        float rOff = ent.renderYawOffset;
        float rYaw = ent.rotationYaw;
        float rPitch = ent.rotationPitch;
        float pHead = ent.prevRotationYawHead;
        float head = ent.rotationYawHead;

        GlStateManager.enableColorMaterial();
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, 50.0F);
        GlStateManager.scale((float) (-scale), (float) scale, (float) scale);
        GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
        RenderHelper.enableStandardItemLighting();
        GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);

        ent.renderYawOffset = yaw;
        ent.rotationYaw = yaw;
        ent.rotationPitch = 0.0F;
        ent.rotationYawHead = yaw;
        ent.prevRotationYawHead = yaw;

        RenderManager rm = mc.getRenderManager();
        rm.setPlayerViewY(180.0F);
        rm.setRenderShadow(false);
        rm.renderEntityWithPosYaw(ent, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F);
        rm.setRenderShadow(true);

        ent.renderYawOffset = rOff;
        ent.rotationYaw = rYaw;
        ent.rotationPitch = rPitch;
        ent.prevRotationYawHead = pHead;
        ent.rotationYawHead = head;

        GlStateManager.popMatrix();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }
}
