package com.haddinibilenler.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;

/**
 * El animasyonlari:
 *  - 1.7 blok vurusu: kilicla blok yaparken vurunca kilic sallanir
 *  - 1.7 yeme/icme: yerken ve icerken de vurus animasyonu gorunur
 *  - Kilic vurus stilleri: vurusun buyuklugu ve yonu degisir
 *  - Alcak ates
 * 1.8'de blok/yeme sirasinda swing animasyonu 0'a sabitlenir; burada o swing'i geri ekliyoruz.
 */
public class OldItemRenderer extends ItemRenderer {
    public static final String[] STYLE_NAMES = {"Varsayılan", "Küçük", "Geniş", "Kesme", "Yan"};

    // Her stil: {x donusu (asagi vurus), y donusu, z donusu (yana vurus), kayma}
    private static final float[][] STYLES = {
        {1.00F, 1.00F, 1.00F, 1.00F},
        {0.45F, 0.45F, 0.45F, 0.50F},
        {1.35F, 1.40F, 1.40F, 1.20F},
        {1.25F, 0.30F, 0.30F, 0.80F},
        {0.50F, 1.60F, 1.70F, 1.00F}
    };

    private final Minecraft client;

    public OldItemRenderer(Minecraft mc) {
        super(mc);
        this.client = mc;
    }

    @Override
    public void renderItemInFirstPerson(float partialTicks) {
        boolean pushed = false;
        EntityPlayerSP p = client.thePlayer;
        if (p != null) {
            float swing = p.getSwingProgress(partialTicks);
            if (swing > 0.0F) {
                ItemStack stack = p.getHeldItem();
                int style = Math.max(0, Math.min(Settings.swingStyle, STYLES.length - 1));
                float[] k = STYLES[style];
                if (p.isUsingItem() && stack != null) {
                    EnumAction act = stack.getItemUseAction();
                    if (Settings.oldAnimations && act == EnumAction.BLOCK) {
                        GlStateManager.pushMatrix();
                        pushed = true;
                        applySwing(swing, k[0], k[1], k[2], k[3]);
                    } else if (Settings.oldEating && (act == EnumAction.EAT || act == EnumAction.DRINK)) {
                        GlStateManager.pushMatrix();
                        pushed = true;
                        applySwing(swing, 1.0F, 1.0F, 1.0F, 1.0F);
                    }
                } else if (style != 0 && stack != null && stack.getItem() instanceof ItemSword) {
                    // Normal vurusta oyun zaten 1.0'lik swing uyguluyor, farki ekliyoruz
                    GlStateManager.pushMatrix();
                    pushed = true;
                    applySwing(swing, k[0] - 1.0F, k[1] - 1.0F, k[2] - 1.0F, k[3] - 1.0F);
                }
            }
        }
        super.renderItemInFirstPerson(partialTicks);
        if (pushed) GlStateManager.popMatrix();
    }

    /** Alcak ates: yanarken ekrandaki ates goruntusunu asagi indirir. */
    @Override
    public void renderOverlays(float partialTicks) {
        EntityPlayerSP p = client.thePlayer;
        if (Settings.lowFire && p != null && p.isBurning()) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, -0.25F, 0.0F);
            super.renderOverlays(partialTicks);
            GlStateManager.popMatrix();
        } else {
            super.renderOverlays(partialTicks);
        }
    }

    private void applySwing(float swing, float kx, float ky, float kz, float kt) {
        float pi = (float) Math.PI;
        float root = MathHelper.sqrt_float(swing);
        float sRoot = MathHelper.sin(root * pi);

        GlStateManager.translate(-0.4F * sRoot * kt,
                0.2F * MathHelper.sin(root * pi * 2.0F) * kt,
                -0.2F * MathHelper.sin(swing * pi) * kt);
        // Esyanin kendi eksenine gore vurus donusleri
        GlStateManager.translate(0.56F, -0.52F, -0.71999997F);
        GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(MathHelper.sin(swing * swing * pi) * -20.0F * ky, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(sRoot * -20.0F * kz, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(sRoot * -80.0F * kx, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(-45.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.56F, 0.52F, 0.71999997F);
    }
}
