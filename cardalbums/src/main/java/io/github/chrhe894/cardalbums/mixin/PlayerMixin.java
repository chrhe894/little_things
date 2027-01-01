package io.github.chrhe894.cardalbums.mixin;

import io.github.chrhe894.cardalbums.card.CardGiver;
import io.github.chrhe894.cardalbums.record.KeptAlbums;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Just before a dead player's inventory drops: the albums are put aside to be given back on respawn, and the loose cards
 * are recorded as lost, so they can be found again.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
	@Inject(method = "dropEquipment", at = @At("HEAD"))
	private void cardalbums$beforeDrop(ServerLevel level, CallbackInfo ci) {
		if ((Object) this instanceof ServerPlayer player && !level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
			// Albums are kept through death; take them out first, so only loose cards are dropped and recorded as lost.
			KeptAlbums.takeFrom(player);
			CardGiver.onDropInventory(player);
		}
	}
}
