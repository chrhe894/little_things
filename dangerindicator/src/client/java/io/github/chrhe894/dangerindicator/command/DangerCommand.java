package io.github.chrhe894.dangerindicator.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import io.github.chrhe894.dangerindicator.bar.DangerState;
import io.github.chrhe894.dangerindicator.engine.DangerResult;
import io.github.chrhe894.dangerindicator.snapshot.DangerLog;
import io.github.chrhe894.dangerindicator.snapshot.DangerUpdater;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

/**
 * Client commands to try the bar before the scoring exists, and for testing later.
 * <pre>
 * /dangerindicator set 1..100   set the danger the bar moves to
 * /dangerindicator clear        back to the automatic scoring
 * /dangerindicator log on|off  write the score history to the game log (on by default)
 * /dangerindicator home        print the home and whether the base around you is closed
 * /dangerindicator explain      print the score and its biggest factors (for testing)
 * /dangerindicator show|hide    show or hide the bar
 * </pre>
 */
public final class DangerCommand {
	private DangerCommand() {
	}

	public static void init(DangerState state, DangerUpdater updater) {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> register(dispatcher, state, updater));
	}

	private static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, DangerState state, DangerUpdater updater) {
		dispatcher.register(
			ClientCommands.literal("dangerindicator")
				.then(ClientCommands.literal("set").then(
					ClientCommands.argument("value", IntegerArgumentType.integer((int) DangerState.MIN, (int) DangerState.MAX)).executes(context -> {
						int value = IntegerArgumentType.getInteger(context, "value");
						state.setManual(true);
						state.setTarget(value);
						context.getSource().sendFeedback(Component.translatable("command.dangerindicator.set", value));
						return 1;
					})
				))
				.then(ClientCommands.literal("clear").executes(context -> {
					state.setManual(false);
					state.setTarget(DangerState.MIN);
					context.getSource().sendFeedback(Component.translatable("command.dangerindicator.cleared"));
					return 1;
				}))
				.then(ClientCommands.literal("show").executes(context -> {
					state.setVisible(true);
					context.getSource().sendFeedback(Component.translatable("command.dangerindicator.shown"));
					return 1;
				}))
				.then(ClientCommands.literal("info").executes(context -> {
					net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
					int height = mc.getWindow().getGuiScaledHeight();
					int bars = ((io.github.chrhe894.dangerindicator.mixin.BossHealthOverlayAccessor) mc.gui.hud.getBossOverlay()).dangerindicator$getEvents().size();
					int y = io.github.chrhe894.dangerindicator.bar.BossBarLayout.dangerBarY(mc, height);
					context.getSource().sendFeedback(Component.translatable("command.dangerindicator.info", bars, y, height));
					return 1;
				}))
				.then(ClientCommands.literal("log")
					.then(ClientCommands.literal("on").executes(context -> {
						DangerLog.setEnabled(true);
						context.getSource().sendFeedback(Component.literal("Danger logging on (lines start with [danger] in latest.log)"));
						return 1;
					}))
					.then(ClientCommands.literal("off").executes(context -> {
						DangerLog.setEnabled(false);
						context.getSource().sendFeedback(Component.literal("Danger logging off"));
						return 1;
					}))
				)
				.then(ClientCommands.literal("home").executes(context -> {
					context.getSource().sendFeedback(Component.literal(updater.baseStatus(net.minecraft.client.Minecraft.getInstance())));
					return 1;
				}))
				.then(ClientCommands.literal("explain").executes(context -> {
					DangerResult result = updater.last();
					if (result == null) {
						context.getSource().sendFeedback(Component.literal("No score yet (manual value, or not in a world)"));
						return 0;
					}
					StringBuilder text = new StringBuilder();
					text.append(Math.round(result.danger())).append(":");
					result.factors().stream().limit(6).forEach(f -> text.append(' ').append(f.key()).append('=').append(Math.round(f.risk())));
					context.getSource().sendFeedback(Component.literal(text.toString()));
					return 1;
				}))
				.then(ClientCommands.literal("hide").executes(context -> {
					state.setVisible(false);
					context.getSource().sendFeedback(Component.translatable("command.dangerindicator.hidden"));
					return 1;
				}))
		);
	}
}
