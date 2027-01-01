package io.github.chrhe894.dangerindicator.snapshot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import io.github.chrhe894.dangerindicator.DangerIndicatorClient;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelResource;

/**
 * The home: the bed (or respawn anchor) the player last set as respawn point. The client is not told where it is, but the
 * server sends the message "Respawn point set" when it changes, and the game sends "no respawn block available" when the
 * bed is missing. This follows both, and remembers the bed between sessions in {@code config/dangerindicator_homes.json}.
 * When nothing is known, the world spawn is the home.
 */
public final class HomeTracker {
	private static final String SET_SPAWN = "block.minecraft.set_spawn";
	private static final int SEARCH_RADIUS = 6;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** What is saved for one world. */
	private static final class Stored {
		String dimension;
		int x;
		int y;
		int z;
	}

	private String worldKey;
	private Stored bed;

	public void init() {
		ClientReceiveMessageEvents.GAME.register(this::onMessage);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, minecraft) -> load(minecraft));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> {
			this.worldKey = null;
			this.bed = null;
		});
	}

	/** The home in this level: the bed if it is in this dimension, otherwise the world spawn if it is. Null if neither. */
	public BlockPos homeFor(Level level) {
		if (this.bed != null && this.bed.dimension.equals(level.dimension().identifier().toString())) {
			return new BlockPos(this.bed.x, this.bed.y, this.bed.z);
		}
		var spawn = level.getRespawnData().globalPos();
		if (spawn.dimension() == level.dimension()) {
			return spawn.pos();
		}
		return null;
	}

	/** True when the home is a bed the player slept in, false when it is the world spawn. */
	public boolean hasBed() {
		return this.bed != null;
	}

	/** Called when the game says the respawn bed is missing. */
	public void forgetBed() {
		if (this.bed != null) {
			DangerIndicatorClient.LOGGER.info("[danger] home: the respawn bed is gone, back to the world spawn");
			this.bed = null;
			save();
		}
	}

	private void onMessage(Component message, boolean overlay) {
		if (!(message.getContents() instanceof TranslatableContents contents) || !SET_SPAWN.equals(contents.getKey())) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.level == null) {
			return;
		}
		BlockPos found = findBed(minecraft.level, player.blockPosition());
		BlockPos home = found != null ? found : player.blockPosition();
		Stored stored = new Stored();
		stored.dimension = minecraft.level.dimension().identifier().toString();
		stored.x = home.getX();
		stored.y = home.getY();
		stored.z = home.getZ();
		this.bed = stored;
		DangerIndicatorClient.LOGGER.info("[danger] home set at {} {} {} ({})", stored.x, stored.y, stored.z, stored.dimension);
		save();
	}

	/** The nearest bed or respawn anchor within a few blocks, or null. */
	private static BlockPos findBed(LevelReader level, BlockPos around) {
		BlockPos best = null;
		double bestDistance = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(
			around.offset(-SEARCH_RADIUS, -3, -SEARCH_RADIUS), around.offset(SEARCH_RADIUS, 3, SEARCH_RADIUS)
		)) {
			BlockState state = level.getBlockState(pos);
			if (state.is(BlockTags.BEDS) || state.is(Blocks.RESPAWN_ANCHOR)) {
				double distance = pos.distSqr(around);
				if (distance < bestDistance) {
					bestDistance = distance;
					best = pos.immutable();
				}
			}
		}
		return best;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("dangerindicator_homes.json");
	}

	private static String keyOf(Minecraft minecraft) {
		var server = minecraft.getSingleplayerServer();
		if (server != null) {
			return "single:" + server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
		}
		var current = minecraft.getCurrentServer();
		return "server:" + (current != null ? current.ip : "unknown");
	}

	private static Map<String, Stored> readAll() {
		Path file = file();
		if (!Files.exists(file)) {
			return new HashMap<>();
		}
		try (Reader reader = Files.newBufferedReader(file)) {
			Map<String, Stored> all = GSON.fromJson(reader, new TypeToken<Map<String, Stored>>() { }.getType());
			return all != null ? all : new HashMap<>();
		} catch (IOException | RuntimeException e) {
			DangerIndicatorClient.LOGGER.warn("Could not read the homes file", e);
			return new HashMap<>();
		}
	}

	private void load(Minecraft minecraft) {
		this.worldKey = keyOf(minecraft);
		this.bed = readAll().get(this.worldKey);
		DangerIndicatorClient.LOGGER.info("[danger] home loaded for {}: {}", this.worldKey, this.bed == null ? "none" : this.bed.x + " " + this.bed.y + " " + this.bed.z);
	}

	private void save() {
		if (this.worldKey == null) {
			return;
		}
		Map<String, Stored> all = readAll();
		if (this.bed == null) {
			all.remove(this.worldKey);
		} else {
			all.put(this.worldKey, this.bed);
		}
		try (Writer writer = Files.newBufferedWriter(file())) {
			GSON.toJson(all, writer);
		} catch (IOException e) {
			DangerIndicatorClient.LOGGER.warn("Could not save the homes file", e);
		}
	}
}
