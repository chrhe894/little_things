package io.github.chrhe894.quietpets;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;

/** The rebindable key (default G) that toggles mute on the pet under the crosshair. */
public final class MuteKeybind {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(QuietPetsClient.MOD_ID, "pets"));
	private static final KeyMapping TOGGLE_MUTE = new KeyMapping("key.quietpets.toggle_mute", InputConstants.KEY_G, CATEGORY);

	private MuteKeybind() {
	}

	public static void init() {
		KeyMappingHelper.registerKeyMapping(TOGGLE_MUTE);
		ClientTickEvents.END_CLIENT_TICK.register(MuteKeybind::onEndTick);
	}

	private static void onEndTick(Minecraft minecraft) {
		while (TOGGLE_MUTE.consumeClick()) {
			if (minecraft.player != null) {
				toggleTargetedPet(minecraft);
			}
		}
	}

	private static void toggleTargetedPet(Minecraft minecraft) {
		// crosshairPickEntity is limited to the normal interaction range.
		Entity target = minecraft.crosshairPickEntity;
		if (!(target instanceof Cat) && !(target instanceof Wolf)) {
			return;
		}

		TamableAnimal pet = (TamableAnimal) target;
		if (!pet.isTame()) {
			minecraft.gui.hud.setOverlayMessage(Component.translatable("message.quietpets.not_tamed", pet.getDisplayName()), false);
			return;
		}

		if (MuteState.isSpeciesMuted(pet)) {
			String species = pet instanceof Cat ? "cats" : "wolves";
			minecraft.gui.hud.setOverlayMessage(
				Component.translatable("message.quietpets.species_muted", Component.translatable("command.quietpets.species." + species)), false);
			return;
		}

		boolean muted = MuteState.toggle(pet);
		String key = muted ? "message.quietpets.muted" : "message.quietpets.unmuted";
		minecraft.gui.hud.setOverlayMessage(Component.translatable(key, pet.getDisplayName()), false);
	}
}
