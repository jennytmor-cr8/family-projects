package com.family.mathmod.client;

import com.family.mathmod.net.Payloads.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;

/** Client side: shows the screens and sends the player's choices to the server. */
public class MathModClient implements ClientModInitializer {
    private static boolean needSync = false;
    private static boolean needOpenTopics = false;
    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
            net.minecraft.resources.Identifier.fromNamespaceAndPath("mathmod", "main"));
    private static KeyMapping topicsKey;

    @Override
    public void onInitializeClient() {
        topicsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.mathmod.topics", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KEY_CATEGORY));

        ClientPlayNetworking.registerGlobalReceiver(QuestionPayload.ID,
                (payload, ctx) -> ctx.client().gui.setScreen(new QuestionScreen(payload)));
        ClientPlayNetworking.registerGlobalReceiver(RewardPayload.ID,
                (payload, ctx) -> ctx.client().gui.setScreen(new RewardScreen(payload)));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ClientTopics.load();
            if (ClientTopics.isEmpty()) needOpenTopics = true; // first time: ask which topics
            else needSync = true;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            needSync = false;
            needOpenTopics = false;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            if (needSync && ClientPlayNetworking.canSend(TopicsPayload.ID)) {
                needSync = false;
                sendTopics();
            }
            if (needOpenTopics && client.gui.screen() == null) {
                needOpenTopics = false;
                client.gui.setScreen(new TopicScreen());
            }
            while (topicsKey.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new TopicScreen());
            }
        });
    }

    static void sendTopics() {
        ClientPlayNetworking.send(new TopicsPayload(new ArrayList<>(ClientTopics.get())));
    }
}
