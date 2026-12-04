package com.family.mathmod.client;

import com.family.mathmod.net.Payloads.AnswerPayload;
import com.family.mathmod.net.Payloads.QuestionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Shows one question. Either four answer buttons or a text box (typed answers).
 * Closing the screen (Esc or the skip button) just skips the question: nothing happens.
 */
class QuestionScreen extends Screen {
    private final QuestionPayload q;
    private boolean answered = false;
    private TextFieldWidget field;
    private int contentBottom;

    QuestionScreen(QuestionPayload q) {
        super(Text.literal("שאלה"));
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
                addDrawableChild(ButtonWidget.builder(Text.literal(c), b -> submit(c))
                        .dimensions(bx, by, 100, 20).build());
            }
            contentBottom = y + ((ch.size() + 1) / 2) * 26;
        } else {
            field = new TextFieldWidget(textRenderer, cx - 60, y, 120, 20, Text.empty());
            field.setMaxLength(12);
            field.setTextPredicate(s -> s.matches("[0-9.,/%]*")); // digits and . , / %
            addDrawableChild(field);
            setInitialFocus(field);
            addDrawableChild(ButtonWidget.builder(Text.literal("בדיקה"), b -> submit(field.getText()))
                    .dimensions(cx - 40, y + 26, 80, 20).build());
            contentBottom = y + 52;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("דלג"), b -> close())
                .dimensions(cx - 30, contentBottom + 6, 60, 16).build());
    }

    private void submit(String text) {
        if (text == null || text.isBlank()) return;
        answered = true;
        ClientPlayNetworking.send(new AnswerPayload(q.qid(), text, false));
        close();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (field != null && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
            submit(field.getText());
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() {
        if (!answered) {
            answered = true;
            ClientPlayNetworking.send(new AnswerPayload(q.qid(), "", true));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = width / 2;
        int y = height / 2 - 70;
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("רצף תשובות נכונות: " + q.streak()),
                cx, y - 18, 0xFFD27F);
        // Hebrew prompt (wrapped, right-to-left handled by the game's Hebrew language)
        for (OrderedText line : textRenderer.wrapLines(Text.literal(q.prompt()), Math.min(width - 40, 300))) {
            context.drawCenteredTextWithShadow(textRenderer, line, cx, y, 0xFFFFFF);
            y += 12;
        }
        // The math expression is always drawn left-to-right, twice as big
        if (!q.expr().isEmpty()) {
            OrderedText expr = OrderedText.styledForwardsVisitedString(q.expr(), Style.EMPTY);
            context.getMatrices().push();
            context.getMatrices().translate(cx, y + 8, 0);
            context.getMatrices().scale(2f, 2f, 1f);
            context.drawCenteredTextWithShadow(textRenderer, expr, 0, 0, 0xFFFF55);
            context.getMatrices().pop();
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
