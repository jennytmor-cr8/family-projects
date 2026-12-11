package com.family.fantasydimensions.gametest;

import com.family.fantasydimensions.FantasyDimensions;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

/** The Fantasy Dimensions creative tab exists, is shown, is filled, and can be opened. */
public class CreativeTabTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("creative")) {
			return;
		}
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			sp.getServer().runCommand("gamemode creative @a");
			Tests.waitForWorld(context);
			context.waitTicks(20);
			String report = context.computeOnClient(c -> {
				CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(FantasyDimensions.id("main"));
				StringBuilder sb = new StringBuilder();
				sb.append("registered=").append(tab != null);
				sb.append(" allTabs=").append(CreativeModeTabs.allTabs().size());
				sb.append(" shownTabs=").append(CreativeModeTabs.tabs().size());
				sb.append(" ours shown=").append(tab != null && CreativeModeTabs.tabs().contains(tab));
				c.gui.setScreen(new CreativeModeInventoryScreen(c.player, c.player.connection.enabledFeatures(), true));
				sb.append(" items=").append(tab == null ? -1 : tab.getDisplayItems().size());
				sb.append(" type=").append(tab == null ? "" : tab.getType());
				sb.append(" row/col=").append(tab == null ? "" : tab.row() + "/" + tab.column());
				return sb.toString();
			});
			System.out.println("[FD TEST] creative report: " + report);
			context.waitTicks(10);
			context.takeScreenshot("creative_first_page");
			String page = context.computeOnClient(c -> {
				var screen = (net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen) c.gui.screen();
				CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(FantasyDimensions.id("main"));
				int p = screen.getPage(tab);
				screen.switchToPage(p);
				screen.setSelectedTab(tab);
				return "pages=" + screen.getPageCount() + " ours on page " + (p + 1) + " selected=" + (screen.getSelectedTab() == tab);
			});
			System.out.println("[FD TEST] creative report: " + page);
			if (!page.contains("selected=true") || !report.contains("items=2")) {
				throw new AssertionError("FAILED: Fantasy Dimensions creative tab (" + report + " / " + page + ")");
			}
			System.out.println("[FD TEST] ok: the Fantasy Dimensions creative tab opens with its items");
			context.waitTicks(10);
			context.takeScreenshot("creative_our_tab");
		}
	}
}
