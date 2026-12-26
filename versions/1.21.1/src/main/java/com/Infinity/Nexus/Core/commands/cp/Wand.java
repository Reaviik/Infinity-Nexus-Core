package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.component.CoreDataComponents;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class Wand {

    public static int give(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        ServerLevel serverLevel = context.getSource().getLevel();
        Vec3 pos = context.getSource().getPosition();
        ItemStack wand = new ItemStack(Items.GOLDEN_AXE);
        wand.set(CoreDataComponents.GOLDEN_AXE_EDITOR, true);
        wand.set(DataComponents.CUSTOM_NAME, Component.literal(InfinityNexusCore.PREFIX + "Axe Editor"));
        ItemLore lore = new ItemLore(
                List.of(Component.literal("§bLeft Click §ato set §eFirst Position"),
                        Component.literal("§bRight Click §ato set §eSecond Position"),
                        Component.literal("§f├ §e// set <target>"),
                        Component.literal("§f├ §e// replace <from> <to>"),
                        Component.literal("§f├ §e// copy §f[§b-a, -b, -w§f]"),
                        Component.literal("§f├ §e// rotate §f[§b90, 180 270§f]"),
                        Component.literal("§f├ §e// paste §f[§b-a, -b, -w§f]"),
                        Component.literal("§f├ §e// undo"),
                        Component.literal("§f├ §e// schematic save <name>"),
                        Component.literal("§f├ §e// schematic list"),
                        Component.literal("§f├ §e// clear"),
                        Component.literal("§f└ §e// help")
                )
        );
        wand.set(DataComponents.LORE, lore);
        ItemEntity axeEditor = new ItemEntity(serverLevel,pos.x, pos.y, pos.z, wand);
        serverLevel.addFreshEntity(axeEditor);

        return 1;
    }
}
