package com.haddinibilenler.client;

import java.io.File;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;

@Mod(modid = HaddinibilenlerClient.MODID, name = "Haddinibilenler Client", version = "2.0",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class HaddinibilenlerClient {
    public static final String MODID = "haddinibilenler";

    // Sunucu bilgisi. Port gerekiyorsa ekle, ornek: "haddinibilenler.lav.redstone.tr:4103"
    public static final String SERVER_NAME = "Haddinibilenler Factions";
    public static final String SERVER_IP = "haddinibilenler.lav.redstone.tr";

    public static KeyBinding MENU_KEY;

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        File base = new File(mc.mcDataDir, "config/haddinibilenler");
        base.mkdirs();
        Settings.load(base);
        Textures.init(base);

        MENU_KEY = new KeyBinding("Client menüsü", Keyboard.KEY_RSHIFT, "Haddinibilenler Client");
        ClientRegistry.registerKeyBinding(MENU_KEY);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());

        Display.setTitle("Haddinibilenler Client");
        addServer(mc);
    }

    private void addServer(Minecraft mc) {
        try {
            ServerList list = new ServerList(mc);
            list.loadServerList();
            for (int i = 0; i < list.countServers(); i++) {
                if (SERVER_IP.equalsIgnoreCase(list.getServerData(i).serverIP)) return;
            }
            list.addServerData(new ServerData(SERVER_NAME, SERVER_IP, false));
            list.saveServerList();
        } catch (Throwable t) {
            // sunucu eklenemezse client yine de calisir
        }
    }
}
