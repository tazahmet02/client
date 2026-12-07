package com.haddinibilenler.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;

/**
 * Ekrandaki tum gostergeler. Her gostergenin yeri en yakin kosesine gore saklanir,
 * boylece pencere boyutu ya da GUI olcegi degisse de yerinde kalir.
 */
public class Hud {

    /** Bir gostergenin ekrandaki yeri: hangi kenara yapisik ve kenardan kac piksel uzakta. */
    public static class Position {
        public boolean right;
        public boolean bottom;
        public int ox;
        public int oy;

        public Position(boolean right, boolean bottom, int ox, int oy) {
            this.right = right;
            this.bottom = bottom;
            this.ox = ox;
            this.oy = oy;
        }

        String encode() {
            return (right ? "R" : "L") + "," + (bottom ? "B" : "T") + "," + ox + "," + oy;
        }

        static Position decode(String s, Position def) {
            try {
                String[] a = s.split(",");
                return new Position("R".equals(a[0].trim()), "B".equals(a[1].trim()),
                        Integer.parseInt(a[2].trim()), Integer.parseInt(a[3].trim()));
            } catch (Exception e) {
                return def;
            }
        }
    }

    public abstract static class Element {
        public final String id;
        public final String name;
        public final Position def;

        Element(String id, String name, Position def) {
            this.id = id;
            this.name = name;
            this.def = def;
        }

        public abstract boolean enabled();

        public abstract int width(Minecraft mc, boolean preview);

        public abstract int height(Minecraft mc, boolean preview);

        public abstract void draw(Minecraft mc, int x, int y, int w, int h, boolean right, boolean preview);
    }

    /** Tek satirlik yazi kutusu olan gostergeler. */
    abstract static class Box extends Element {
        Box(String id, String name, Position def) {
            super(id, name, def);
        }

        abstract String text(Minecraft mc, boolean preview);

        @Override
        public int width(Minecraft mc, boolean preview) {
            return mc.fontRendererObj.getStringWidth(text(mc, preview)) + 12;
        }

        @Override
        public int height(Minecraft mc, boolean preview) {
            return 14;
        }

        @Override
        public void draw(Minecraft mc, int x, int y, int w, int h, boolean right, boolean preview) {
            drawBox(mc.fontRendererObj, x, y, text(mc, preview));
        }
    }

    private static class PotionLine {
        final String text;
        final boolean bad;

        PotionLine(String text, boolean bad) {
            this.text = text;
            this.bad = bad;
        }
    }

    private static final Map<String, Position> POS = new HashMap<String, Position>();
    public static final List<Element> ELEMENTS;

    static {
        List<Element> l = new ArrayList<Element>();

        l.add(new Box("fps", "FPS / CPS", new Position(false, false, 4, 4)) {
            public boolean enabled() { return Settings.hud; }
            String text(Minecraft mc, boolean preview) {
                return "Haddinibilenler  |  FPS " + Minecraft.getDebugFPS() + "  |  CPS " + ClientEvents.cps();
            }
        });

        l.add(new Box("combo", "Combo", new Position(false, false, 4, 22)) {
            public boolean enabled() { return Settings.combo; }
            String text(Minecraft mc, boolean preview) {
                return "Combo: " + ClientEvents.combo;
            }
        });

        l.add(new Box("ping", "Ping", new Position(false, false, 4, 40)) {
            public boolean enabled() { return Settings.ping; }
            String text(Minecraft mc, boolean preview) {
                return "Ping: " + ClientEvents.ping(mc) + " ms";
            }
        });

        l.add(new Box("coords", "Koordinat", new Position(false, false, 4, 58)) {
            public boolean enabled() { return Settings.coords; }
            String text(Minecraft mc, boolean preview) {
                if (mc.thePlayer == null) return "XYZ  0  64  0  |  Güney (+Z)";
                return coordsText(mc.thePlayer);
            }
        });

        l.add(new Box("sprint", "Otomatik koşma", new Position(false, false, 4, 76)) {
            public boolean enabled() { return Settings.toggleSprint; }
            String text(Minecraft mc, boolean preview) {
                return "Otomatik koşma: AÇIK";
            }
        });

        l.add(new Element("potions", "İksir efektleri", new Position(true, false, 4, 4)) {
            public boolean enabled() { return Settings.potionHud; }

            public int width(Minecraft mc, boolean preview) {
                FontRenderer fr = mc.fontRendererObj;
                int w = 0;
                for (PotionLine pl : potionLines(mc, preview)) w = Math.max(w, fr.getStringWidth(pl.text) + 12);
                return w;
            }

            public int height(Minecraft mc, boolean preview) {
                int n = potionLines(mc, preview).size();
                return n == 0 ? 0 : n * 16 - 2;
            }

            public void draw(Minecraft mc, int x, int y, int w, int h, boolean right, boolean preview) {
                FontRenderer fr = mc.fontRendererObj;
                int yy = y;
                for (PotionLine pl : potionLines(mc, preview)) {
                    int bw = fr.getStringWidth(pl.text) + 12;
                    int bx = right ? x + w - bw : x;
                    Gui.drawRect(bx, yy, bx + bw, yy + 14, 0x99000000);
                    Gui.drawRect(bx + bw - 2, yy, bx + bw, yy + 14, pl.bad ? 0xFFEF4444 : 0xFF22C55E);
                    fr.drawStringWithShadow(pl.text, bx + 5, yy + 4, 0xFFFFFFFF);
                    yy += 16;
                }
            }
        });

        l.add(new Element("armor", "Zırh göstergesi", new Position(false, false, 4, 100)) {
            public boolean enabled() { return Settings.armorHud; }

            public int width(Minecraft mc, boolean preview) {
                ItemStack[] items = armorStacks(mc, preview);
                if (items.length == 0) return 0;
                FontRenderer fr = mc.fontRendererObj;
                int w = 0;
                for (ItemStack s : items) w = Math.max(w, fr.getStringWidth(String.valueOf(s.getMaxDamage() - s.getItemDamage())));
                return 22 + w;
            }

            public int height(Minecraft mc, boolean preview) {
                int n = armorStacks(mc, preview).length;
                return n == 0 ? 0 : n * 18 - 2;
            }

            public void draw(Minecraft mc, int x, int y, int w, int h, boolean right, boolean preview) {
                drawArmor(mc, mc.fontRendererObj, x, y, armorStacks(mc, preview));
            }
        });

        l.add(new Element("keys", "Tuş göstergesi", new Position(true, true, 4, 4)) {
            public boolean enabled() { return Settings.keystrokes; }
            public int width(Minecraft mc, boolean preview) { return 70; }
            public int height(Minecraft mc, boolean preview) { return 66; }
            public void draw(Minecraft mc, int x, int y, int w, int h, boolean right, boolean preview) {
                drawKeystrokes(mc, mc.fontRendererObj, x, y, preview);
            }
        });

        ELEMENTS = Collections.unmodifiableList(l);
    }

