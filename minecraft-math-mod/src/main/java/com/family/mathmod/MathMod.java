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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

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

        PayloadTypeRegistry.clientboundPlay().register(QuestionPayload.ID, QuestionPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RewardPayload.ID, RewardPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TopicsPayload.ID, TopicsPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(AnswerPayload.ID, AnswerPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ChoosePayload.ID, ChoosePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TopicsPayload.ID, (p, ctx) -> onTopics(ctx.player(), p));
        ServerPlayNetworking.registerGlobalReceiver(AnswerPayload.ID, (p, ctx) -> onAnswer(ctx.player(), p));
        ServerPlayNetworking.registerGlobalReceiver(ChoosePayload.ID, (p, ctx) -> onChoose(ctx.player(), p));

        ServerTickEvents.END_SERVER_TICK.register(MathMod::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> STATES.remove(handler.getPlayer().getUUID()));

        // No damage while a question / reward screen is open.
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (config.invulnerableWhileOpen && entity instanceof ServerPlayer player) {
                PlayerState s = STATES.get(player.getUUID());
                return s == null || !s.busy();
            }
            return true;
        });

        // /ask (and /mathmod ask) -> get a question right now, for everyone (no cheats needed).
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("ask").executes(ctx -> askNow(ctx.getSource().getPlayerOrException())));
            dispatcher.register(Commands.literal("mathmod").then(Commands.literal("ask")
                    .executes(ctx -> askNow(ctx.getSource().getPlayerOrException()))));
        });
    }

    private static int askNow(ServerPlayer player) {
        PlayerState s = STATES.get(player.getUUID());
        if (s == null || s.topics.isEmpty()) {
            player.sendSystemMessage(Component.literal("קודם בחרו נושאים (מקש K)"), true);
            return 0;
        }
        if (s.busy()) return 0;
        ask(player, s);
        return 1;
    }

    // ------------------------------------------------------------------ timer

    private static void resetTimer(PlayerState s) {
        double minutes = config.minMinutes + RANDOM.nextDouble() * (config.maxMinutes - config.minMinutes);
        s.ticksLeft = (int) Math.max(20, minutes * 60 * 20);
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PlayerState s = STATES.get(player.getUUID());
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

    private static void ask(ServerPlayer player, PlayerState s) {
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

    private static void onTopics(ServerPlayer player, TopicsPayload payload) {
        PlayerState s = STATES.computeIfAbsent(player.getUUID(), k -> new PlayerState());
        s.topics.clear();
        for (String id : payload.topics()) {
            Topic t = Topic.byId(id);
            if (t != null) s.topics.add(t);
        }
        if (s.ticksLeft < 0 && !s.topics.isEmpty()) resetTimer(s);
    }

    private static void onAnswer(ServerPlayer player, AnswerPayload payload) {
        PlayerState s = STATES.get(player.getUUID());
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
                player.sendSystemMessage(Component.literal("התשובה הנכונה: " + q.answer()), true);
            }
        }
    }

    private static void onChoose(ServerPlayer player, ChoosePayload payload) {
        PlayerState s = STATES.get(player.getUUID());
        if (s == null || s.pendingRewards == null) return;
        List<Reward> offer = s.pendingRewards;
        s.pendingRewards = null;
        int i = payload.index();
        if (i < 0 || i >= offer.size()) return;

        Reward reward = offer.get(i);
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(reward.itemId()));
        if (item == Items.AIR) return;
        ItemStack stack = new ItemStack(item, Math.min(reward.count(), item.getDefaultMaxStackSize()));
        player.getInventory().placeItemBackInInventory(stack);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 0.8f, 1.2f);
        player.sendSystemMessage(Component.literal("קיבלת: ").append(stack.getHoverName()), true);
    }
}
