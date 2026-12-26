package com.Infinity.Nexus.Core.utils;


import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;

public class ProgressUtils {
    public static int setMaxProgress(int machineLevel, int recipeDuration, RestrictedItemStackHandler itemHandler, int[] UPGRADE_SLOTS, int minimum_tick) {
        int halfDuration = recipeDuration / 2;
        int speedReduction = halfDuration / 16;
        int speed = ModUtils.getSpeed(itemHandler, UPGRADE_SLOTS);

        int reducedDuration = speed * speedReduction;
        int reducedLevel = machineLevel * (halfDuration / 8);
        recipeDuration = recipeDuration - reducedDuration - reducedLevel;

        return Math.max(recipeDuration, minimum_tick);
    }
}
