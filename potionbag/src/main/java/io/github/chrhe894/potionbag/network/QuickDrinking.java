package io.github.chrhe894.potionbag.network;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;

/**
 * The drinking delay of the quick drink key. The potion is not in the hand, so the vanilla drinking animation cannot play.
 * Instead the player "drinks" for the same time as a normal potion (1.6 seconds): the drinking sound and the particles
 * repeat exactly as in vanilla, and the potion is used up at the end. Taking damage cancels the drink and nothing is used.
 *
 * Everything is on the server. The state only lives in memory: a player who logs out or dies simply stops drinking.
 */
public final class QuickDrinking {
	/** Particles shown while drinking. Vanilla uses 5 during the drink and 16 at the end. */
	private static final int PARTICLES_WHILE_DRINKING = 5;

	private static final Map<UUID, Drinking> ACTIVE = new HashMap<>();

	private QuickDrinking() {
	}

	/** The potion being drunk, and how many ticks are left. */
	private static final class Drinking {
		private final ItemStack potion;
		private final Consumable consumable;
		private int remainingTicks;

		private Drinking(ItemStack potion, Consumable consumable) {
			this.potion = potion;
			this.consumable = consumable;
			this.remainingTicks = consumable.consumeTicks();
		}
	}

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(QuickDrinking::tick);
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
			if (damageTaken > 0.0F && entity instanceof ServerPlayer player && ACTIVE.containsKey(player.getUUID())) {
				cancel(player);
			}
		});
	}

	public static boolean isDrinking(ServerPlayer player) {
		return ACTIVE.containsKey(player.getUUID());
	}

	/** Starts drinking the given single potion. Returns false if the potion cannot be drunk over time. */
	public static boolean start(ServerPlayer player, ItemStack potion) {
		Consumable consumable = potion.get(DataComponents.CONSUMABLE);
		if (consumable == null || consumable.consumeTicks() <= 0) {
			return false;
		}
		ACTIVE.put(player.getUUID(), new Drinking(potion, consumable));
		return true;
	}

	private static void tick(MinecraftServer server) {
		Iterator<Map.Entry<UUID, Drinking>> iterator = ACTIVE.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, Drinking> entry = iterator.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			if (player == null || !player.isAlive() || player.isSpectator()) {
				iterator.remove();
				continue;
			}

			Drinking drinking = entry.getValue();
			drinking.remainingTicks--;
			if (drinking.remainingTicks > 0) {
				if (drinking.consumable.shouldEmitParticlesAndSounds(drinking.remainingTicks)) {
					// Vanilla plays this sound to the other players only, so the player's own copy is added.
					drinking.consumable.emitParticlesAndSounds(player.getRandom(), player, drinking.potion, PARTICLES_WHILE_DRINKING);
					BagSounds.playDrinkingToPlayerOnly(player, drinking.consumable);
				}
				continue;
			}

			iterator.remove();
			QuickUse.completeDrink(player, drinking.potion);
		}
	}

	/** Stops the drink, uses up nothing, and removes the cooldown so the player can try again. */
	public static void cancel(Player player) {
		if (ACTIVE.remove(player.getUUID()) == null) {
			return;
		}
		QuickUse.clearCooldown(player);
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendOverlayMessage(Component.translatable("message.potionbag.drink_cancelled"));
		}
	}
}
