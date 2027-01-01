package io.github.chrhe894.cardalbums.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.chrhe894.cardalbums.card.Album;
import io.github.chrhe894.cardalbums.card.CardId;
import io.github.chrhe894.cardalbums.card.CardLists;
import io.github.chrhe894.cardalbums.record.CardRecord;
import io.github.chrhe894.cardalbums.record.CardRecords;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Commands to look at and change the card record, for testing.
 * <pre>
 * /cardalbums list                  what you have collected, per album and group
 * /cardalbums list bestiary|pantry  the same for one album, with the names
 * /cardalbums mark &lt;album&gt; &lt;id&gt;      record a card as given (operators)
 * /cardalbums card &lt;album&gt; &lt;id&gt;      give yourself a card without changing the record (operators)
 * /cardalbums lose &lt;album&gt; &lt;id&gt;      record a card as lost by dying (operators)
 * /cardalbums reset                 forget every card you were given (operators)
 * </pre>
 */
public final class CardCommand {
	private CardCommand() {
	}

	public static void init() {
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("cardalbums");
		root.then(Commands.literal("list").executes(context -> listAll(context.getSource())));
		for (Album album : Album.values()) {
			root.then(Commands.literal("list").then(Commands.literal(album.key()).executes(context -> listAlbum(context.getSource(), album))));
			root.then(Commands.literal("mark")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				.then(Commands.literal(album.key()).then(Commands.argument("id", IdentifierArgument.id())
					.suggests(suggestIds(album))
					.executes(context -> mark(context, album, false)))));
			root.then(Commands.literal("card")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				.then(Commands.literal(album.key()).then(Commands.argument("id", IdentifierArgument.id())
					.suggests(suggestIds(album))
					.executes(context -> {
						ServerPlayer player = context.getSource().getPlayerOrException();
						CardId card = new CardId(album, IdentifierArgument.getId(context, "id"));
						if (!CardLists.exists(card)) {
							context.getSource().sendFailure(Component.translatable("command.cardalbums.unknown", card.key()));
							return 0;
						}
						player.getInventory().placeItemBackInInventory(
							io.github.chrhe894.cardalbums.item.CardItem.create(io.github.chrhe894.cardalbums.registry.ModItems.CARD, card),
							net.minecraft.util.Prediction.SERVER_ONLY
						);
						context.getSource().sendSuccess(() -> Component.translatable("command.cardalbums.given", card.displayName()), false);
						return 1;
					}))));
			root.then(Commands.literal("lose")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				.then(Commands.literal(album.key()).then(Commands.argument("id", IdentifierArgument.id())
					.suggests(suggestIds(album))
					.executes(context -> mark(context, album, true)))));
		}
		root.then(Commands.literal("reset")
			.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
			.executes(context -> {
				ServerPlayer player = context.getSource().getPlayerOrException();
				CardRecords.set(player, CardRecord.EMPTY);
				context.getSource().sendSuccess(() -> Component.translatable("command.cardalbums.reset"), false);
				return 1;
			}));
		dispatcher.register(root);
	}

	/**
	 * Tab completion with the card ids of an album. Vanilla only accepts its own suggestion types for server commands, so
	 * the list is wrapped as a server-only suggestion (the client asks the server for it).
	 */
	private static SuggestionProvider<CommandSourceStack> suggestIds(Album album) {
		ServerOnlyCustomSuggestion suggestion = (server, context, builder) -> SuggestionContext.suggestResource(ids(album), builder);
		return suggestion.toBrigadier();
	}

	private static List<Identifier> ids(Album album) {
		return CardLists.cards(album).stream().map(CardId::id).toList();
	}

	private static int listAll(CommandSourceStack source) throws CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		CardRecord record = CardRecords.get(player);
		for (Album album : Album.values()) {
			List<CardId> cards = CardLists.cards(album);
			long have = cards.stream().filter(record::hasBeenGiven).count();
			source.sendSuccess(() -> Component.translatable("command.cardalbums.count", albumName(album), have, cards.size()), false);
			if (album == Album.BESTIARY) {
				for (CardLists.Group group : CardLists.Group.values()) {
					List<CardLists.MobEntry> entries = CardLists.mobs().stream().filter(e -> e.group() == group).toList();
					long got = entries.stream().filter(e -> record.hasBeenGiven(new CardId(album, e.id()))).count();
					source.sendSuccess(() -> Component.translatable(
						"command.cardalbums.group", Component.translatable("group.cardalbums." + group.name().toLowerCase(java.util.Locale.ROOT)), got, entries.size()
					), false);
				}
			}
		}
		if (!record.lost().isEmpty()) {
			source.sendSuccess(() -> Component.translatable("command.cardalbums.lost", record.lost().size()), false);
		}
		return 1;
	}

	private static int listAlbum(CommandSourceStack source, Album album) throws CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		CardRecord record = CardRecords.get(player);
		List<CardId> cards = CardLists.cards(album);
		long have = cards.stream().filter(record::hasBeenGiven).count();
		source.sendSuccess(() -> Component.translatable("command.cardalbums.count", albumName(album), have, cards.size()), false);
		for (CardId card : cards) {
			String mark = record.isLost(card) ? "lost" : record.hasBeenGiven(card) ? "have" : "missing";
			source.sendSuccess(() -> Component.translatable("command.cardalbums.line." + mark, card.id().toString()), false);
		}
		return 1;
	}

	private static int mark(CommandContext<CommandSourceStack> context, Album album, boolean lose) throws CommandSyntaxException {
		ServerPlayer player = context.getSource().getPlayerOrException();
		CardId card = new CardId(album, IdentifierArgument.getId(context, "id"));
		if (!CardLists.exists(card)) {
			context.getSource().sendFailure(Component.translatable("command.cardalbums.unknown", card.key()));
			return 0;
		}
		CardRecord record = CardRecords.get(player);
		CardRecords.set(player, lose ? record.withLost(List.of(card)) : record.withGiven(card));
		String key = lose ? "command.cardalbums.marked_lost" : "command.cardalbums.marked";
		context.getSource().sendSuccess(() -> Component.translatable(key, card.key()), false);
		return 1;
	}

	private static Component albumName(Album album) {
		return Component.translatable("album.cardalbums." + album.key());
	}
}
