package com.jaywithabeanie.enhancedcoppergolems;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Server-side settings, stored in config/enhanced_copper_golems.json.
 */
public final class GolemConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(EnhancedCopperGolems.MOD_ID + ".json");

	private static GolemConfig instance = new GolemConfig();

	/** How many items a copper golem carries at most per trip (vanilla: 16). Never more than the item's max stack size. */
	public int maxCarried = 16;

	public static GolemConfig get() {
		return instance;
	}

	public static void load() {
		GolemConfig loaded = null;
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE)) {
				loaded = GSON.fromJson(reader, GolemConfig.class);
			} catch (Exception e) {
				EnhancedCopperGolems.LOGGER.error("Could not read {}, using defaults", FILE, e);
			}
		}

		instance = loaded != null ? loaded : new GolemConfig();
		instance.sanitize();
		save();
	}

	/** Clamps every value to a sensible range. Package-private for tests. */
	void sanitize() {
		maxCarried = Math.clamp(maxCarried, 1, 64);
	}

	private static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			EnhancedCopperGolems.LOGGER.error("Could not write {}", FILE, e);
		}
	}
}
