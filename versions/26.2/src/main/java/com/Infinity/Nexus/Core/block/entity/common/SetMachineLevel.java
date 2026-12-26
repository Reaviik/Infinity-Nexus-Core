package com.Infinity.Nexus.Core.block.entity.common;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import com.Infinity.Nexus.Core.utils.SoundUtils;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SetMachineLevel {

    public static void setMachineLevel(ItemStack itemStack, Player player, BlockEntity blockEntity,
                                       int COMPONENT_SLOT, RestrictedItemStackHandler itemHandler) {

        // Verifica se o slot está vazio
        if (itemHandler.getItem(COMPONENT_SLOT).isEmpty()) {
            // Insere o item no slot
            ItemStack toInsert = itemStack.copy();
            toInsert.setCount(1);

            itemHandler.setItem(COMPONENT_SLOT, toInsert);

            if (!player.isCreative()) {
                player.getMainHandItem().shrink(1);
            }

        } else {
            // Obtém o item atual do slot
            ItemStack currentItem = itemHandler.getItem(COMPONENT_SLOT).copy();
            ItemStack newItem = itemStack.copy();
            newItem.setCount(1);

            // Remove o item atual e insere o novo
            itemHandler.setItem(COMPONENT_SLOT, newItem);

            if (!player.isCreative()) {
                player.getMainHandItem().shrink(1);
            }

            // Spawna o item antigo no mundo
            if (blockEntity.getLevel() != null && !currentItem.isEmpty()) {
                ItemEntity itemEntity = new ItemEntity(
                        blockEntity.getLevel(),
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        currentItem
                );
                blockEntity.getLevel().addFreshEntity(itemEntity);
            }
        }

        blockEntity.setChanged();
        SoundUtils.playSound(
                blockEntity.getLevel(),
                blockEntity.getBlockPos(),
                SoundSource.BLOCKS,
                SoundEvents.ARMOR_EQUIP_NETHERITE.value(),
                0.1f,
                1.0f
        );
    }
}