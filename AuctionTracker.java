package com.jordynz.jordyclient.features;

import java.text.DecimalFormat;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class AuctionTracker {
    private static final DecimalFormat FORMAT = new DecimalFormat("#,###.##");
    // Matches DonutSMP AH chat lines like: "[AH] Player bid $50,000 on ..." or "Player placed a bid of 50k"
    private static final Pattern AH_BID_PATTERN = Pattern.compile(
            "([A-Za-z0-9_]{3,16})\\s+(?:bid|placed a bid of)\\s+\\$?([0-9,.]+[kKmMbBtT]?)",
            Pattern.CASE_INSENSITIVE
    );

    public record BidEntry(String player, double amount, String formattedAmount) {}

    private static boolean auctionActive = false;
    private static String itemName = "Item";
    private static boolean accumulateMode = false; // false = highest single bid, true = total paid
    private static final Map<String, Double> BIDS = new LinkedHashMap<>();

    public static void startAuction(String item, boolean accumulate) {
        BIDS.clear();
        itemName = (item == null || item.isBlank()) ? "Item" : item;
        accumulateMode = accumulate;
        auctionActive = true;
    }

    public static void stopAuction() {
        auctionActive = false;
    }

    public static void clearBids() {
        BIDS.clear();
    }

    public static boolean isAuctionActive() {
        return auctionActive;
    }

    public static String getItemName() {
        return itemName;
    }

    public static boolean isAccumulateMode() {
        return accumulateMode;
    }

    public static void setAccumulateMode(boolean accumulate) {
        accumulateMode = accumulate;
    }

    public static void onChatMessage(String cleanMessage) {
        if (!auctionActive) return;
        Matcher m = AH_BID_PATTERN.matcher(cleanMessage);
        if (m.find()) {
            String player = m.group(1);
            String raw = m.group(2);
            double val = PaymentTracker.parseAmount(raw);
            if (val > 0) recordBid(player, raw, val);
        }
    }

    public static void recordBid(String player, String rawAmount, double amount) {
        if (!auctionActive || amount <= 0) return;
        if (accumulateMode) {
            BIDS.merge(player, amount, Double::sum);
        } else {
            BIDS.merge(player, amount, Math::max);
        }
    }

    public static List<BidEntry> getTopBidders(int limit) {
        return BIDS.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(e -> new BidEntry(e.getKey(), e.getValue(), FORMAT.format(e.getValue())))
                .collect(Collectors.toList());
    }

    public static BidEntry getHighestBidder() {
        List<BidEntry> top = getTopBidders(1);
        return top.isEmpty() ? null : top.get(0);
    }
}
