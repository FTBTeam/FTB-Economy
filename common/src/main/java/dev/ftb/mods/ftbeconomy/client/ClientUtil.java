package dev.ftb.mods.ftbeconomy.client;

import dev.ftb.mods.ftbeconomy.client.gui.SyncListeningScreen;
import net.minecraft.client.Minecraft;

public class ClientUtil {
    public static void refreshGuiIfOpen() {
        if (Minecraft.getInstance().screen instanceof SyncListeningScreen s) {
            s.onDataSynced();
        }
    }
}
