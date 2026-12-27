package io.github.chrhe894.quietpets;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Settings saved on this computer in {@code config/quietpets.json}.
 * The file is a client-side preference file, so it applies to whichever account and world is played on this installation.
 * Pets are identified by their entity UUID, which is unique per pet.
 */
public final class QuietPetsConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("quietpets.json");

	private static QuietPetsConfig instance = new QuietPetsConfig();

	/** Mute every tamed cat. */
	public boolean muteAllCats = false;

	/** Mute every tamed wolf. */
	public boolean muteAllWolves = false;

	/** Individually muted pets. */
	public Set<UUID> mutedPets = new LinkedHashSet<>();

	public static QuietPetsConfig get() {
		return instance;
	}

	/** Reads the config file. A missing file means defaults. An unreadable file is moved aside and defaults are used. */
	public static void load() {
		if (!Files.exists(FILE)) {
			return;
		}
		try (Reader reader = Files.newBufferedReader(FILE)) {
			QuietPetsConfig loaded = GSON.fromJson(reader, QuietPetsConfig.class);
			if (loaded != null) {
				if (loaded.mutedPets == null) {
					loaded.mutedPets = new LinkedHashSet<>();
				}
				instance = loaded;
			}
		} catch (IOException | JsonParseException e) {
			QuietPetsClient.LOGGER.warn("Could not read {}. Starting with default settings.", FILE, e);
			moveBrokenFileAside();
		}
	}

	/** Writes the config file. Failure is logged and does not interrupt the game. */
	public static void save() {
		Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(temp)) {
				GSON.toJson(instance, writer);
			}
			try {
				Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			QuietPetsClient.LOGGER.warn("Could not save {}", FILE, e);
		}
	}

	private static void moveBrokenFileAside() {
		try {
			Files.move(FILE, FILE.resolveSibling(FILE.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			QuietPetsClient.LOGGER.warn("Could not move the unreadable config file aside", e);
		}
	}
}
