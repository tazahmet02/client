package com.haddinibilenler.client;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class Textures {
    public static final String[] BUILTIN_CAPES = {"neon", "gece", "altin", "kirmizi", "yesil", "siyah", "beyaz", "cizgili"};
    public static File baseDir;
    public static File skinsDir;
    public static File capesDir;

    private static final Map<String, ResourceLocation> cache = new HashMap<String, ResourceLocation>();
    private static final Set<String> failed = new HashSet<String>();

    public static void init(File base) {
        baseDir = base;
        skinsDir = new File(base, "skins");
        capesDir = new File(base, "capes");
        skinsDir.mkdirs();
        capesDir.mkdirs();
    }

    public static void clear() {
        cache.clear();
        failed.clear();
    }

    public static boolean isSlim(String id) {
        return id != null && id.toLowerCase().endsWith("_slim");
    }

    public static String label(String id) {
        return "default".equals(id) ? "Varsayılan" : id;
    }

    public static List<String> listCapes() {
        List<String> l = new ArrayList<String>();
        l.add("default");
        for (String s : BUILTIN_CAPES) l.add(s);
        l.addAll(pngNames(capesDir));
        return l;
    }

    public static List<String> listSkins() {
        List<String> l = new ArrayList<String>();
        l.add("default");
        l.addAll(pngNames(skinsDir));
        return l;
    }

    private static List<String> pngNames(File dir) {
        List<String> l = new ArrayList<String>();
        File[] files = dir == null ? null : dir.listFiles();
        if (files != null) {
            for (File f : files) {
                String n = f.getName();
                if (n.toLowerCase().endsWith(".png")) l.add(n.substring(0, n.length() - 4));
            }
        }
        Collections.sort(l);
        return l;
    }

    public static ResourceLocation skin(String id) {
        if (id == null || "default".equals(id)) return null;
        return dynamic("skin", id, new File(skinsDir, id + ".png"));
    }

    public static ResourceLocation cape(String id) {
        if (id == null || "default".equals(id)) return null;
        for (String b : BUILTIN_CAPES) {
            if (b.equals(id)) return new ResourceLocation(HaddinibilenlerClient.MODID, "textures/capes/" + id + ".png");
        }
        return dynamic("cape", id, new File(capesDir, id + ".png"));
    }

    private static ResourceLocation dynamic(String kind, String id, File f) {
        String key = kind + ":" + id;
        ResourceLocation r = cache.get(key);
        if (r != null) return r;
        if (failed.contains(key)) return null;
        try {
            BufferedImage img = ImageIO.read(f);
            if (img == null) throw new IOException("Görsel okunamadı");
            if ("skin".equals(kind)) img = new ImageBufferDownload().parseUserSkin(img);
            r = Minecraft.getMinecraft().getTextureManager()
                    .getDynamicTextureLocation("hbclient_" + kind, new DynamicTexture(img));
            cache.put(key, r);
            return r;
        } catch (Exception ex) {
            failed.add(key);
            return null;
        }
    }
}
