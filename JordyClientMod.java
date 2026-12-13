package com.jordynz.jordyclient;

import com.jordynz.jordyclient.command.JordyCommands;
import com.jordynz.jordyclient.config.JordyConfig;
import com.jordynz.jordyclient.features.AuctionTracker;
import com.jordynz.jordyclient.features.PaymentTracker;
import com.jordynz.jordyclient.features.TimerManager;
import com.jordynz.jordyclient.gui.JordyHudOverlay;
import com.jordynz.jordyclient.gui.JordyScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class JordyClientMod implements ClientModInitializer {
    public static final String MOD_ID = "jordyclient";
    private static KeyMapping openMenuKey;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitializeClient() {
        JordyConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.jordyclient.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));

        // Listen to all incoming DonutSMP chat & overlay messages
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            String cleanText = stripFormatting(message.getString());
            PaymentTracker.onChatMessage(cleanText);
            AuctionTracker.onChatMessage(cleanText);
            return true;
        });

        // Register HUD Layer
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                id("hud_overlay"),
                JordyHudOverlay::render
        );

        // Client Tick Loop (Timers + Keybind)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            TimerManager.tick();
            PaymentTracker.tick();

            while (openMenuKey.consumeClick()) {
                if (getCurrentScreen(client) == null) {
                    client.setScreen(new JordyScreen(null));
                }
            }
        });

        // Client Commands (/jordy)
        ClientCommandRegistrationCallback.EVENT.register(JordyCommands::register);
    }

    private static net.minecraft.client.gui.screens.Screen getCurrentScreen(net.minecraft.client.Minecraft client) {
        try {
            return (net.minecraft.client.gui.screens.Screen) client.getClass().getMethod("screen").invoke(client);
        } catch (Exception ignored) {
            try {
                return (net.minecraft.client.gui.screens.Screen) client.getClass().getMethod("getScreen").invoke(client);
            } catch (Exception e) {
                return null;
            }
        }
    }

    public static String stripFormatting(String input) {
        return input == null ? "" : input.replaceAll("§[0-9a-fk-orA-FK-ORxX]", "").trim();
    }
}
