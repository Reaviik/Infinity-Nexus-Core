package com.Infinity.Nexus.Core.utils;


import net.neoforged.neoforge.items.ItemStackHandler;

public class ProgressUtils {
    public static int setMaxProgress(int machineLevel, int recipeDuration, ItemStackHandler itemHandler, int[] UPGRADE_SLOTS, int minimum_tick) {
        int halfDuration = recipeDuration / 2;
        int speedReduction = halfDuration / 16;
        int speed = ModUtils.getSpeed(itemHandler, UPGRADE_SLOTS);

        int reducedDuration = speed * speedReduction;
        int reducedLevel = machineLevel * (halfDuration / 8);
        recipeDuration = recipeDuration - reducedDuration - reducedLevel;

        return Math.max(recipeDuration, minimum_tick);
    }
}
