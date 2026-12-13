package com.jordynz.jordyclient.gui;

import com.jordynz.jordyclient.config.JordyConfig;
import com.jordynz.jordyclient.features.AuctionTracker;
import com.jordynz.jordyclient.features.PaymentTracker;
import com.jordynz.jordyclient.features.TimerManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class JordyScreen extends Screen {
    private enum Tab {
        PAYMENTS,
        SCREEN_TEXT,
        AUCTIONS,
        TIMERS
    }

    private final Screen parent;
    private Tab currentTab = Tab.PAYMENTS;

    private EditBox textInputBox;
    private EditBox posXBox;
    private EditBox posYBox;
    private EditBox auctionItemBox;
    private EditBox timerLabelBox;
    private EditBox timerSecondsBox;

    private static final int[] COLORS = {0xFF55FFFF, 0xFF55FF55, 0xFFFFAA00, 0xFFFF5555, 0xFFFF55FF, 0xFFFFFFFF};
    private static final String[] COLOR_NAMES = {"Aqua", "Green", "Gold", "Red", "Pink", "White"};

    public JordyScreen(Screen parent) {
        super(Component.literal("Jordy Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();

        int panelW = 360;
        int panelH = 230;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        // Top Navigation Tabs (All Working)
        int tabW = 84;
        this.addRenderableWidget(Button.builder(Component.literal("Payments"), btn -> switchTab(Tab.PAYMENTS))
                .bounds(left + 8, top + 26, tabW, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Screen Text"), btn -> switchTab(Tab.SCREEN_TEXT))
                .bounds(left + 96, top + 26, tabW, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Auctions"), btn -> switchTab(Tab.AUCTIONS))
                .bounds(left + 184, top + 26, tabW, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Timers"), btn -> switchTab(Tab.TIMERS))
                .bounds(left + 272, top + 26, tabW, 20).build());

        int contentY = top + 56;
        JordyConfig.Data cfg = JordyConfig.INSTANCE;

        switch (currentTab) {
            case PAYMENTS -> {
                this.addRenderableWidget(Button.builder(
                        Component.literal("Payment Popups: " + (cfg.paymentAlertsEnabled ? "§aON" : "§cOFF")),
                        btn -> {
                            cfg.paymentAlertsEnabled = !cfg.paymentAlertsEnabled;
                            JordyConfig.save();
                            btn.setMessage(Component.literal("Payment Popups: " + (cfg.paymentAlertsEnabled ? "§aON" : "§cOFF")));
                        }
                ).bounds(left + 14, contentY, 160, 20).build());

                this.addRenderableWidget(Button.builder(
                        Component.literal("Alert Sound: " + (cfg.playPaymentSound ? "§aON" : "§cOFF")),
                        btn -> {
                            cfg.playPaymentSound = !cfg.playPaymentSound;
                            JordyConfig.save();
                            btn.setMessage(Component.literal("Alert Sound: " + (cfg.playPaymentSound ? "§aON" : "§cOFF")));
                        }
                ).bounds(left + 184, contentY, 160, 20).build());

                this.addRenderableWidget(Button.builder(
                        Component.literal("Duration: " + cfg.alertDurationSeconds + "s"),
                        btn -> {
                            cfg.alertDurationSeconds = (cfg.alertDurationSeconds >= 10) ? 3 : cfg.alertDurationSeconds + 1;
                            JordyConfig.save();
                            btn.setMessage(Component.literal("Duration: " + cfg.alertDurationSeconds + "s"));
                        }
                ).bounds(left + 14, contentY + 26, 160, 20).build());

                this.addRenderableWidget(Button.builder(
                        Component.literal("§eTest \"Claude paid you 1\""),
                        btn -> PaymentTracker.triggerPayment("Claude", "1", 1.0)
                ).bounds(left + 184, contentY + 26, 160, 20).build());
            }

            case SCREEN_TEXT -> {
                this.addRenderableWidget(Button.builder(
                        Component.literal("Custom HUD Text: " + (cfg.customTextEnabled ? "§aON" : "§cOFF")),
                        btn -> {
                            cfg.customTextEnabled = !cfg.customTextEnabled;
                            JordyConfig.save();
                            btn.setMessage(Component.literal("Custom HUD Text: " + (cfg.customTextEnabled ? "§aON" : "§cOFF")));
                        }
                ).bounds(left + 14, contentY, 160, 20).build());

                this.addRenderableWidget(Button.builder(
                        Component.literal("Color: " + getCurrentColorName(cfg.customTextColor)),
                        btn -> {
                            cfg.customTextColor = getNextColor(cfg.customTextColor);
                            JordyConfig.save();
                            btn.setMessage(Component.literal("Color: " + getCurrentColorName(cfg.customTextColor)));
                        }
                ).bounds(left + 184, contentY, 160, 20).build());

                textInputBox = new EditBox(this.font, left + 14, contentY + 34, 330, 20, Component.literal("HUD Text"));
                textInputBox.setMaxLength(120);
                textInputBox.setValue(cfg.customHudText);
                this.addRenderableWidget(textInputBox);

                posXBox = new EditBox(this.font, left + 40, contentY + 66, 60, 20, Component.literal("X"));
                posXBox.setValue(String.valueOf(cfg.customTextX));
                this.addRenderableWidget(posXBox);

                posYBox = new EditBox(this.font, left + 135, contentY + 66, 60, 20, Component.literal("Y"));
                posYBox.setValue(String.valueOf(cfg.customTextY));
                this.addRenderableWidget(posYBox);

                this.addRenderableWidget(Button.builder(Component.literal("§aApply & Save Text"), btn -> {
                    cfg.customHudText = textInputBox.getValue();
                    cfg.customTextX = parseIntOrDefault(posXBox.getValue(), cfg.customTextX);
                    cfg.customTextY = parseIntOrDefault(posYBox.getValue(), cfg.customTextY);
                    JordyConfig.save();
                }).bounds(left + 210, contentY + 66, 134, 20).build());
            }

            case AUCTIONS -> {
                auctionItemBox = new EditBox(this.font, left + 14, contentY + 12, 165, 20, Component.literal("Item Name"));
                auctionItemBox.setValue(AuctionTracker.getItemName());
                this.addRenderableWidget(auctionItemBox);

                this.addRenderableWidget(Button.builder(
                        Component.literal(AuctionTracker.isAuctionActive() ? "§cStop Auction" : "§aStart Auction"),
                        btn -> {
                            if (AuctionTracker.isAuctionActive()) {
                                AuctionTracker.stopAuction();
                            } else {
                                AuctionTracker.startAuction(auctionItemBox.getValue(), AuctionTracker.isAccumulateMode());
                            }
                            this.init();
                        }
                ).bounds(left + 186, contentY + 12, 78, 20).build());

                this.addRenderableWidget(Button.builder(Component.literal("Clear Bids"), btn -> {
                    AuctionTracker.clearBids();
                }).bounds(left + 268, contentY + 12, 76, 20).build());

                this.addRenderableWidget(Button.builder(
                        Component.literal("Mode: " + (AuctionTracker.isAccumulateMode() ? "Total Paid" : "Highest Single Bid")),
                        btn -> {
                            AuctionTracker.setAccumulateMode(!AuctionTracker.isAccumulateMode());
                            btn.setMessage(Component.literal("Mode: " + (AuctionTracker.isAccumulateMode() ? "Total Paid" : "Highest Single Bid")));
                        }
                ).bounds(left + 14, contentY + 38, 165, 20).build());

                this.addRenderableWidget(Button.builder(
                        Component.literal("Auction HUD: " + (cfg.auctionHudEnabled ? "§aON" : "§cOFF")),
                        btn -> {
                            cfg.auctionHudEnabled = !cfg.auctionHudEnabled;
                            JordyConfig.save();
                            btn.setMessage(Component.literal("Auction HUD: " + (cfg.auctionHudEnabled ? "§aON" : "§cOFF")));
                        }
                ).bounds(left + 186, contentY + 38, 158, 20).build());
            }

            case TIMERS -> {
                timerLabelBox = new EditBox(this.font, left + 14, contentY + 12, 130, 20, Component.literal("Timer Name"));
                timerLabelBox.setValue("Keyall / Event");
                this.addRenderableWidget(timerLabelBox);

                timerSecondsBox = new EditBox(this.font, left + 150, contentY + 12, 55, 20, Component.literal("Seconds"));
                timerSecondsBox.setValue("60");
                this.addRenderableWidget(timerSecondsBox);

                this.addRenderableWidget(Button.builder(Component.literal("§a+ Add"), btn -> {
                    int secs = parseIntOrDefault(timerSecondsBox.getValue(), 60);
                    String label = timerLabelBox.getValue().isBlank() ? "Timer" : timerLabelBox.getValue();
                    TimerManager.addTimer(label, secs);
                }).bounds(left + 210, contentY + 12, 58, 20).build());

                this.addRenderableWidget(Button.builder(Component.literal("§cClear All"), btn -> {
                    TimerManager.clearTimers();
                }).bounds(left + 272, contentY + 12, 72, 20).build());

                // Quick Preset Buttons
                this.addRenderableWidget(Button.builder(Component.literal("+30s Auction"), btn -> TimerManager.addTimer("Auction", 30))
                        .bounds(left + 14, contentY + 38, 105, 20).build());
                this.addRenderableWidget(Button.builder(Component.literal("+1m Timer"), btn -> TimerManager.addTimer("1 Min", 60))
                        .bounds(left + 125, contentY + 38, 105, 20).build());
                this.addRenderableWidget(Button.builder(Component.literal("+5m KOTH/Event"), btn -> TimerManager.addTimer("Event", 300))
                        .bounds(left + 236, contentY + 38, 108, 20).build());
            }
        }

        // Bottom Close Button
        this.addRenderableWidget(Button.builder(Component.literal("Done"), btn -> this.onClose())
                .bounds(left + (panelW / 2) - 45, top + panelH - 26, 90, 20).build());
    }

    private void switchTab(Tab tab) {
        this.currentTab = tab;
        this.init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int panelW = 360;
        int panelH = 230;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        // Dark Client Panel Background
        graphics.fill(left - 2, top - 2, left + panelW + 2, top + panelH + 2, 0xFF38BDF8);
        graphics.fill(left, top, left + panelW, top + panelH, 0xF00B1120);
        graphics.text(this.font, Component.literal("§b§lJORDY CLIENT §7(Fabric 26.3)"), left + 12, top + 10, 0xFFFFFFFF, true);

        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int contentY = top + 56;
        switch (currentTab) {
            case PAYMENTS -> {
                graphics.text(this.font, Component.literal("§7Recent DonutSMP Payments:"), left + 14, contentY + 56, 0xFFCCCCCC, true);
                List<PaymentTracker.PaymentEntry> history = PaymentTracker.getHistory();
                if (history.isEmpty()) {
                    graphics.text(this.font, Component.literal("§8No payments detected yet."), left + 14, contentY + 70, 0xFF888888, true);
                } else {
                    for (int i = 0; i < Math.min(5, history.size()); i++) {
                        PaymentTracker.PaymentEntry e = history.get(i);
                        graphics.text(this.font, Component.literal("§a+ $" + e.rawAmount() + " §ffrom §b" + e.sender()),
                                left + 14, contentY + 70 + (i * 12), 0xFFFFFFFF, true);
                    }
                }
            }
            case SCREEN_TEXT -> {
                graphics.text(this.font, Component.literal("§7Text to display (supports & color codes):"), left + 14, contentY + 23, 0xFFCCCCCC, true);
                graphics.text(this.font, Component.literal("§7X:"), left + 22, contentY + 72, 0xFFCCCCCC, true);
                graphics.text(this.font, Component.literal("§7Y:"), left + 118, contentY + 72, 0xFFCCCCCC, true);
            }
            case AUCTIONS -> {
                graphics.text(this.font, Component.literal("§7Item being auctioned (tracks /pay & AH bids):"), left + 14, contentY + 1, 0xFFCCCCCC, true);
                AuctionTracker.BidEntry highest = AuctionTracker.getHighestBidder();
                String leader = (highest == null) ? "§8None yet" : "§6" + highest.player() + " §a($" + highest.formattedAmount() + ")";
                graphics.text(this.font, Component.literal("§fHighest Payer: " + leader), left + 14, contentY + 66, 0xFFFFFFFF, true);

                List<AuctionTracker.BidEntry> topBids = AuctionTracker.getTopBidders(4);
                for (int i = 0; i < topBids.size(); i++) {
                    AuctionTracker.BidEntry b = topBids.get(i);
                    graphics.text(this.font, Component.literal("§7#" + (i + 1) + " §f" + b.player() + " - §a$" + b.formattedAmount()),
                            left + 14, contentY + 80 + (i * 11), 0xFFFFFFFF, true);
                }
            }
            case TIMERS -> {
                graphics.text(this.font, Component.literal("§7Label & Seconds:"), left + 14, contentY + 1, 0xFFCCCCCC, true);
                List<TimerManager.CustomTimer> timers = TimerManager.getTimers();
                graphics.text(this.font, Component.literal("§7Active Timers: §f" + timers.size()), left + 14, contentY + 66, 0xFFCCCCCC, true);
                for (int i = 0; i < Math.min(4, timers.size()); i++) {
                    TimerManager.CustomTimer t = timers.get(i);
                    graphics.text(this.font, Component.literal("§b• " + t.label + " §f- " + t.getFormattedTime()),
                            left + 14, contentY + 80 + (i * 11), 0xFFFFFFFF, true);
                }
            }
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private int parseIntOrDefault(String text, int fallback) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private int getNextColor(int current) {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i] == current) return COLORS[(i + 1) % COLORS.length];
        }
        return COLORS[0];
    }

    private String getCurrentColorName(int color) {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i] == color) return COLOR_NAMES[i];
        }
        return "Custom";
    }
}
