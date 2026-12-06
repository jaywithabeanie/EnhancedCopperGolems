package com.jaywithabeanie.enhancedcoppergolems;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EnhancedCopperGolems implements ModInitializer {
	public static final String MOD_ID = "enhanced_copper_golems";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** Containers a copper golem may put items into. Vanilla: chests and trapped chests only. */
	public static final TagKey<Block> DESTINATIONS = TagKey.create(Registries.BLOCK, id("copper_golem_destinations"));

	@Override
	public void onInitialize() {
		GolemConfig.load();
		// Re-read the config on every server start, so owners can edit it between restarts.
		ServerLifecycleEvents.SERVER_STARTING.register(server -> GolemConfig.load());
		LOGGER.info("Enhanced Copper Golems loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
