package com.haddinibilenler.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

/**
 * 1.7 tarzi: kilicla blok yaparken vurunca kilic sallanir.
 * 1.8'de blok yaparken swing animasyonu 0'a sabitlenir; burada o swing'i geri ekliyoruz.
 */
public class OldItemRenderer extends ItemRenderer {
    private final Minecraft client;

    public OldItemRenderer(Minecraft mc) {
        super(mc);
        this.client = mc;
    }

    @Override
    public void renderItemInFirstPerson(float partialTicks) {
        boolean pushed = false;
        if (Settings.oldAnimations) {
            EntityPlayerSP p = client.thePlayer;
            if (p != null && p.isUsingItem()) {
                ItemStack stack = p.getHeldItem();
                if (stack != null && stack.getItemUseAction() == EnumAction.BLOCK) {
                    float swing = p.getSwingProgress(partialTicks);
                    if (swing > 0.0F) {
                        GlStateManager.pushMatrix();
                        pushed = true;
                        applySwing(swing);
                    }
                }
            }
        }
        super.renderItemInFirstPerson(partialTicks);
        if (pushed) GlStateManager.popMatrix();
    }

    private void applySwing(float swing) {
        float pi = (float) Math.PI;
        float root = MathHelper.sqrt_float(swing);
        float sRoot = MathHelper.sin(root * pi);

        GlStateManager.translate(-0.4F * sRoot,
                0.2F * MathHelper.sin(root * pi * 2.0F),
                -0.2F * MathHelper.sin(swing * pi));
        // Esyanin kendi eksenine gore vurus donusleri
        GlStateManager.translate(0.56F, -0.52F, -0.71999997F);
        GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(MathHelper.sin(swing * swing * pi) * -20.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(sRoot * -20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(sRoot * -80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(-45.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.56F, 0.52F, 0.71999997F);
    }
}
