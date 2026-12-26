package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class Clear {
    public static int clear(CommandContext<CommandSourceStack> context) {
        return Execute(context, false);
    }

    public static int history(CommandContext<CommandSourceStack> context) {
        return Execute(context, true);
    }

    private static int Execute(CommandContext<CommandSourceStack> context, boolean clearHistory) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String playerName = player.getName().getString();
        if (clearHistory){
            CopyPaste.playerHistory.remove(playerName);
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aCleared all your §eundo history §adata"));
            return 1;
        }
        CopyPaste.playerSessions.remove(playerName);
        CopyPaste.playerPos1.remove(playerName);
        CopyPaste.playerPos2.remove(playerName);

        player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aCleared all your §ecopy/paste §adata"));
        return 1;
    }
}
