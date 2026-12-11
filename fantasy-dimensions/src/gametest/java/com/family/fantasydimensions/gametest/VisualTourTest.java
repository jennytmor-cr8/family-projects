package com.family.fantasydimensions.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Flies through the Sky Realm and takes screenshots of every region, so the world generation can be
 * checked by eye. Screenshots land in run/clientGameTest/screenshots (or the gametest run dir).
 */
public class VisualTourTest implements FabricClientGameTest {
	private static final String[] REGIONS = {
		"heartland", "glimmerwood", "crystal_isles", "ruined_expanse", "cascade_isles", "dragon_peaks",
		"shadow_wilds", "frost_isles", "ember_isles", "storm_spires"
	};

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("tour")) {
			return;
		}
		String only = System.getenv("FD_TOUR");
		context.runOnClient(client -> client.options.renderDistance().set(10));
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			sp.getServer().runCommand("gamemode spectator @a");
			sp.getServer().runCommand("time set 6000");
			sp.getServer().runCommand("gamerule advance_time false");
			context.getInput().holdKey(org.lwjgl.glfw.GLFW.GLFW_KEY_F1);
			context.getInput().releaseKey(org.lwjgl.glfw.GLFW.GLFW_KEY_F1);
			for (String region : REGIONS) {
				if (only != null && !only.isEmpty() && !only.contains(region)) continue;
				sp.getServer().runCommand("execute as @a run fdrealm region " + region);
				context.waitTicks(5);
				sp.getConnection().waitForChunksRender();
				context.waitTicks(40);
				context.takeScreenshot("tour_" + region);
			}
		}
	}
}
