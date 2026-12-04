package com.family.mathmod;

import com.family.mathmod.net.Payloads.*;
import com.family.mathmod.question.Question;
import com.family.mathmod.question.QuestionFactory;
import com.family.mathmod.question.Topic;
import com.family.mathmod.reward.Reward;
import com.family.mathmod.reward.Rewards;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Server side: timer, question checking, streaks, rewards and damage immunity.
 * All answers are checked here, so the client cannot cheat by editing screens.
 */
public class MathMod implements ModInitializer {
    public static final String MOD_ID = "mathmod";
    public static MathConfig config = new MathConfig();

    private static final Map<UUID, PlayerState> STATES = new HashMap<>();
    private static final Random RANDOM = new Random();
    /** Safety net: forget a pending screen the client never answered (10 minutes). */
    private static final int PENDING_TIMEOUT_TICKS = 20 * 60 * 10;

    @Override
    public void onInitialize() {
        config = MathConfig.load();

        PayloadTypeRegistry.playS2C().register(QuestionPayload.ID, QuestionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RewardPayload.ID, RewardPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(TopicsPayload.ID, TopicsPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AnswerPayload.ID, AnswerPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ChoosePayload.ID, ChoosePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TopicsPayload.ID, (p, ctx) -> onTopics(ctx.player(), p));
        ServerPlayNetworking.registerGlobalReceiver(AnswerPayload.ID, (p, ctx) -> onAnswer(ctx.player(), p));
        ServerPlayNetworking.registerGlobalReceiver(ChoosePayload.ID, (p, ctx) -> onChoose(ctx.player(), p));

        ServerTickEvents.END_SERVER_TICK.register(MathMod::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> STATES.remove(handler.player.getUuid()));

        // No damage while a question / reward screen is open.
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (config.invulnerableWhileOpen && entity instanceof ServerPlayerEntity player) {
                PlayerState s = STATES.get(player.getUuid());
                return s == null || !s.busy();
            }
            return true;
        });

        // /mathmod ask  -> ask a question right now (needs cheats / op level 2), handy for testing.
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("mathmod")
                        .requires(src -> src.hasPermissionLevel(2))
                        .then(CommandManager.literal("ask").executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            PlayerState s = STATES.get(player.getUuid());
                            if (s == null || s.topics.isEmpty() || s.busy()) return 0;
                            ask(player, s);
                            return 1;
                        }))));
    }

    // ------------------------------------------------------------------ timer

    private static void resetTimer(PlayerState s) {
        double minutes = config.minMinutes + RANDOM.nextDouble() * (config.maxMinutes - config.minMinutes);
        s.ticksLeft = (int) Math.max(20, minutes * 60 * 20);
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            PlayerState s = STATES.get(player.getUuid());
            if (s == null || s.topics.isEmpty()) continue;
            if (s.busy()) {
                if (++s.pendingAge > PENDING_TIMEOUT_TICKS) {
                    s.pendingQuestion = null;
                    s.pendingRewards = null;
                }
                continue;
            }
            if (!player.isAlive()) continue;
            if (--s.ticksLeft <= 0) ask(player, s);
        }
    }

    private static void ask(ServerPlayerEntity player, PlayerState s) {
        List<Topic> topics = s.topicList();
        Topic topic = topics.get(RANDOM.nextInt(topics.size()));
        Question q = QuestionFactory.generate(topic, RANDOM, config.maxGrade);
        s.pendingQuestion = q;
        s.pendingAge = 0;
        s.qid++;
        resetTimer(s); // only counts down again once the screen is resolved
        ServerPlayNetworking.send(player, new QuestionPayload(s.qid, q.prompt(), q.expr(), q.choices(), s.streak));
    }

    // ------------------------------------------------------------------ packets

    private static void onTopics(ServerPlayerEntity player, TopicsPayload payload) {
        PlayerState s = STATES.computeIfAbsent(player.getUuid(), k -> new PlayerState());
        s.topics.clear();
        for (String id : payload.topics()) {
            Topic t = Topic.byId(id);
            if (t != null) s.topics.add(t);
        }
        if (s.ticksLeft < 0 && !s.topics.isEmpty()) resetTimer(s);
    }

    private static void onAnswer(ServerPlayerEntity player, AnswerPayload payload) {
        PlayerState s = STATES.get(player.getUuid());
        if (s == null || s.pendingQuestion == null || payload.qid() != s.qid) return;
        Question q = s.pendingQuestion;
        s.pendingQuestion = null;
        if (payload.skipped()) return; // closing the screen: nothing happens

        if (q.check(payload.answer())) {
            s.streak++;
            List<Reward> offer = Rewards.roll(RANDOM, s.streak);
            s.pendingRewards = offer;
            s.pendingAge = 0;
            List<String> entries = new ArrayList<>();
            for (Reward r : offer) entries.add(r.itemId() + "|" + r.count());
            ServerPlayNetworking.send(player, new RewardPayload(s.streak, entries));
        } else {
            s.streak = 0; // a wrong answer ends the streak; nothing else happens
            if (config.showCorrectAnswerOnMistake) {
                player.sendMessage(Text.literal("התשובה הנכונה: " + q.answer()), true);
            }
        }
    }

    private static void onChoose(ServerPlayerEntity player, ChoosePayload payload) {
        PlayerState s = STATES.get(player.getUuid());
        if (s == null || s.pendingRewards == null) return;
        List<Reward> offer = s.pendingRewards;
        s.pendingRewards = null;
        int i = payload.index();
        if (i < 0 || i >= offer.size()) return;

        Reward reward = offer.get(i);
        Item item = Registries.ITEM.get(Identifier.of(reward.itemId()));
        if (item == Items.AIR) return;
        ItemStack stack = new ItemStack(item, Math.min(reward.count(), item.getMaxCount()));
        player.getInventory().offerOrDrop(stack);
        player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP,
                SoundCategory.PLAYERS, 0.8f, 1.2f);
        player.sendMessage(Text.literal("קיבלת: ").append(stack.getName()), true);
    }
}
