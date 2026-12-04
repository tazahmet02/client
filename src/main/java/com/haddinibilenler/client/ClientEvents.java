package com.haddinibilenler.client;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class ClientEvents {

    private static class Slot {
        Object last;  // en son bizim yazdigimiz deger
        Object orig;  // oyunun kendi degeri
    }

    private final Slot skinSlot = new Slot();
    private final Slot capeSlot = new Slot();
    private final Slot typeSlot = new Slot();
    private NetworkPlayerInfo lastInfo;
    private Field fSkin, fCape, fType;
    private boolean reflectionTried;
    private boolean swapped;
    private float prevGamma = -1.0F;
    private final List<Long> clicks = new ArrayList<Long>();

    // ---------- Tick: menu tusu, parlaklik, 1.7 el animasyonu ----------
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();

        if (!swapped && mc.entityRenderer != null) swapItemRenderer(mc);

        if (HaddinibilenlerClient.MENU_KEY.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(new ModulesScreen(null));
        }

        GameSettings gs = mc.gameSettings;
        if (Settings.fullbright) {
            if (gs.gammaSetting < 100.0F) {
                prevGamma = gs.gammaSetting;
                gs.gammaSetting = 100.0F;
            }
        } else if (gs.gammaSetting >= 100.0F) {
            gs.gammaSetting = prevGamma >= 0.0F ? prevGamma : 1.0F;
            prevGamma = -1.0F;
        }
    }

    /** Oyunun el cizicisini (ItemRenderer) 1.7 animasyonlu olanla degistirir. */
    private void swapItemRenderer(Minecraft mc) {
        swapped = true;
        try {
            for (Field f : EntityRenderer.class.getDeclaredFields()) {
                if (f.getType() == ItemRenderer.class) {
                    f.setAccessible(true);
                    f.set(mc.entityRenderer, new OldItemRenderer(mc));
                    break;
                }
            }
        } catch (Throwable t) {
            // olmazsa oyun normal animasyonla devam eder
        }
    }

    // ---------- Skin ve pelerin ----------
    private void initReflection() {
        reflectionTried = true;
        try {
            List<Field> locs = new ArrayList<Field>();
            for (Field f : NetworkPlayerInfo.class.getDeclaredFields()) {
                if (f.getType() == ResourceLocation.class) {
                    f.setAccessible(true);
                    locs.add(f);
                } else if (f.getType() == String.class) {
                    f.setAccessible(true);
                    fType = f;
                }
            }
            // Siralama: once locationSkin, sonra locationCape
            if (locs.size() >= 2) {
                fSkin = locs.get(0);
                fCape = locs.get(1);
            }
        } catch (Throwable t) {
            fSkin = null;
            fCape = null;
        }
    }

    private void apply(Field f, NetworkPlayerInfo info, Object want, Slot s) throws IllegalAccessException {
        Object cur = f.get(info);
        if (cur != s.last) s.orig = cur;
        if (want != null) {
            f.set(info, want);
            s.last = want;
        } else if (s.last != null) {
            f.set(info, s.orig);
            s.last = null;
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.getNetHandler() == null) return;
        if (!reflectionTried) initReflection();
        if (fSkin == null || fCape == null) return;

        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        if (info == null) return;
        if (info != lastInfo) {
            lastInfo = info;
            skinSlot.last = skinSlot.orig = null;
            capeSlot.last = capeSlot.orig = null;
            typeSlot.last = typeSlot.orig = null;
        }
        try {
            ResourceLocation skin = Textures.skin(Settings.skin);
            apply(fSkin, info, skin, skinSlot);
            apply(fCape, info, Textures.cape(Settings.cape), capeSlot);
            if (fType != null) {
                String type = skin == null ? null : (Textures.isSlim(Settings.skin) ? "slim" : "default");
                apply(fType, info, type, typeSlot);
            }
        } catch (Throwable t) {
            fSkin = null; // sorun varsa tekrar tekrar denemesin
        }
    }

    // ---------- Ozel ana menu (hub) ----------
    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent e) {
        if (Settings.hub && e.gui instanceof GuiMainMenu) {
            e.gui = new HubScreen();
        }
    }

    // ---------- CPS sayaci ----------
    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (e.button == 0 && e.buttonstate) clicks.add(System.currentTimeMillis());
    }

    // ---------- FPS / CPS gostergesi ----------
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text e) {
        if (!Settings.hud) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo) return;

        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.get(0) > 1000L) clicks.remove(0);

        String text = "Haddinibilenler  |  FPS " + Minecraft.getDebugFPS() + "  |  CPS " + clicks.size();
        FontRenderer fr = mc.fontRendererObj;
        int w = fr.getStringWidth(text) + 12;
        Gui.drawRect(4, 4, 4 + w, 18, 0x99000000);
        Gui.drawRect(4, 4, 6, 18, 0xFF22C55E);
        fr.drawStringWithShadow(text, 11, 8, 0xFFFFFFFF);
    }
}
