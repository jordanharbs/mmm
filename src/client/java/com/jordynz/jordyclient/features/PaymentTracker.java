package com.jordynz.jordyclient.features;

import com.jordynz.jordyclient.config.JordyConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PaymentTracker {
    // Matches "Claude paid you 1", "Claude paid you $500", "Claude paid you 2.5M", etc.
    private static final Pattern PAID_YOU_PATTERN = Pattern.compile(
            "(?:^|\\s)([A-Za-z0-9_]{3,16})\\s+paid\\s+you\\s+\\$?([0-9,.]+[kKmMbBtT]?)",
            Pattern.CASE_INSENSITIVE
    );

    public record PaymentEntry(String sender, String rawAmount, double numericValue, long timestamp) {}

    private static final List<PaymentEntry> HISTORY = new ArrayList<>();
    private static PaymentEntry activeBanner = null;
    private static long bannerExpireTime = 0L;

    public static void onChatMessage(String cleanMessage) {
        if (!JordyConfig.INSTANCE.paymentAlertsEnabled) return;

        Matcher matcher = PAID_YOU_PATTERN.matcher(cleanMessage);
        if (matcher.find()) {
            String sender = matcher.group(1);
            String amountStr = matcher.group(2);
            double numeric = parseAmount(amountStr);
            triggerPayment(sender, amountStr, numeric);
        }
    }

    public static void triggerPayment(String sender, String rawAmount, double numericValue) {
        PaymentEntry entry = new PaymentEntry(sender, rawAmount, numericValue, System.currentTimeMillis());
        HISTORY.add(0, entry);
        if (HISTORY.size() > 25) HISTORY.remove(HISTORY.size() - 1);

        activeBanner = entry;
        bannerExpireTime = System.currentTimeMillis() + (JordyConfig.INSTANCE.alertDurationSeconds * 1000L);

        // Also record into AuctionTracker if an auction session is running
        AuctionTracker.recordBid(sender, rawAmount, numericValue);

        Minecraft mc = Minecraft.getInstance();
        if (JordyConfig.INSTANCE.playPaymentSound && mc.player != null) {
            mc.execute(() -> mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0f, 1.2f));
        }
    }

    public static void tick() {
        if (activeBanner != null && System.currentTimeMillis() > bannerExpireTime) {
            activeBanner = null;
        }
    }

    public static PaymentEntry getActiveBanner() {
        return activeBanner;
    }

    public static long getBannerRemainingMillis() {
        return Math.max(0L, bannerExpireTime - System.currentTimeMillis());
    }

    public static List<PaymentEntry> getHistory() {
        return HISTORY;
    }

    public static double parseAmount(String raw) {
        try {
            String s = raw.replace(",", "").replace("$", "").trim().toLowerCase();
            double multiplier = 1.0;
            if (s.endsWith("k")) { multiplier = 1_000.0; s = s.substring(0, s.length() - 1); }
            else if (s.endsWith("m")) { multiplier = 1_000_000.0; s = s.substring(0, s.length() - 1); }
            else if (s.endsWith("b")) { multiplier = 1_000_000_000.0; s = s.substring(0, s.length() - 1); }
            else if (s.endsWith("t")) { multiplier = 1_000_000_000_000.0; s = s.substring(0, s.length() - 1); }
            return Double.parseDouble(s) * multiplier;
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
