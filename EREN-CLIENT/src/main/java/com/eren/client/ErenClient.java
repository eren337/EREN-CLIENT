package com.eren.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public final class ErenClient implements ClientModInitializer {
    private static KeyMapping sendTextKey;
    private static KeyMapping autoGgKey;
    private static KeyMapping toggleAutoTextKey;
    private static KeyMapping toggleAutoGgKey;

    private static boolean autoTextEnabled = false;
    private static boolean autoGgEnabled = false;
    private static int messageIndex = 0;
    private static final String[] MESSAGES = {"سلام!", "GG", "خوش اومدی!"};

    @Override
    public void onInitializeClient() {
        sendTextKey = register("send_text", GLFW.GLFW_KEY_K, "EREN CLIENT");
        autoGgKey = register("send_gg", GLFW.GLFW_KEY_G, "EREN CLIENT");
        toggleAutoTextKey = register("toggle_auto_text", GLFW.GLFW_KEY_UNKNOWN, "EREN CLIENT");
        toggleAutoGgKey = register("toggle_auto_gg", GLFW.GLFW_KEY_UNKNOWN, "EREN CLIENT");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (sendTextKey.consumeClick()) sendNextMessage(client);
            while (autoGgKey.consumeClick()) sendChat(client, "GG");
            while (toggleAutoTextKey.consumeClick()) {
                autoTextEnabled = !autoTextEnabled;
                actionBar(client, "Auto Text: " + (autoTextEnabled ? "ON" : "OFF"));
            }
            while (toggleAutoGgKey.consumeClick()) {
                autoGgEnabled = !autoGgEnabled;
                actionBar(client, "Auto GG: " + (autoGgEnabled ? "ON" : "OFF"));
            }
        });
    }

    private static KeyMapping register(String name, int key, String category) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.erenclient." + name,
                key == GLFW.GLFW_KEY_UNKNOWN ? net.minecraft.client.InputConstants.UNKNOWN :
                        net.minecraft.client.InputConstants.Type.KEYSYM.getOrCreate(key),
                "category.erenclient.main"));
    }

    private static void sendNextMessage(Minecraft client) {
        if (client.player == null || client.getConnection() == null) return;
        sendChat(client, MESSAGES[messageIndex]);
        messageIndex = (messageIndex + 1) % MESSAGES.length;
    }

    private static void sendChat(Minecraft client, String message) {
        if (client.player != null && client.getConnection() != null) {
            client.getConnection().sendChat(message);
        }
    }

    private static void actionBar(Minecraft client, String message) {
        if (client.player != null) client.player.displayClientMessage(Component.literal("[EREN] " + message), true);
    }
}