    // ---------------- Konum islemleri ----------------

    public static Position position(Element e) {
        Position p = POS.get(e.id);
        return p != null ? p : e.def;
    }

    /** {x, y, genislik, yukseklik} dondurur (ekran icinde kalacak sekilde). */
    public static int[] bounds(Element e, Minecraft mc, int sw, int sh, boolean preview) {
        int w = e.width(mc, preview);
        int h = e.height(mc, preview);
        Position p = position(e);
        int x = p.right ? sw - w - p.ox : p.ox;
        int y = p.bottom ? sh - h - p.oy : p.oy;
        x = Math.max(0, Math.min(x, Math.max(0, sw - w)));
        y = Math.max(0, Math.min(y, Math.max(0, sh - h)));
        return new int[] {x, y, w, h};
    }

    /** Surukleme sirasinda: mutlak konumu en yakin kenara gore kaydeder. */
    public static void setAbsolute(Element e, int x, int y, int w, int h, int sw, int sh) {
        boolean right = x + w / 2 > sw / 2;
        boolean bottom = y + h / 2 > sh / 2;
        int ox = right ? sw - w - x : x;
        int oy = bottom ? sh - h - y : y;
        POS.put(e.id, new Position(right, bottom, Math.max(0, ox), Math.max(0, oy)));
    }

    public static void reset() {
        POS.clear();
    }

    public static void load(Properties p) {
        POS.clear();
        for (Element e : ELEMENTS) {
            String v = p.getProperty("pos." + e.id);
            if (v != null) POS.put(e.id, Position.decode(v, e.def));
        }
    }

    public static void save(Properties p) {
        for (Map.Entry<String, Position> en : POS.entrySet()) {
            p.setProperty("pos." + en.getKey(), en.getValue().encode());
        }
    }

    // ---------------- Cizim ----------------

    public static void render(Minecraft mc, int sw, int sh) {
        for (Element e : ELEMENTS) {
            if (!e.enabled()) continue;
            int[] b = bounds(e, mc, sw, sh, false);
            if (b[2] <= 0 || b[3] <= 0) continue;
            e.draw(mc, b[0], b[1], b[2], b[3], position(e).right, false);
        }
        GlStateManager.enableTexture2D();
    }

    static void drawBox(FontRenderer fr, int x, int y, String text) {
        int w = fr.getStringWidth(text) + 12;
        Gui.drawRect(x, y, x + w, y + 14, 0x99000000);
        Gui.drawRect(x, y, x + 2, y + 14, 0xFF22C55E);
        fr.drawStringWithShadow(text, x + 7, y + 4, 0xFFFFFFFF);
    }

