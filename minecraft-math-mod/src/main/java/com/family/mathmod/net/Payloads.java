package com.family.mathmod.net;

import com.family.mathmod.MathMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/** All network packets of the mod. Hand-written codecs keep the API surface small. */
public final class Payloads {
    private Payloads() {}

    private static <T extends CustomPayload> CustomPayload.Id<T> id(String path) {
        return new CustomPayload.Id<>(Identifier.of(MathMod.MOD_ID, path));
    }

    // ---- server -> client -------------------------------------------------

    /** Show a question. {@code choices} empty = the player types the answer. */
    public record QuestionPayload(int qid, String prompt, String expr, List<String> choices, int streak)
            implements CustomPayload {
        public static final Id<QuestionPayload> ID = id("question");
        public static final PacketCodec<RegistryByteBuf, QuestionPayload> CODEC = PacketCodec.of(
                (v, buf) -> {
                    buf.writeVarInt(v.qid);
                    buf.writeString(v.prompt);
                    buf.writeString(v.expr);
                    buf.writeVarInt(v.choices.size());
                    for (String c : v.choices) buf.writeString(c);
                    buf.writeVarInt(v.streak);
                },
                buf -> {
                    int qid = buf.readVarInt();
                    String prompt = buf.readString();
                    String expr = buf.readString();
                    int n = buf.readVarInt();
                    List<String> choices = new ArrayList<>();
                    for (int i = 0; i < n; i++) choices.add(buf.readString());
                    return new QuestionPayload(qid, prompt, expr, choices, buf.readVarInt());
                });

        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Offer three prizes; each entry is "namespace:item|count". */
    public record RewardPayload(int streak, List<String> entries) implements CustomPayload {
        public static final Id<RewardPayload> ID = id("reward");
        public static final PacketCodec<RegistryByteBuf, RewardPayload> CODEC = PacketCodec.of(
                (v, buf) -> {
                    buf.writeVarInt(v.streak);
                    buf.writeVarInt(v.entries.size());
                    for (String e : v.entries) buf.writeString(e);
                },
                buf -> {
                    int streak = buf.readVarInt();
                    int n = buf.readVarInt();
                    List<String> entries = new ArrayList<>();
                    for (int i = 0; i < n; i++) entries.add(buf.readString());
                    return new RewardPayload(streak, entries);
                });

        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    // ---- client -> server -------------------------------------------------

    /** The topics the player picked (topic ids). */
    public record TopicsPayload(List<String> topics) implements CustomPayload {
        public static final Id<TopicsPayload> ID = id("topics");
        public static final PacketCodec<RegistryByteBuf, TopicsPayload> CODEC = PacketCodec.of(
                (v, buf) -> {
                    buf.writeVarInt(v.topics.size());
                    for (String t : v.topics) buf.writeString(t);
                },
                buf -> {
                    int n = buf.readVarInt();
                    List<String> topics = new ArrayList<>();
                    for (int i = 0; i < n; i++) topics.add(buf.readString());
                    return new TopicsPayload(topics);
                });

        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    /** The answer, or {@code skipped} if the screen was closed without answering. */
    public record AnswerPayload(int qid, String answer, boolean skipped) implements CustomPayload {
        public static final Id<AnswerPayload> ID = id("answer");
        public static final PacketCodec<RegistryByteBuf, AnswerPayload> CODEC = PacketCodec.of(
                (v, buf) -> {
                    buf.writeVarInt(v.qid);
                    buf.writeString(v.answer);
                    buf.writeBoolean(v.skipped);
                },
                buf -> new AnswerPayload(buf.readVarInt(), buf.readString(), buf.readBoolean()));

        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Which of the three prizes was taken (0..2), or -1 if none. */
    public record ChoosePayload(int index) implements CustomPayload {
        public static final Id<ChoosePayload> ID = id("choose");
        public static final PacketCodec<RegistryByteBuf, ChoosePayload> CODEC = PacketCodec.of(
                (v, buf) -> buf.writeVarInt(v.index + 1),
                buf -> new ChoosePayload(buf.readVarInt() - 1));

        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }
}
