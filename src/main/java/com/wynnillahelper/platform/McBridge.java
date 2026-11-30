package com.wynnillahelper.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

/**
 * Every direct Minecraft call in the mod lives here, so a Minecraft update only needs this file
 * (and the mixin) checked.
 */
public final class McBridge {
    private McBridge() {}

    public static boolean inGame() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.level != null;
    }

    public static int scaledWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    public static int scaledHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    public static double guiScale() {
        return Minecraft.getInstance().getWindow().getGuiScale();
    }

    /** True when some enabled resource pack provides the given namespace. */
    public static boolean hasResourceNamespace(String namespace) {
        return Minecraft.getInstance().getResourceManager().getNamespaces().contains(namespace);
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