    static String coordsText(EntityPlayer p) {
        int x = MathHelper.floor_double(p.posX);
        int y = MathHelper.floor_double(p.posY);
        int z = MathHelper.floor_double(p.posZ);
        int dir = MathHelper.floor_double((double) (p.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        String[] names = {"Güney (+Z)", "Batı (-X)", "Kuzey (-Z)", "Doğu (+X)"};
        return "XYZ  " + x + "  " + y + "  " + z + "  |  " + names[dir];
    }

    private static String roman(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 0 && n < r.length ? r[n] : String.valueOf(n);
    }

    private static List<PotionLine> potionLines(Minecraft mc, boolean preview) {
        List<PotionLine> out = new ArrayList<PotionLine>();
        if (mc.thePlayer != null) {
            for (Object o : mc.thePlayer.getActivePotionEffects()) {
                PotionEffect eff = (PotionEffect) o;
                Potion pot = Potion.potionTypes[eff.getPotionID()];
                if (pot == null) continue;
                String name = I18n.format(eff.getEffectName(), new Object[0]);
                if (eff.getAmplifier() > 0) name = name + " " + roman(eff.getAmplifier() + 1);
                out.add(new PotionLine(name + "  " + Potion.getDurationString(eff), pot.isBadEffect()));
            }
        }
        if (out.isEmpty() && preview) {
            out.add(new PotionLine("Hız II  1:30", false));
            out.add(new PotionLine("Zehir  0:12", true));
        }
        return out;
    }

    /** Elindeki esya ve zirhlardan dayanikliligi olanlar. */
    private static ItemStack[] armorStacks(Minecraft mc, boolean preview) {
        List<ItemStack> list = new ArrayList<ItemStack>();
        if (mc.thePlayer != null) {
            ItemStack held = mc.thePlayer.getHeldItem();
            if (held != null && held.isItemStackDamageable()) list.add(held);
            for (int i = 3; i >= 0; i--) {
                ItemStack s = mc.thePlayer.inventory.armorInventory[i];
                if (s != null && s.isItemStackDamageable()) list.add(s);
            }
        }
        if (list.isEmpty() && preview) {
            ItemStack sword = new ItemStack(Items.diamond_sword);
            ItemStack helmet = new ItemStack(Items.diamond_helmet);
            ItemStack chest = new ItemStack(Items.diamond_chestplate);
            ItemStack legs = new ItemStack(Items.diamond_leggings);
            ItemStack boots = new ItemStack(Items.diamond_boots);
            sword.setItemDamage(200);
            helmet.setItemDamage(60);
            chest.setItemDamage(300);
            legs.setItemDamage(150);
            boots.setItemDamage(40);
            list.add(sword);
            list.add(helmet);
            list.add(chest);
            list.add(legs);
            list.add(boots);
        }
        return list.toArray(new ItemStack[list.size()]);
    }

    private static void drawArmor(Minecraft mc, FontRenderer fr, int x, int y, ItemStack[] items) {
        // 1. gecis: esya ikonlari
        GlStateManager.pushMatrix();
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < items.length; i++) {
            mc.getRenderItem().renderItemAndEffectIntoGUI(items[i], x, y + i * 18);
            mc.getRenderItem().renderItemOverlays(fr, items[i], x, y + i * 18);
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();

        // 2. gecis: kalan dayaniklilik yazisi
        for (int i = 0; i < items.length; i++) {
            ItemStack s = items[i];
            int left = s.getMaxDamage() - s.getItemDamage();
            float ratio = left / (float) s.getMaxDamage();
            int color = ratio > 0.5F ? 0xFF4ADE80 : (ratio > 0.2F ? 0xFFFACC15 : 0xFFEF4444);
            fr.drawStringWithShadow(String.valueOf(left), x + 20, y + i * 18 + 5, color);
        }
    }

    private static void keyBox(FontRenderer fr, int x, int y, int w, int h, String label, boolean down) {
        Gui.drawRect(x, y, x + w, y + h, down ? 0xCC22C55E : 0x99000000);
        Theme.border(x, y, w, h, down ? 0xFF4ADE80 : 0xFF26382C);
        fr.drawStringWithShadow(label, x + (w - fr.getStringWidth(label)) / 2.0F, y + (h - 8) / 2.0F, 0xFFFFFFFF);
    }

    private static void drawKeystrokes(Minecraft mc, FontRenderer fr, int x, int y, boolean preview) {
        GameSettings gs = mc.gameSettings;
        keyBox(fr, x + 24, y, 22, 22, "W", !preview && gs.keyBindForward.isKeyDown());
        keyBox(fr, x, y + 24, 22, 22, "A", !preview && gs.keyBindLeft.isKeyDown());
        keyBox(fr, x + 24, y + 24, 22, 22, "S", !preview && gs.keyBindBack.isKeyDown());
        keyBox(fr, x + 48, y + 24, 22, 22, "D", !preview && gs.keyBindRight.isKeyDown());
        keyBox(fr, x, y + 48, 34, 18, "LMB", !preview && gs.keyBindAttack.isKeyDown());
        keyBox(fr, x + 36, y + 48, 34, 18, "RMB", !preview && gs.keyBindUseItem.isKeyDown());
    }
}
