package com.family.mathmod.client;

import com.family.mathmod.net.Payloads.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;

/** Client side: shows the screens and sends the player's choices to the server. */
public class MathModClient implements ClientModInitializer {
    private static boolean needSync = false;
    private static boolean needOpenTopics = false;
    private static KeyBinding topicsKey;

    @Override
    public void onInitializeClient() {
        topicsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mathmod.topics", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.mathmod"));

        ClientPlayNetworking.registerGlobalReceiver(QuestionPayload.ID,
                (payload, ctx) -> ctx.client().setScreen(new QuestionScreen(payload)));
        ClientPlayNetworking.registerGlobalReceiver(RewardPayload.ID,
                (payload, ctx) -> ctx.client().setScreen(new RewardScreen(payload)));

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
            if (needOpenTopics && client.currentScreen == null) {
                needOpenTopics = false;
                client.setScreen(new TopicScreen());
            }
            while (topicsKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new TopicScreen());
            }
        });
    }

    static void sendTopics() {
        ClientPlayNetworking.send(new TopicsPayload(new ArrayList<>(ClientTopics.get())));
    }
}
