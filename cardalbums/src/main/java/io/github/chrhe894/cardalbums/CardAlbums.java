package io.github.chrhe894.cardalbums;

import io.github.chrhe894.cardalbums.card.CardGiver;
import io.github.chrhe894.cardalbums.command.CardCommand;
import io.github.chrhe894.cardalbums.network.AlbumNetworking;
import io.github.chrhe894.cardalbums.record.CardRecords;
import io.github.chrhe894.cardalbums.record.KeptAlbums;
import io.github.chrhe894.cardalbums.registry.ModComponents;
import io.github.chrhe894.cardalbums.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Card Albums: cards for the mobs killed and the foods eaten, kept in the Bestiary and the Pantry. */
public class CardAlbums implements ModInitializer {
	public static final String MOD_ID = "cardalbums";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModComponents.init();
		ModItems.init();
		CardRecords.init();
		KeptAlbums.init();
		CardGiver.init();
		AlbumNetworking.init();
		CardCommand.init();
		LOGGER.debug("Card Albums loaded");
	}
}
