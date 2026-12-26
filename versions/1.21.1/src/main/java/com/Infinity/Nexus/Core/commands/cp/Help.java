package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class Help {

    public static int help(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        List<Component> lores =
                List.of(Component.literal(InfinityNexusCore.PREFIX + "Usable Commandos Help"),
                        Component.literal("§f├ §e// wand §bObtem a ferramenta de edição"),
                        Component.literal("§f├ §e// set <target> §bSeta o bloco escolhido em toda a area selecionada"),
                        Component.literal("§f├ §e// replace <from> <to> §bTroca todos os blocos escolhidos da area selecionada pelos novos blocos escolhidos"),
                        Component.literal("§f├ §e// copy §bCopia toda a area selecionada §eFiltros §f[§b-a = Ar, -b = BE, -w = Fluids§f]"),
                        Component.literal("§f├ §e// rotate §bRotaciona a area copiada ou uma schematic carreagada nos angulos §f[§b90, 180 270§f]"),
                        Component.literal("§f├ §e// paste §bCola uma area copiada ou uma schematic carregada §eFiltros §f[§b-a = Ar, -b = BE, -w = Fluids§f]"),
                        Component.literal("§f├ §e// undo §bDesfaz uma ação §f[§bReplace, Paste, Set§f]"),
                        Component.literal("§f├ §e// schematic save <name> §bCarrega uma schematic .nbt"),
                        Component.literal("§f├ §e// schematic list §bLista todas as schematics na pasta"),
                        Component.literal("§f├ §e// clear §bLimpa a area copiada da menoria"),
                        Component.literal("§f├ §e// clear history §bLimpa todo o historico do /undo"),
                        Component.literal("§f└ §e// help §bMostra estes comandos")
                );

        for (Component lore : lores){
            player.sendSystemMessage(lore);
        }

        return 1;
    }
}
