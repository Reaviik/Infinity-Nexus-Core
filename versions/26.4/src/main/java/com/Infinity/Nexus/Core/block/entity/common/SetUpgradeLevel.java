package com.Infinity.Nexus.Core.block.entity.common;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SetUpgradeLevel {

    public static void setUpgradeLevel(ItemStack itemStack, Player player, BlockEntity blockEntity,
                                       int[] UPGRADE_SLOTS, RestrictedItemStackHandler itemHandler) {

        for (int slot : UPGRADE_SLOTS) {
            // Verifica se o slot está vazio
            if (itemHandler.getItem(slot).isEmpty()) {
                // Cria uma cópia do item com quantidade 1
                ItemStack stack = itemStack.copy();
                stack.setCount(1);

                // Insere o item no slot
                itemHandler.setItem(slot, stack);

                if (!player.isCreative()) {
                    player.getMainHandItem().shrink(1);
                }

                // Marca o block entity como modificado
                blockEntity.setChanged();

                // Sai do loop após inserir com sucesso
                break;
            }
        }
    }
}