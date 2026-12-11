package com.family.fantasydimensions.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Spawns every dragon kind, stage and pose on a test stage and screenshots them. */
public class DragonShowcaseTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("dragons")) {
			return;
		}
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			var server = sp.getServer();
			server.runCommand("gamerule advance_time false");
			server.runCommand("time set 6000");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("fill -20 120 -20 30 120 30 minecraft:smooth_stone");
			server.runCommand("fill -20 121 -20 30 140 30 minecraft:air");
			int adult = 108000;
			String[] elems = {"fire", "ice", "lightning", "water"};
			for (int i = 0; i < 4; i++) {
				summon(server, elems[i], i * 8, 121, 0, "Growth:" + adult);
			}
			// growth stages of the fire dragon
			summon(server, "fire", 0, 121, 12, "Growth:0");
			summon(server, "fire", 4, 121, 12, "Growth:30000");
			summon(server, "fire", 9, 121, 12, "Growth:70000");
			// poses
			summon(server, "ice", 18, 126, 12, "Growth:" + adult + ",Flying:1b,NoGravity:1b");
			summon(server, "lightning", 26, 121, 12, "Growth:" + adult + ",Order:1");
			summon(server, "water", 26, 121, 22,
				"Growth:" + adult + ",equipment:{saddle:{id:\"minecraft:saddle\",count:1},body:{id:\"fantasydimensions:dragonsteel_dragon_armor\",count:1}}");
			summon(server, "fire", 14, 121, 22, "Growth:" + adult + ",equipment:{saddle:{id:\"minecraft:saddle\",count:1},body:{id:\"fantasydimensions:celestium_dragon_armor\",count:1}}");

			server.runCommand("gamemode spectator @a");
			context.getInput().holdKey(org.lwjgl.glfw.GLFW.GLFW_KEY_F1);
			context.getInput().releaseKey(org.lwjgl.glfw.GLFW.GLFW_KEY_F1);
			shot(context, sp, "dragons_front", 12, 126, -14, 0, 15);
			shot(context, sp, "dragons_side", -10, 125, 6, -90, 12);
			shot(context, sp, "dragons_stages", 4, 124, 4, 0, 25);
			shot(context, sp, "dragons_poses", 22, 128, 2, 0, 20);
			shot(context, sp, "dragons_gear", 20, 126, 32, 180, 15);
		}
	}

	private static void summon(net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server, String elem,
		int x, int y, int z, String nbt) {
		server.runCommand("summon fantasydimensions:" + elem + "_dragon " + x + " " + y + " " + z + " {NoAI:1b,Rotation:[200f,0f]," + nbt + "}");
	}

	private static void shot(ClientGameTestContext context, TestSingleplayerContext sp, String name, double x, double y, double z, float yaw, float pitch) {
		sp.getServer().runCommand("tp @a " + x + " " + y + " " + z + " " + yaw + " " + pitch);
		context.waitTicks(5);
		sp.getConnection().waitForChunksRender();
		context.waitTicks(30);
		context.takeScreenshot(name);
	}
}
