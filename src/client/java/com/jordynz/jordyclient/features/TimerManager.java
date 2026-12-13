package com.jordynz.jordyclient.features;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TimerManager {
    public static class CustomTimer {
        public final String label;
        public long endTimeMillis;
        public final long durationMillis;
        public boolean paused;
        public long remainingWhenPaused;

        public CustomTimer(String label, int seconds) {
            this.label = label;
            this.durationMillis = seconds * 1000L;
            this.endTimeMillis = System.currentTimeMillis() + this.durationMillis;
        }

        public long getRemainingMillis() {
            if (paused) return remainingWhenPaused;
            return Math.max(0L, endTimeMillis - System.currentTimeMillis());
        }

        public void togglePause() {
            if (!paused) {
                remainingWhenPaused = getRemainingMillis();
                paused = true;
            } else {
                endTimeMillis = System.currentTimeMillis() + remainingWhenPaused;
                paused = false;
            }
        }

        public String getFormattedTime() {
            long totalSec = (getRemainingMillis() + 999) / 1000;
            long mins = totalSec / 60;
            long secs = totalSec % 60;
            return String.format("%02d:%02d", mins, secs);
        }
    }

    private static final List<CustomTimer> TIMERS = new ArrayList<>();

    public static void addTimer(String label, int seconds) {
        TIMERS.add(new CustomTimer(label, Math.max(1, seconds)));
    }

    public static void clearTimers() {
        TIMERS.clear();
    }

    public static List<CustomTimer> getTimers() {
        return TIMERS;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        Iterator<CustomTimer> it = TIMERS.iterator();
        while (it.hasNext()) {
            CustomTimer timer = it.next();
            if (!timer.paused && timer.getRemainingMillis() <= 0) {
                if (mc.player != null) {
                    mc.player.displayClientMessage(
                            Component.literal("§b[Jordy Client] §aTimer finished: §f" + timer.label),
                            false
                    );
                    mc.player.playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.0f, 1.5f);
                }
                it.remove();
            }
        }
    }
}
