package dev.ftb.mods.ftbeconomy.client.gui;

import net.minecraft.network.chat.Component;

@FunctionalInterface
public interface SyncListeningScreen {
    void onDataSynced();

    default void notifyProblem(Component problem) {
    }
}
