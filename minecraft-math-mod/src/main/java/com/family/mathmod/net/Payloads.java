package com.family.mathmod.net;

import com.family.mathmod.MathMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** All network packets of the mod. Hand-written codecs keep the API surface small. */
public final class Payloads {
    private Payloads() {}

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> id(String path) {
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(MathMod.MOD_ID, path));
    }

    // ---- server -> client -------------------------------------------------

    /** Show a question. {@code choices} empty = the player types the answer. */
    public record QuestionPayload(int qid, String prompt, String expr, List<String> choices, int streak)
            implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<QuestionPayload> ID = id("question");
        public static final StreamCodec<RegistryFriendlyByteBuf, QuestionPayload> CODEC = StreamCodec.ofMember(
                (v, buf) -> {
                    buf.writeVarInt(v.qid);
                    buf.writeUtf(v.prompt);
                    buf.writeUtf(v.expr);
                    buf.writeVarInt(v.choices.size());
                    for (String c : v.choices) buf.writeUtf(c);
                    buf.writeVarInt(v.streak);
                },
                buf -> {
                    int qid = buf.readVarInt();
                    String prompt = buf.readUtf();
                    String expr = buf.readUtf();
                    int n = buf.readVarInt();
                    List<String> choices = new ArrayList<>();
                    for (int i = 0; i < n; i++) choices.add(buf.readUtf());
                    return new QuestionPayload(qid, prompt, expr, choices, buf.readVarInt());
                });

        @Override public Type<? extends CustomPacketPayload> type() { return ID; }
    }

    /** Offer three prizes; each entry is "namespace:item|count". */
    public record RewardPayload(int streak, List<String> entries) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<RewardPayload> ID = id("reward");
        public static final StreamCodec<RegistryFriendlyByteBuf, RewardPayload> CODEC = StreamCodec.ofMember(
                (v, buf) -> {
                    buf.writeVarInt(v.streak);
                    buf.writeVarInt(v.entries.size());
                    for (String e : v.entries) buf.writeUtf(e);
                },
                buf -> {
                    int streak = buf.readVarInt();
                    int n = buf.readVarInt();
                    List<String> entries = new ArrayList<>();
                    for (int i = 0; i < n; i++) entries.add(buf.readUtf());
                    return new RewardPayload(streak, entries);
                });

        @Override public Type<? extends CustomPacketPayload> type() { return ID; }
    }

    // ---- client -> server -------------------------------------------------

    /** The topics the player picked (topic ids). */
    public record TopicsPayload(List<String> topics) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<TopicsPayload> ID = id("topics");
        public static final StreamCodec<RegistryFriendlyByteBuf, TopicsPayload> CODEC = StreamCodec.ofMember(
                (v, buf) -> {
                    buf.writeVarInt(v.topics.size());
                    for (String t : v.topics) buf.writeUtf(t);
                },
                buf -> {
                    int n = buf.readVarInt();
                    List<String> topics = new ArrayList<>();
                    for (int i = 0; i < n; i++) topics.add(buf.readUtf());
                    return new TopicsPayload(topics);
                });

        @Override public Type<? extends CustomPacketPayload> type() { return ID; }
    }

    /** The answer, or {@code skipped} if the screen was closed without answering. */
    public record AnswerPayload(int qid, String answer, boolean skipped) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<AnswerPayload> ID = id("answer");
        public static final StreamCodec<RegistryFriendlyByteBuf, AnswerPayload> CODEC = StreamCodec.ofMember(
                (v, buf) -> {
                    buf.writeVarInt(v.qid);
                    buf.writeUtf(v.answer);
                    buf.writeBoolean(v.skipped);
                },
                buf -> new AnswerPayload(buf.readVarInt(), buf.readUtf(), buf.readBoolean()));

        @Override public Type<? extends CustomPacketPayload> type() { return ID; }
    }

    /** Which of the three prizes was taken (0..2), or -1 if none. */
    public record ChoosePayload(int index) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<ChoosePayload> ID = id("choose");
        public static final StreamCodec<RegistryFriendlyByteBuf, ChoosePayload> CODEC = StreamCodec.ofMember(
                (v, buf) -> buf.writeVarInt(v.index + 1),
                buf -> new ChoosePayload(buf.readVarInt() - 1));

        @Override public Type<? extends CustomPacketPayload> type() { return ID; }
    }
}
