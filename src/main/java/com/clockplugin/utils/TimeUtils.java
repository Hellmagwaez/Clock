package com.clockplugin.utils;

public class TimeUtils {

    public static String getFormattedTime(long worldTime) {
        long time = worldTime % 24000;
        long hours = ((time / 1000) + 6) % 24;
        long minutes = (time % 1000) * 60 / 1000;

        return String.format("%02d:%02d", hours, minutes);
    }

    public static String getTimeUntilNight(long worldTime) {
        long time = worldTime % 24000;

        long nightStart = 13000;

        long ticksUntilNight;
        if (time < nightStart) {
            ticksUntilNight = nightStart - time;
        } else {
            ticksUntilNight = (24000 - time) + nightStart;
        }

        long hours = ticksUntilNight / 1000;
        long minutes = (ticksUntilNight % 1000) * 60 / 1000;

        if (hours > 0) {
            return String.format("%d ч. %d мин.", hours, minutes);
        } else {
            return String.format("%d мин.", minutes);
        }
    }

    public static boolean isNight(long worldTime) {
        long time = worldTime % 24000;
        return time >= 13000 && time < 23000;
    }
}
