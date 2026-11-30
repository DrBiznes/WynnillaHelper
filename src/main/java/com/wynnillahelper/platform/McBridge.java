package com.wynnillahelper.platform;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;

/**
 * Every direct Minecraft call in the mod lives here, so a Minecraft update only needs this file
 * checked.
 */
public final class McBridge {
    private McBridge() {}

    public static boolean inGame() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.level != null;
    }

    /**
     * True when the player is not looking through their own eyes in normal play: either put in
     * spectator mode or with the camera attached to another entity. Older Wynncraft cutscenes
     * work this way and are not picked up by Wynntils' own cutscene detection.
     */
    public static boolean cameraDetached() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        return mc.player.isSpectator() || mc.getCameraEntity() != mc.player;
    }

    public static int scaledWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    public static int scaledHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    /** True when some enabled resource pack provides the given namespace. */
    public static boolean hasResourceNamespace(String namespace) {
        return Minecraft.getInstance().getResourceManager().getNamespaces().contains(namespace);
    }

    /**
     * One string per enabled resource pack, holding its id, title and description, for matching
     * packs by name without depending on their exact file name or version.
     */
    public static List<String> enabledPackTexts() {
        List<String> texts = new ArrayList<>();
        for (Pack pack : Minecraft.getInstance().getResourcePackRepository().getSelectedPacks()) {
            texts.add(pack.getId() + "\n" + pack.getTitle().getString() + "\n" + pack.getDescription().getString());
        }
        return texts;
    }

    /** True while resources are being (re)loaded and the loading screen is up. */
    public static boolean reloadingResources() {
        return Minecraft.getInstance().getOverlay() != null;
    }

    public static void toast(String title, String message) {
        Minecraft mc = Minecraft.getInstance();
        SystemToast.add(
                mc.getToastManager(),
                SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                Component.literal(title),
                Component.literal(message));
    }
}
