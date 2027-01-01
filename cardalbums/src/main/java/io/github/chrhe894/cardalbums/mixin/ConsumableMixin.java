package io.github.chrhe894.cardalbums.mixin;

import io.github.chrhe894.cardalbums.card.CardGiver;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hears a player finishing a food, at the same place the game counts it for "A Balanced Diet". */
@Mixin(Consumable.class)
public abstract class ConsumableMixin {
	@Inject(method = "onConsume", at = @At("HEAD"))
	private void cardalbums$onConsume(Level level, LivingEntity user, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
		if (user instanceof ServerPlayer player) {
			CardGiver.onEaten(player, stack.getItem());
		}
	}
}
