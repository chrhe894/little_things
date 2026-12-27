package io.github.chrhe894.quietpets;

import com.mojang.brigadier.CommandDispatcher;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.network.chat.Component;

/**
 * Client-side command to change the global switches.
 * <pre>
 * /quietpets                  show the current settings
 * /quietpets cats mute|unmute  mute or unmute all tamed cats
 * /quietpets wolves mute|unmute  mute or unmute all tamed wolves
 * /quietpets reload           read the config file again
 * </pre>
 */
public final class QuietPetsCommand {
	private QuietPetsCommand() {
	}

	public static void init() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(
			ClientCommands.literal("quietpets")
				.executes(context -> {
					showStatus(context.getSource());
					return 1;
				})
				.then(speciesSwitch("cats", MuteState::setAllCatsMuted, () -> QuietPetsConfig.get().muteAllCats))
				.then(speciesSwitch("wolves", MuteState::setAllWolvesMuted, () -> QuietPetsConfig.get().muteAllWolves))
				.then(ClientCommands.literal("reload").executes(context -> {
					QuietPetsConfig.load();
					context.getSource().sendFeedback(Component.translatable("command.quietpets.reloaded"));
					showStatus(context.getSource());
					return 1;
				}))
		);
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> speciesSwitch(String name, Consumer<Boolean> setter, BooleanSupplier current) {
		return ClientCommands.literal(name)
			.executes(context -> {
				showSwitch(context.getSource(), name, current.getAsBoolean());
				return 1;
			})
			.then(ClientCommands.literal("mute").executes(context -> {
				setter.accept(true);
				showSwitch(context.getSource(), name, true);
				return 1;
			}))
			.then(ClientCommands.literal("unmute").executes(context -> {
				setter.accept(false);
				showSwitch(context.getSource(), name, false);
				return 1;
			}));
	}

	private static void showStatus(FabricClientCommandSource source) {
		QuietPetsConfig config = QuietPetsConfig.get();
		showSwitch(source, "cats", config.muteAllCats);
		showSwitch(source, "wolves", config.muteAllWolves);
		source.sendFeedback(Component.translatable("command.quietpets.individual", config.mutedPets.size()));
	}

	private static void showSwitch(FabricClientCommandSource source, String species, boolean muted) {
		String key = muted ? "command.quietpets.all_muted" : "command.quietpets.all_audible";
		source.sendFeedback(Component.translatable(key, Component.translatable("command.quietpets.species." + species)));
	}
}
