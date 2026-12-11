package com.family.fantasydimensions.client.machine;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.machine.InfuserMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Arcane Infuser screen: a glowing arrow fills as the infusion runs; pips show stored crystal charge. */
public class InfuserScreen extends AbstractContainerScreen<InfuserMenu> {
	private static final Identifier BACKGROUND = FantasyDimensions.id("textures/gui/arcane_infuser.png");

	public InfuserScreen(InfuserMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 166);
		this.inventoryLabelY = 72;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0F, 0F, imageWidth, imageHeight, 256, 256);
		int w = Math.round(menu.progress() * 28);
		if (w > 0) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos + 84, topPos + 33, 176F, 0F, w, 8, 256, 256);
		}
		int pips = Math.min(8, menu.charge());
		for (int i = 0; i < pips; i++) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos + 72 + i * 7, topPos + 52, 176F, 20F, 6, 6, 256, 256);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
		graphics.text(font, title, titleLabelX, titleLabelY, 0xFFF2DDA0, false);
		graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFD8C8F0, false);
	}
}
