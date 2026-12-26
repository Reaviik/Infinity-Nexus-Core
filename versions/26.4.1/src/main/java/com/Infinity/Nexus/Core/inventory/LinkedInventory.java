package com.Infinity.Nexus.Core.inventory;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import com.Infinity.Nexus.Core.utils.ModUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;

import java.util.concurrent.atomic.AtomicBoolean;

public class LinkedInventory {

    /**
     * Insere um item em um inventário vinculado
     * @param name String de configuração no formato "{x=0,y=0,z=0,face=up}"
     * @param level O nível do mundo
     * @param stack O item a ser inserido
     * @param itemHandler O handler da máquina origem
     * @param OUTPUT_SLOT Slots de saída da máquina origem
     * @return true se conseguiu inserir, false caso contrário
     */
    public static boolean insertItem(String name, Level level, ItemStack stack, RestrictedItemStackHandler itemHandler, int[] OUTPUT_SLOT) {
        AtomicBoolean success = new AtomicBoolean(false);

        // Parse da string de configuração
        String[] parts = name.substring(1, name.length() - 1).split(",");
        int xl = 0, yl = 0, zl = 0;
        String facel = "up";

        for (String part : parts) {
            String[] keyValue = part.split("=");
            if (keyValue.length != 2) continue;

            String key = keyValue[0].trim();
            String value = keyValue[1].trim();

            switch (key) {
                case "x" -> xl = Integer.parseInt(value);
                case "y" -> yl = Integer.parseInt(value);
                case "z" -> zl = Integer.parseInt(value);
                case "face" -> facel = value;
            }
        }

        BlockPos pos = new BlockPos(xl, yl, zl);
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity != null && canLink(blockEntity)) {
            Direction face = getLinkedSide(facel);

            // Obtém o capability do bloco
            var targetHandler = level.getCapability(Capabilities.Item.BLOCK, pos, face);

            if (targetHandler instanceof RestrictedItemStackHandler targetInventory) {
                // Primeiro tenta inserir o item diretamente
                ItemStack remaining = tryInsertItem(targetInventory, stack, face);
                if (remaining.isEmpty()) {
                    success.set(true);
                }

                // Se não conseguiu inserir tudo, tenta transferir dos slots de saída
                if (!success.get()) {
                    for (int outputSlot : OUTPUT_SLOT) {
                        ItemStack outputItem = itemHandler.getItem(outputSlot);
                        if (!outputItem.isEmpty()) {
                            ItemStack transferred = tryInsertItem(targetInventory, outputItem.copy(), face);
                            if (!transferred.isEmpty()) {
                                // Remove o item do slot de saída
                                itemHandler.removeItem(outputSlot, outputItem.getCount());
                                success.set(true);
                                break;
                            }
                        }
                    }
                }
            }
        }
        return success.get();
    }

    /**
     * Tenta inserir um item no inventário destino
     * @param targetHandler O handler destino
     * @param stack O item a ser inserido
     * @param face A direção pela qual está inserindo
     * @return O que não foi inserido (ItemStack.EMPTY se tudo foi inserido)
     */
    private static ItemStack tryInsertItem(RestrictedItemStackHandler targetHandler,
                                           ItemStack stack, Direction face) {
        if (stack.isEmpty()) return stack;

        ItemStack remaining = stack.copy();

        // Primeiro tenta inserir no slot mais adequado
        for (int slot = 0; slot < targetHandler.getContainerSize() && !remaining.isEmpty(); slot++) {
            // Verifica se pode inserir através da face
            if (!targetHandler.canPlaceItemThroughFace(slot, remaining, face)) {
                continue;
            }

            // Verifica se o slot aceita o item
            if (!targetHandler.canPlaceItem(slot, remaining)) {
                continue;
            }

            ItemStack currentStack = targetHandler.getItem(slot);
            int maxStack = Math.min(targetHandler.getMaxStackSize(), remaining.getMaxStackSize());
            int space = maxStack - currentStack.getCount();

            if (space <= 0) continue;

            int toInsert = Math.min(remaining.getCount(), space);

            if (currentStack.isEmpty()) {
                targetHandler.setItem(slot, remaining.copyWithCount(toInsert));
            } else {
                currentStack.grow(toInsert);
            }

            remaining.shrink(toInsert);
            targetHandler.setChanged();
        }

        return remaining;
    }

    /**
     * Tenta inserir um item em um slot específico
     */
    private static ItemStack tryInsertItemIntoSlot(RestrictedItemStackHandler targetHandler,
                                                   int slot, ItemStack stack, Direction face) {
        if (stack.isEmpty()) return stack;
        if (slot < 0 || slot >= targetHandler.getContainerSize()) return stack;

        // Verifica se pode inserir através da face
        if (!targetHandler.canPlaceItemThroughFace(slot, stack, face)) {
            return stack;
        }

        // Verifica se o slot aceita o item
        if (!targetHandler.canPlaceItem(slot, stack)) {
            return stack;
        }

        ItemStack currentStack = targetHandler.getItem(slot);
        int maxStack = Math.min(targetHandler.getMaxStackSize(), stack.getMaxStackSize());
        int space = maxStack - currentStack.getCount();

        if (space <= 0) return stack;

        int toInsert = Math.min(stack.getCount(), space);

        if (currentStack.isEmpty()) {
            targetHandler.setItem(slot, stack.copyWithCount(toInsert));
        } else {
            currentStack.grow(toInsert);
        }

        targetHandler.setChanged();

        return stack.getCount() > toInsert ?
                stack.copyWithCount(stack.getCount() - toInsert) :
                ItemStack.EMPTY;
    }

    /**
     * Extrai um item de um slot específico
     */
    private static ItemStack extractItem(RestrictedItemStackHandler handler, int slot, int amount) {
        if (slot < 0 || slot >= handler.getContainerSize() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        return handler.removeItem(slot, amount);
    }

    /**
     * Verifica se pode vincular ao block entity
     */
    private static boolean canLink(BlockEntity blockEntity) {
        // Verifica se a distância é menor que 10 blocos
        BlockPos pos = blockEntity.getBlockPos();
        return pos.distSqr(pos) < 100;
    }

    /**
     * Converte string para Direction
     */
    private static Direction getLinkedSide(String side) {
        return switch (side.toLowerCase()) {
            case "down" -> Direction.DOWN;
            case "north" -> Direction.NORTH;
            case "south" -> Direction.SOUTH;
            case "west" -> Direction.WEST;
            case "east" -> Direction.EAST;
            default -> Direction.UP;
        };
    }


    /**
     * Insere item em um handler específico sem verificação de face
     */
    public static boolean insertItemDirect(RestrictedItemStackHandler targetHandler,
                                           ItemStack stack) {
        if (stack.isEmpty() || targetHandler == null) return false;

        ItemStack remaining = stack.copy();
        for (int slot = 0; slot < targetHandler.getContainerSize() && !remaining.isEmpty(); slot++) {
            if (!targetHandler.canPlaceItem(slot, remaining)) continue;

            ItemStack currentStack = targetHandler.getItem(slot);
            int space = targetHandler.getMaxStackSize() - currentStack.getCount();
            if (space <= 0) continue;

            int toInsert = Math.min(remaining.getCount(), space);
            if (currentStack.isEmpty()) {
                targetHandler.setItem(slot, remaining.copyWithCount(toInsert));
            } else {
                currentStack.grow(toInsert);
            }
            remaining.shrink(toInsert);
            targetHandler.setChanged();
        }

        return remaining.isEmpty();
    }

    /**
     * Extrai item de um handler específico
     */
    public static ItemStack extractItemDirect(RestrictedItemStackHandler handler,
                                              int slot, int amount) {
        if (handler == null || slot < 0 || slot >= handler.getContainerSize()) {
            return ItemStack.EMPTY;
        }
        return handler.removeItem(slot, amount);
    }

    /**
     * Verifica se um handler contém um item específico
     */
    public static boolean containsItem(RestrictedItemStackHandler handler, ItemStack stack) {
        if (handler == null || stack.isEmpty()) return false;

        for (int slot = 0; slot < handler.getContainerSize(); slot++) {
            ItemStack slotStack = handler.getItem(slot);
            if (!slotStack.isEmpty() && ItemStack.isSameItemSameComponents(slotStack, stack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Conta quantos itens de um tipo existem no handler
     */
    public static int countItem(RestrictedItemStackHandler handler, ItemStack stack) {
        if (handler == null || stack.isEmpty()) return 0;

        int count = 0;
        for (int slot = 0; slot < handler.getContainerSize(); slot++) {
            ItemStack slotStack = handler.getItem(slot);
            if (!slotStack.isEmpty() && ItemStack.isSameItemSameComponents(slotStack, stack)) {
                count += slotStack.getCount();
            }
        }
        return count;
    }
}