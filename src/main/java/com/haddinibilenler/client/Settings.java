package com.haddinibilenler.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.Properties;

public class Settings {
    // Eski ozellikler
    public static boolean fullbright = true;
    public static boolean oldAnimations = true;
    public static boolean hud = true;
    public static boolean hub = true;
    // Yeni ozellikler
    public static boolean keystrokes = true;
    public static boolean armorHud = true;
    public static boolean coords = false;
    public static boolean potionHud = true;
    public static boolean zoom = true;
    public static boolean toggleSprint = false;
    public static boolean lowFire = true;
    public static boolean combo = true;
    public static boolean ping = true;
    public static boolean oldEating = true;
    public static int swingStyle = 0;

    public static String cape = "default";
    public static String skin = "default";
    public static String lastIp = "";
    private static File file;

    private static boolean bool(Properties p, String key, boolean def) {
        return Boolean.parseBoolean(p.getProperty(key, String.valueOf(def)));
    }

    public static void load(File dir) {
        file = new File(dir, "settings.properties");
        if (!file.exists()) {
            save();
            return;
        }
        FileInputStream in = null;
        try {
            in = new FileInputStream(file);
            Properties p = new Properties();
            p.load(new InputStreamReader(in, "UTF-8"));
            fullbright = bool(p, "fullbright", true);
            oldAnimations = bool(p, "oldAnimations", true);
            hud = bool(p, "hud", true);
            hub = bool(p, "hub", bool(p, "startScreen", true));
            keystrokes = bool(p, "keystrokes", true);
            armorHud = bool(p, "armorHud", true);
            coords = bool(p, "coords", false);
            potionHud = bool(p, "potionHud", true);
            zoom = bool(p, "zoom", true);
            toggleSprint = bool(p, "toggleSprint", false);
            lowFire = bool(p, "lowFire", true);
            combo = bool(p, "combo", true);
            ping = bool(p, "ping", true);
            oldEating = bool(p, "oldEating", true);
            try {
                swingStyle = Integer.parseInt(p.getProperty("swingStyle", "0").trim());
            } catch (NumberFormatException ex) {
                swingStyle = 0;
            }
            Hud.load(p);
            cape = p.getProperty("cape", "default");
            skin = p.getProperty("skin", "default");
            lastIp = p.getProperty("lastIp", "");
        } catch (IOException ex) {
            // varsayilan ayarlarla devam
        } finally {
            if (in != null) try { in.close(); } catch (IOException ignored) {}
        }
    }

    public static void save() {
        if (file == null) return;
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(file);
            Properties p = new Properties();
            p.setProperty("fullbright", String.valueOf(fullbright));
            p.setProperty("oldAnimations", String.valueOf(oldAnimations));
            p.setProperty("hud", String.valueOf(hud));
            p.setProperty("hub", String.valueOf(hub));
            p.setProperty("keystrokes", String.valueOf(keystrokes));
            p.setProperty("armorHud", String.valueOf(armorHud));
            p.setProperty("coords", String.valueOf(coords));
            p.setProperty("potionHud", String.valueOf(potionHud));
            p.setProperty("zoom", String.valueOf(zoom));
            p.setProperty("toggleSprint", String.valueOf(toggleSprint));
            p.setProperty("lowFire", String.valueOf(lowFire));
            p.setProperty("combo", String.valueOf(combo));
            p.setProperty("ping", String.valueOf(ping));
            p.setProperty("oldEating", String.valueOf(oldEating));
            p.setProperty("swingStyle", String.valueOf(swingStyle));
            Hud.save(p);
            p.setProperty("cape", cape);
            p.setProperty("skin", skin);
            p.setProperty("lastIp", lastIp == null ? "" : lastIp);
            p.store(new OutputStreamWriter(out, "UTF-8"), "Haddinibilenler Client");
        } catch (IOException ex) {
            // kaydedilemedi
        } finally {
            if (out != null) try { out.close(); } catch (IOException ignored) {}
        }
    }
}
