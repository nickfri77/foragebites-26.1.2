package wongers432.foragebites;

import com.mojang.brigadier.arguments.FloatArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.DeltaTracker;
import net.minecraft.network.chat.Component;

public class ForageBitesClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ForageBitesConfig.load();

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> AgathaContestTracker.resetTracker());

		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			String plainText = message.getString();
			String lowerText = plainText.toLowerCase();
			if (lowerText.contains("tree gift")) {
				if (TreesPerMinute.isEnabled()) {
					TreesPerMinute.addCut();
				}

				TreesPerMinute.addSessionCut();
				AgathaContestTracker.addCut();
				if (TreesPerMinute.isChatNotifyEnabled()) {
					TreesPerMinute.triggerTreeGift();
				}
			}

			if (lowerText.contains("agatha") && lowerText.contains(": come see me at")) {
				AgathaContestTracker.triggerContestEnd();
			}
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
			ClientCommands.literal("fb")
				.then(ClientCommands.literal("help").executes(context -> {
					var source = context.getSource();
					source.sendFeedback(Component.literal("§a----------------------------"));
					source.sendFeedback(Component.literal("§a--- ForageBites Commands ---"));
					source.sendFeedback(Component.literal("§a----------------------------"));
					source.sendFeedback(Component.literal("§6Recommended settings are:"));
					source.sendFeedback(Component.literal("§6/ - notifyscale = 1"));
					source.sendFeedback(Component.literal("§f/fb help §7- Shows this help message"));
					source.sendFeedback(Component.literal("§f/fb gui §7- Open GUI to move HUD elements"));
					source.sendFeedback(Component.literal("§f/fb tpm §7- Toggle the per-minute TPM overlay"));
					source.sendFeedback(Component.literal("§f/fb chatnotify §7- Toggle the 'Tree Gift!' text"));
					source.sendFeedback(Component.literal("§f/fb session start §7- Start tracking a session"));
					source.sendFeedback(Component.literal("§f/fb session pause §7- Pause the active session"));
					source.sendFeedback(Component.literal("§f/fb session unpause §7- Resume a paused session"));
					source.sendFeedback(Component.literal("§f/fb session stop §7- End the session and view results"));
					source.sendFeedback(Component.literal("§f/fb notifyscale <scale> §7- Change size of Tree Gift notify"));
					return 1;
				}))
				.then(ClientCommands.literal("tpm").executes(context -> {
					boolean state = TreesPerMinute.toggle();
					String msg = state ? "§aTPM overlay enabled" : "§cTPM overlay disabled";
					context.getSource().sendFeedback(Component.literal(msg));
					return 1;
				}))
				.then(ClientCommands.literal("chatnotify").executes(context -> {
					boolean state = TreesPerMinute.toggleChatNotify();
					String msg = state ? "§aChat Notify enabled" : "§cChat Notify disabled";
					context.getSource().sendFeedback(Component.literal(msg));
					return 1;
				}))
				.then(ClientCommands.literal("notifyscale")
					.then(ClientCommands.argument("scale", FloatArgumentType.floatArg(0.1F, 5.0F)).executes(context -> {
						float scale = FloatArgumentType.getFloat(context, "scale");
						TreesPerMinute.setNotifyScale(scale);
						context.getSource().sendFeedback(Component.literal("§aChat Notify scale set to " + scale));
						return 1;
					})))
				.then(ClientCommands.literal("gui").executes(context -> {
					Minecraft.getInstance().execute(() -> Minecraft.getInstance().setScreen(new ModGui()));
					return 1;
				}))
				.then(ClientCommands.literal("session")
					.then(ClientCommands.literal("start").executes(context -> {
						TreesPerMinute.sessionStart();
						context.getSource().sendFeedback(Component.literal("§aSession started! Tracking average TPM…"));
						return 1;
					}))
					.then(ClientCommands.literal("pause").executes(context -> {
						if (!TreesPerMinute.isSessionActive()) {
							context.getSource().sendFeedback(Component.literal("§cNo session is running. Use §f/fb session start§c first."));
							return 0;
						}
						if (TreesPerMinute.isSessionPaused()) {
							context.getSource().sendFeedback(Component.literal("§eSession is already paused."));
							return 0;
						}
						TreesPerMinute.sessionPause();
						context.getSource().sendFeedback(Component.literal("§eSession paused. Use §f/fb session unpause§e to resume."));
						return 1;
					}))
					.then(ClientCommands.literal("unpause").executes(context -> {
						if (!TreesPerMinute.isSessionActive()) {
							context.getSource().sendFeedback(Component.literal("§cNo session is running. Use §f/fb session start§c first."));
							return 0;
						}
						if (!TreesPerMinute.isSessionPaused()) {
							context.getSource().sendFeedback(Component.literal("§eSession is not paused."));
							return 0;
						}
						TreesPerMinute.sessionUnpause();
						context.getSource().sendFeedback(Component.literal("§aSession resumed!"));
						return 1;
					}))
					.then(ClientCommands.literal("stop").executes(context -> {
						if (!TreesPerMinute.isSessionActive()) {
							context.getSource().sendFeedback(Component.literal("§cNo session is currently running."));
							return 0;
						}
						String duration = TreesPerMinute.getSessionDurationString();
						TreesPerMinute.sessionStop();
						context.getSource().sendFeedback(Component.literal(
							"§cSession stopped. §7Final avg: §f"
								+ TreesPerMinute.getSessionAvgTPM()
								+ " §7TPM over §f"
								+ TreesPerMinute.getSessionCuts()
								+ " §7tree gifts. §7Total time: §f"
								+ duration
						));
						return 1;
					}))
				)
		));

		HudElementRegistry.addLast(ForageBites.id("overlay"), ForageBitesClient::renderHud);
	}

	private static void renderHud(GuiGraphicsExtractor drawContext, DeltaTracker tickDelta) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return;
		}

		if (TreesPerMinute.isEnabled()) {
			String tpmText = "§6TPM: §f" + TreesPerMinute.getTPM();
			drawContext.text(mc.font, tpmText, TreesPerMinute.hudX, TreesPerMinute.hudY, 0xFFFFFFFF, true);
		}

		if (TreesPerMinute.isSessionActive() || TreesPerMinute.getSessionCuts() > 0) {
			String sessionLabel = TreesPerMinute.isSessionActive()
				? (TreesPerMinute.isSessionPaused() ? "§eAvg session TPM (paused): §f" : "§aAvg session TPM: §f")
				: "§7Avg session TPM: §f";
			String sessionText = sessionLabel + TreesPerMinute.getSessionAvgTPM();
			drawContext.text(mc.font, sessionText, TreesPerMinute.sessionHudX, TreesPerMinute.sessionHudY, 0xFFFFFFFF, true);
		}

		if (TreesPerMinute.isChatNotifyEnabled()) {
			long elapsed = System.currentTimeMillis() - TreesPerMinute.lastTreeGiftTime;
			if (elapsed < 2000L) {
				drawContext.pose().pushMatrix();
				drawContext.pose().scale(TreesPerMinute.notifyScale, TreesPerMinute.notifyScale);
				drawContext.text(
					mc.font,
					"§aTree Gift!",
					(int) (TreesPerMinute.notifyHudX / TreesPerMinute.notifyScale),
					(int) (TreesPerMinute.notifyHudY / TreesPerMinute.notifyScale),
					0xFFFFFFFF,
					true
				);
				drawContext.pose().popMatrix();
			}
		}
	}
}
