package com.haddinibilenler.client;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class ClientEvents {

    // ---- Gostergelerin okudugu degerler ----
    public static int combo;
    private static final List<Long> CLICKS = new ArrayList<Long>();

    /** Son 1 saniyedeki sol tik sayisi. */
    public static int cps() {
        long now = System.currentTimeMillis();
        while (!CLICKS.isEmpty() && now - CLICKS.get(0) > 1000L) CLICKS.remove(0);
        return CLICKS.size();
    }

    /** Sunucuya gecikme (ms). */
    public static int ping(Minecraft mc) {
        if (mc.thePlayer == null || mc.getNetHandler() == null) return 0;
        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        return info == null ? 0 : info.getResponseTime();
    }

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

    private boolean zooming;
    private float savedFov;
    private boolean savedSmooth;
    private boolean forcedSprint;

    private EntityLivingBase comboTarget;
    private int prevTargetHurt;
    private int prevPlayerHurt;
    private long attackTime;
    private long lastHit;

    // ---------- Tick: menu tusu, parlaklik, zoom, kosma, combo ----------
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();

        if (!swapped && mc.entityRenderer != null) swapItemRenderer(mc);

        if (HaddinibilenlerClient.MENU_KEY.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(new ModulesScreen(null));
        }
        if (HaddinibilenlerClient.SPRINT_KEY.isPressed() && mc.currentScreen == null) {
            Settings.toggleSprint = !Settings.toggleSprint;
            Settings.save();
        }
        handleZoom(mc);
        handleSprint(mc);
        handleCombo(mc);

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

    // ---------- Zoom (tusa basili tutunca) ----------
    private void handleZoom(Minecraft mc) {
        GameSettings gs = mc.gameSettings;
        boolean want = Settings.zoom && mc.thePlayer != null && mc.currentScreen == null
                && HaddinibilenlerClient.ZOOM_KEY.isKeyDown();
        if (want && !zooming) {
            zooming = true;
            savedFov = gs.fovSetting;
            savedSmooth = gs.smoothCamera;
            gs.fovSetting = 30.0F;
            gs.smoothCamera = true;
        } else if (!want && zooming) {
            zooming = false;
            gs.fovSetting = savedFov;
            gs.smoothCamera = savedSmooth;
        }
    }

    // ---------- Otomatik kosma ----------
    private void handleSprint(Minecraft mc) {
        GameSettings gs = mc.gameSettings;
        int code = gs.keyBindSprint.getKeyCode();
        boolean want = Settings.toggleSprint && mc.thePlayer != null && mc.currentScreen == null
                && gs.keyBindForward.isKeyDown() && !mc.thePlayer.isSneaking();
        if (want) {
            KeyBinding.setKeyBindState(code, true);
            forcedSprint = true;
        } else if (forcedSprint) {
            KeyBinding.setKeyBindState(code, false);
            forcedSprint = false;
        }
    }

    // ---------- Combo: art arda vuruslar, hasar alinca sifirlanir ----------
    private void handleCombo(Minecraft mc) {
        EntityPlayerSP p = mc.thePlayer;
        if (p == null) {
            combo = 0;
            comboTarget = null;
            return;
        }
        long now = System.currentTimeMillis();
        if (comboTarget != null) {
            int ht = comboTarget.hurtTime;
            if (ht > prevTargetHurt && now - attackTime < 700L) {
                combo++;
                lastHit = now;
            }
            prevTargetHurt = ht;
            if (comboTarget.isDead || now - attackTime > 1500L) comboTarget = null;
        }
        if (p.hurtTime > prevPlayerHurt) combo = 0;
        prevPlayerHurt = p.hurtTime;
        if (combo > 0 && now - lastHit > 4000L) combo = 0;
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

    // ---------- Sol tik: CPS sayaci ve combo hedefi ----------
    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (e.button != 0 || !e.buttonstate) return;
        long now = System.currentTimeMillis();
        CLICKS.add(now);

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen == null && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY
                && mc.objectMouseOver.entityHit instanceof EntityLivingBase) {
            comboTarget = (EntityLivingBase) mc.objectMouseOver.entityHit;
            prevTargetHurt = comboTarget.hurtTime;
            attackTime = now;
        }
    }

    // ---------- Ekran gostergeleri ----------
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo || mc.thePlayer == null) return;
        if (mc.currentScreen instanceof HudEditorScreen) return; // duzenleme ekraninin kendi onizlemesi var
        ScaledResolution sr = new ScaledResolution(mc);
        Hud.render(mc, sr.getScaledWidth(), sr.getScaledHeight());
    }
}
