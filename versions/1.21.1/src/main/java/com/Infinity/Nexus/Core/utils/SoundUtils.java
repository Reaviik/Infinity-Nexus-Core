package com.Infinity.Nexus.Core.utils;

import com.Infinity.Nexus.Core.utils.ModUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;

public class SoundUtils {
    public static void playSoundHideoutMuffler(Level level, BlockPos worldPosition, ItemStackHandler itemHandler, int[] outputSlot, SoundEvent soundEvent) {
        if (ModUtils.getMuffler(itemHandler, outputSlot) < 1) {
            level.playSound(null, worldPosition, soundEvent, SoundSource.BLOCKS, 0.3f, 1.0f);
        }
    }

    public static void playSound(Level level, BlockPos worldPosition, SoundSource soundSource, SoundEvent soundEvent, float volume, float pitch) {
            level.playSound(null, worldPosition, soundEvent, soundSource, volume, pitch);
    }
}
