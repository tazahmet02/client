package com.haddinibilenler.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.Properties;

public class Settings {
    public static boolean fullbright = true;
    public static boolean oldAnimations = true;
    public static boolean hud = true;
    public static boolean hub = true;
    public static String cape = "default";
    public static String skin = "default";
    public static String lastIp = "";
    private static File file;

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
            fullbright = Boolean.parseBoolean(p.getProperty("fullbright", "true"));
            oldAnimations = Boolean.parseBoolean(p.getProperty("oldAnimations", "true"));
            hud = Boolean.parseBoolean(p.getProperty("hud", "true"));
            hub = Boolean.parseBoolean(p.getProperty("hub", p.getProperty("startScreen", "true")));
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
