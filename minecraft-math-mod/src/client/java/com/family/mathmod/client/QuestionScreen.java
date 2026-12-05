package com.family.mathmod.client;

import com.family.mathmod.net.Payloads.AnswerPayload;
import com.family.mathmod.net.Payloads.QuestionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Shows one question. Either four answer buttons or a text box (typed answers).
 * Closing the screen (Esc or the skip button) just skips the question: nothing happens.
 */
class QuestionScreen extends Screen {
    private final QuestionPayload q;
    private boolean answered = false;
    private EditBox field;
    private int contentBottom;

    QuestionScreen(QuestionPayload q) {
        super(Component.literal("שאלה"));
        this.q = q;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 + 5;
        if (!q.choices().isEmpty()) {
            List<String> ch = q.choices();
            for (int i = 0; i < ch.size(); i++) {
                String c = ch.get(i);
                int bx = cx - 105 + (i % 2) * 110;
                int by = y + (i / 2) * 26;
                addRenderableWidget(Button.builder(Component.literal(c), b -> submit(c))
                        .bounds(bx, by, 100, 20).build());
            }
            contentBottom = y + ((ch.size() + 1) / 2) * 26;
        } else {
            field = new EditBox(font, cx - 60, y, 120, 20, Component.empty());
            field.setMaxLength(12);
            addRenderableWidget(field);
            setInitialFocus(field);
            addRenderableWidget(Button.builder(Component.literal("בדיקה"), b -> submit(field.getValue()))
                    .bounds(cx - 40, y + 26, 80, 20).build());
            contentBottom = y + 52;
        }
        addRenderableWidget(Button.builder(Component.literal("דלג"), b -> onClose())
                .bounds(cx - 30, contentBottom + 6, 60, 16).build());
    }

    private void submit(String text) {
        if (text == null || text.isBlank()) return;
        answered = true;
        ClientPlayNetworking.send(new AnswerPayload(q.qid(), text, false));
        onClose();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (field != null && (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER)) {
            submit(field.getValue());
            return true;
        }
        return super.keyPressed(event);
    }

    /** Only digits and . , / % may be typed. */
    @Override
    public boolean charTyped(CharacterEvent event) {
        if (field != null && "0123456789.,/%".indexOf(event.codepoint()) < 0) return true;
        return super.charTyped(event);
    }

    @Override
    public void removed() {
        if (!answered) {
            answered = true;
            ClientPlayNetworking.send(new AnswerPayload(q.qid(), "", true));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        int cx = width / 2;
        int y = height / 2 - 70;
        context.centeredText(font, Component.literal("רצף תשובות נכונות: " + q.streak()),
                cx, y - 18, 0xFFFFD27F);
        // Hebrew prompt (wrapped, right-to-left handled by the game's Hebrew language)
        for (FormattedCharSequence line : font.split(Component.literal(q.prompt()), Math.min(width - 40, 300))) {
            context.centeredText(font, line, cx, y, 0xFFFFFFFF);
            y += 12;
        }
        // The math expression is always drawn left-to-right, twice as big
        if (!q.expr().isEmpty()) {
            FormattedCharSequence expr = FormattedCharSequence.forward(q.expr(), Style.EMPTY);
            context.pose().pushMatrix();
            context.pose().translate(cx, y + 8);
            context.pose().scale(2f, 2f);
            context.centeredText(font, expr, 0, 0, 0xFFFFFF55);
            context.pose().popMatrix();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
