package com.jordynz.jordyclient.gui;

import com.jordynz.jordyclient.config.JordyConfig;
import com.jordynz.jordyclient.features.AuctionTracker;
import com.jordynz.jordyclient.features.PaymentTracker;
import com.jordynz.jordyclient.features.TimerManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;

public class JordyHudOverlay {

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;

        Font font = mc.font;
        JordyConfig.Data cfg = JordyConfig.INSTANCE;
        int screenWidth = graphics.guiWidth();

        // 1. Payment Popup Banner (Top-Center)
        PaymentTracker.PaymentEntry banner = PaymentTracker.getActiveBanner();
        if (cfg.paymentAlertsEnabled && banner != null) {
            String title = "PAYMENT RECEIVED!";
            String detail = banner.sender() + " paid you $" + banner.rawAmount();

            int boxW = Math.max(font.width(title), font.width(detail)) + 28;
            int boxH = 34;
            int x = (screenWidth - boxW) / 2;
            int y = 14;

            graphics.fill(x - 2, y - 2, x + boxW + 2, y + boxH + 2, 0xFF22C55E);
            graphics.fill(x, y, x + boxW, y + boxH, 0xE6111827);

            float pct = Math.min(1.0f, PaymentTracker.getBannerRemainingMillis() / (cfg.alertDurationSeconds * 1000.0f));
            graphics.fill(x, y + boxH - 2, x + (int) (boxW * pct), y + boxH, 0xFF4ADE80);

            graphics.text(font, Component.literal(title), x + (boxW - font.width(title)) / 2, y + 6, 0xFF4ADE80, true);
            graphics.text(font, Component.literal(detail), x + (boxW - font.width(detail)) / 2, y + 18, 0xFFFFFFFF, true);
        }

        // 2. Custom On-Screen Text
        if (cfg.customTextEnabled && cfg.customHudText != null && !cfg.customHudText.isEmpty()) {
            String formatted = cfg.customHudText.replace("&", "§");
            graphics.text(font, Component.literal(formatted), cfg.customTextX, cfg.customTextY, cfg.customTextColor, true);
        }

        // 3. Auction Leaderboard HUD
        if (cfg.auctionHudEnabled && AuctionTracker.isAuctionActive()) {
            List<AuctionTracker.BidEntry> top = AuctionTracker.getTopBidders(5);
            int ax = cfg.auctionHudX;
            int ay = cfg.auctionHudY;
            int width = 155;
            int height = 22 + Math.max(1, top.size()) * 11;

            graphics.fill(ax, ay, ax + width, ay + height, 0xB80F172A);
            graphics.fill(ax, ay, ax + width, ay + 2, 0xFFFACC15);
            graphics.text(font, Component.literal("§e§lAUCTION: §f" + AuctionTracker.getItemName()), ax + 5, ay + 5, 0xFFFFFFFF, true);

            if (top.isEmpty()) {
                graphics.text(font, Component.literal("§7Waiting for payments/bids..."), ax + 5, ay + 18, 0xFFAAAAAA, true);
            } else {
                for (int i = 0; i < top.size(); i++) {
                    AuctionTracker.BidEntry entry = top.get(i);
                    String prefix = (i == 0) ? "§6#1 " : "§7#" + (i + 1) + " ";
                    String line = prefix + "§f" + entry.player() + " §a$" + entry.formattedAmount();
                    graphics.text(font, Component.literal(line), ax + 5, ay + 18 + (i * 11), 0xFFFFFFFF, true);
                }
            }
        }

        // 4. Active Timers HUD
        List<TimerManager.CustomTimer> timers = TimerManager.getTimers();
        if (cfg.timerHudEnabled && !timers.isEmpty()) {
            int tx = cfg.timerHudX;
            int ty = cfg.timerHudY;
            int width = 140;
            int height = 18 + timers.size() * 11;

            graphics.fill(tx, ty, tx + width, ty + height, 0xB80F172A);
            graphics.fill(tx, ty, tx + width, ty + 2, 0xFF38BDF8);
            graphics.text(font, Component.literal("§b§lTIMERS"), tx + 5, ty + 5, 0xFFFFFFFF, true);

            for (int i = 0; i < timers.size(); i++) {
                TimerManager.CustomTimer t = timers.get(i);
                String status = t.paused ? " §e[PAUSED]" : "";
                String line = "§f" + t.label + ": §b" + t.getFormattedTime() + status;
                graphics.text(font, Component.literal(line), tx + 5, ty + 17 + (i * 11), 0xFFFFFFFF, true);
            }
        }
    }
}
