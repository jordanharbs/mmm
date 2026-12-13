package com.jordynz.jordyclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class JordyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("jordyclient.json");

    public static Data INSTANCE = new Data();

    public static class Data {
        public boolean paymentAlertsEnabled = true;
        public boolean playPaymentSound = true;
        public int alertDurationSeconds = 5;

        public boolean customTextEnabled = true;
        public String customHudText = "Jordy Client | DonutSMP";
        public int customTextX = 10;
        public int customTextY = 10;
        public int customTextColor = 0xFF55FFFF;

        public boolean auctionHudEnabled = true;
        public int auctionHudX = 10;
        public int auctionHudY = 30;

        public boolean timerHudEnabled = true;
        public int timerHudX = 10;
        public int timerHudY = 95;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                Data loaded = GSON.fromJson(reader, Data.class);
                if (loaded != null) INSTANCE = loaded;
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
