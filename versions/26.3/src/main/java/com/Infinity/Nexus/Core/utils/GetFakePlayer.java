package com.Infinity.Nexus.Core.utils;

import com.Infinity.Nexus.Core.fakePlayer.IFFakePlayer;
import net.minecraft.server.level.ServerLevel;

public class GetFakePlayer {
    private static IFFakePlayer fakePlayer = null;

    public static IFFakePlayer get(ServerLevel level) {
        return fakePlayer == null ? fakePlayer = new IFFakePlayer(level) : fakePlayer;
    }

    public static void resetFakePlayer() {
        fakePlayer = null;
    }
}
