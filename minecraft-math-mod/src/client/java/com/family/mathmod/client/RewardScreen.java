package com.family.mathmod.client;

import com.family.mathmod.net.Payloads.ChoosePayload;
import com.family.mathmod.net.Payloads.RewardPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Correct answer! Pick one of three prizes. Esc does not close this screen. */
class RewardScreen extends Screen {
    private final RewardPayload payload;
    private final List<ItemStack> stacks = new ArrayList<>();
    private boolean chosen = false;

    RewardScreen(RewardPayload payload) {
        super(Component.literal("תשובה נכונה!"));
        this.payload = payload;
        for (String e : payload.entries()) {
            String[] parts = e.split("\\|");
            var item = BuiltInRegistries.ITEM.getValue(Identifier.parse(parts[0]));
            int count = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            stacks.add(item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item, Math.min(count, item.getDefaultMaxStackSize())));
        }
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 30;
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack s = stacks.get(i);
            int idx = i;
            Component label = s.isEmpty() ? Component.literal("?")
                    : s.getHoverName().copy().append(Component.literal("  x" + s.getCount()));
            addRenderableWidget(Button.builder(label, b -> choose(idx))
                    .bounds(cx - 90, y, 200, 24).build());
            y += 30;
        }
    }

    private void choose(int index) {
        chosen = true;
        ClientPlayNetworking.send(new ChoosePayload(index));
        onClose();
    }

    @Override
    public void removed() {
        if (!chosen) {
            chosen = true;
            ClientPlayNetworking.send(new ChoosePayload(-1)); // disconnect / forced close
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        int cx = width / 2;
        context.centeredText(font, title, cx, height / 2 - 70, 0xFF55FF55);
        context.centeredText(font, Component.literal("רצף תשובות נכונות: " + payload.streak()),
                cx, height / 2 - 56, 0xFFFFD27F);
        context.centeredText(font, Component.literal("בחרו פרס אחד"), cx, height / 2 - 43, 0xFFFFFFFF);
        int y = height / 2 - 30;
        for (ItemStack s : stacks) {
            if (!s.isEmpty()) context.item(s, cx - 90 - 22, y + 4); // icon left of its button
            y += 30;
        }
    }
}
