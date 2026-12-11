package com.family.fantasydimensions;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FantasyDimensions implements ModInitializer {
	public static final String MOD_ID = "fantasydimensions";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Fantasy Dimensions loading");
	}
}
