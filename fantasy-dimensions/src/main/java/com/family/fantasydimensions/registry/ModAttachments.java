package com.family.fantasydimensions.registry;

import com.family.fantasydimensions.FantasyDimensions;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.GlobalPos;

/** Persistent data stored on players and other game objects. */
public final class ModAttachments {
	private ModAttachments() {}

	/** Where a player stepped into the Sky Realm from, so the gateway can bring them back. */
	public static final AttachmentType<GlobalPos> REALM_RETURN_POS = AttachmentRegistry.create(
		FantasyDimensions.id("realm_return_pos"), b -> b.persistent(GlobalPos.CODEC).copyOnDeath());

	public static void init() {}
}
