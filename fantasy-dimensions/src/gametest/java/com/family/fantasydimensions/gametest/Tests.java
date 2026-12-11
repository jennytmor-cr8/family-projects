package com.family.fantasydimensions.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** Select client gametests with the FD_TESTS environment variable (comma separated), default: all. */
final class Tests {
	private Tests() {
	}

	static boolean enabled(String name) {
		String sel = System.getenv("FD_TESTS");
		return sel == null || sel.isBlank() || sel.contains(name);
	}

	/**
	 * Waits until the chunks in a circle around the player are loaded and drawn. (The Fabric helper checks a
	 * square, but the server only sends a circle of chunks, so the corners never arrive.)
	 */
	static void waitForWorld(ClientGameTestContext context) {
		context.waitFor(c -> {
			if (c.level == null || c.player == null) {
				return false;
			}
			int rd = c.options.getEffectiveRenderDistance() - 1;
			var center = c.player.chunkPosition();
			for (int x = -rd; x <= rd; x++) {
				for (int z = -rd; z <= rd; z++) {
					if (x * x + z * z <= rd * rd
						&& c.level.getChunk(center.x() + x, center.z() + z, ChunkStatus.FULL, false) == null) {
						return false;
					}
				}
			}
			return c.levelRenderer.hasRenderedAllSections();
		}, 2400);
	}
}
