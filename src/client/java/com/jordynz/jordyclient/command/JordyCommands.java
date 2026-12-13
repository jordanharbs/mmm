package com.jordynz.jordyclient.command;

import com.jordynz.jordyclient.config.JordyConfig;
import com.jordynz.jordyclient.features.AuctionTracker;
import com.jordynz.jordyclient.features.PaymentTracker;
import com.jordynz.jordyclient.features.TimerManager;
import com.jordynz.jordyclient.gui.JordyScreen;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;

public class JordyCommands {
    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) {
        dispatcher.register(ClientCommandManager.literal("jordy")
                .executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> mc.gui.setScreen(new JordyScreen(null)));
                    return 1;
                })
                .then(ClientCommandManager.literal("testpay")
                        .executes(ctx -> {
                            PaymentTracker.triggerPayment("Claude", "1", 1.0);
                            return 1;
                        }))
                .then(ClientCommandManager.literal("text")
                        .then(ClientCommandManager.argument("message", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    JordyConfig.INSTANCE.customHudText = StringArgumentType.getString(ctx, "message");
                                    JordyConfig.INSTANCE.customTextEnabled = true;
                                    JordyConfig.save();
                                    ctx.getSource().sendFeedback(Component.literal("§b[Jordy Client] §aUpdated HUD text."));
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("auction")
                        .then(ClientCommandManager.literal("start")
                                .then(ClientCommandManager.argument("item", StringArgumentType.greedyString())
                                        .executes(ctx -> {
                                            String item = StringArgumentType.getString(ctx, "item");
                                            AuctionTracker.startAuction(item, false);
                                            ctx.getSource().sendFeedback(Component.literal("§b[Jordy Client] §aStarted auction for: §f" + item));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("stop")
                                .executes(ctx -> {
                                    AuctionTracker.stopAuction();
                                    ctx.getSource().sendFeedback(Component.literal("§b[Jordy Client] §cStopped auction."));
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("timer")
                        .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(1))
                                .then(ClientCommandManager.argument("label", StringArgumentType.greedyString())
                                        .executes(ctx -> {
                                            int secs = IntegerArgumentType.getInteger(ctx, "seconds");
                                            String label = StringArgumentType.getString(ctx, "label");
                                            TimerManager.addTimer(label, secs);
                                            ctx.getSource().sendFeedback(Component.literal("§b[Jordy Client] §aTimer added: §f" + label));
                                            return 1;
                                        }))))
        );
    }
}
