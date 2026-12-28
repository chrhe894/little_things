package io.github.chrhe894.potionbag.network;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.component.Consumable;

/**
 * Sounds played from the server for a player.
 *
 * Vanilla's {@code Player.playSound} plays a sound to everyone except that player, because the player's own game is
 * expected to play it locally. Code that only runs on the server (the bag screen, the quick keys) has no such local
 * copy, so with the vanilla call the player would hear nothing from their own actions. These helpers fix that.
 */
public final class BagSounds {
	private BagSounds() {
	}

	/** Plays a sound at the player for everyone nearby, including the player. */
	public static void playToAll(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
	}

	/** Plays a sound only to the player, for example the part of a sound that vanilla already plays to the others. */
	public static void playToPlayerOnly(ServerPlayer player, Holder<SoundEvent> sound, float volume, float pitch) {
		player.connection.send(
			new ClientboundSoundPacket(sound, SoundSource.PLAYERS, player.getX(), player.getY(), player.getZ(), volume, pitch, player.getRandom().nextLong())
		);
	}

	public static void playToPlayerOnly(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
		playToPlayerOnly(player, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), volume, pitch);
	}

	/**
	 * The drinking sound of a consumable, only for the player. Vanilla's own call plays it for the other players. The
	 * volume and pitch are the vanilla values for drinking.
	 */
	public static void playDrinkingToPlayerOnly(ServerPlayer player, Consumable consumable) {
		consumable.sound().ifPresent(sound -> playToPlayerOnly(player, sound, 0.5F, Mth.randomBetween(player.getRandom(), 0.9F, 1.0F)));
	}
}
