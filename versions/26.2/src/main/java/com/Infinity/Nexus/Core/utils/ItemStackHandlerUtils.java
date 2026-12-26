package com.Infinity.Nexus.Core.utils;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

public class ItemStackHandlerUtils {

    /**
     * Verifica se pode inserir um item e quantidade no slot de saída
     */
    public static boolean canInsertItemAndAmountIntoOutputSlot(Item item, int count, int outputSlot, RestrictedItemStackHandler itemHandler) {
        ItemStack currentStack = itemHandler.getItem(outputSlot);
        boolean itemValid = currentStack.isEmpty() || currentStack.getItem() == item;
        boolean countValid = (currentStack.getCount() + count) <= currentStack.getMaxStackSize();
        return currentStack.isEmpty() || (itemValid && countValid);
    }

    /**
     * Define um stack em um slot específico
     */
    public static void setStackInSlot(int slot, ItemStack stack, RestrictedItemStackHandler itemHandler) {
        if (slot >= 0 && slot < itemHandler.getContainerSize()) {
            itemHandler.setItem(slot, stack);
        }
    }

    /**
     * Extrai um item de um slot
     */
    public static ItemStack extractItem(int slot, int count, boolean simulate, RestrictedItemStackHandler itemHandler) {
        if (slot < 0 || slot >= itemHandler.getContainerSize() || count <= 0) {
            return ItemStack.EMPTY;
        }

        ItemStack currentStack = itemHandler.getItem(slot);
        if (currentStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int amountToExtract = Math.min(count, currentStack.getCount());
        if (!simulate) {
            return itemHandler.removeItem(slot, amountToExtract);
        }

        return currentStack.copyWithCount(amountToExtract);
    }

    /**
     * Insere um item no primeiro slot disponível
     * @return Quantidade inserida
     */
    public static int insertItem(ItemStack stack, boolean simulate, RestrictedItemStackHandler itemHandler) {
        if (stack.isEmpty()) {
            return 0;
        }

        int totalInserted = 0;
        ItemStack remaining = stack.copy();

        for (int slot = 0; slot < itemHandler.getContainerSize() && !remaining.isEmpty(); slot++) {
            ItemStack currentStack = itemHandler.getItem(slot);

            if (currentStack.isEmpty() ||
                    (ItemStack.isSameItemSameComponents(currentStack, remaining) &&
                            currentStack.getCount() < currentStack.getMaxStackSize())) {

                int space = currentStack.isEmpty() ?
                        Math.min(currentStack.getMaxStackSize(), remaining.getMaxStackSize()) :
                        currentStack.getMaxStackSize() - currentStack.getCount();

                int toInsert = Math.min(remaining.getCount(), space);

                if (toInsert > 0) {
                    if (!simulate) {
                        if (currentStack.isEmpty()) {
                            itemHandler.setItem(slot, remaining.copyWithCount(toInsert));
                        } else {
                            currentStack.grow(toInsert);
                        }
                        itemHandler.setChanged();
                    }

                    remaining.shrink(toInsert);
                    totalInserted += toInsert;
                }
            }
        }

        return totalInserted;
    }

    /**
     * Insere um item em um slot específico
     * @return O que não foi inserido (ItemStack.EMPTY se tudo foi inserido)
     */
    public static ItemStack insertItemIntoSlot(int slot, ItemStack stack, boolean simulate, RestrictedItemStackHandler itemHandler) {
        if (slot < 0 || slot >= itemHandler.getContainerSize() || stack.isEmpty()) {
            return stack;
        }

        ItemStack currentStack = itemHandler.getItem(slot);

        if (!currentStack.isEmpty() && !ItemStack.isSameItemSameComponents(currentStack, stack)) {
            return stack;
        }

        int maxStackSize = Math.min(itemHandler.getMaxStackSize(), stack.getMaxStackSize());
        int spaceAvailable = maxStackSize - currentStack.getCount();

        if (spaceAvailable <= 0) {
            return stack;
        }

        int amountToInsert = Math.min(stack.getCount(), spaceAvailable);

        if (!simulate) {
            if (currentStack.isEmpty()) {
                itemHandler.setItem(slot, stack.copyWithCount(amountToInsert));
            } else {
                currentStack.grow(amountToInsert);
            }
            itemHandler.setChanged();
        }

        if (amountToInsert >= stack.getCount()) {
            return ItemStack.EMPTY;
        }

        return stack.copyWithCount(stack.getCount() - amountToInsert);
    }

    /**
     * Insere um item em um slot específico com validação de automação
     * @return O que não foi inserido (ItemStack.EMPTY se tudo foi inserido)
     */
    public static ItemStack insertItemIntoSlotAutomation(int slot, ItemStack stack, Direction direction, boolean simulate, RestrictedItemStackHandler itemHandler) {
        if (slot < 0 || slot >= itemHandler.getContainerSize() || stack.isEmpty()) {
            return stack;
        }

        // Verifica se pode inserir através da face
        if (!itemHandler.canPlaceItemThroughFace(slot, stack, direction)) {
            return stack;
        }

        return insertItemIntoSlot(slot, stack, simulate, itemHandler);
    }

    /**
     * Extrai um item de um slot com validação de automação
     */
    public static ItemStack extractItemAutomation(int slot, int count, Direction direction, boolean simulate, RestrictedItemStackHandler itemHandler) {
        if (slot < 0 || slot >= itemHandler.getContainerSize() || count <= 0) {
            return ItemStack.EMPTY;
        }

        ItemStack currentStack = itemHandler.getItem(slot);
        if (currentStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        // Verifica se pode extrair através da face
        if (!itemHandler.canTakeItemThroughFace(slot, currentStack, direction)) {
            return ItemStack.EMPTY;
        }

        return extractItem(slot, count, simulate, itemHandler);
    }

    /**
     * Diminui a quantidade de um item em um slot
     */
    public static void shrinkItem(int slot, int count, RestrictedItemStackHandler itemHandler) {
        if (slot >= 0 && slot < itemHandler.getContainerSize() && count > 0) {
            ItemStack stack = itemHandler.getItem(slot);
            if (!stack.isEmpty()) {
                stack.shrink(count);
                if (stack.isEmpty()) {
                    itemHandler.setItem(slot, ItemStack.EMPTY);
                }
                itemHandler.setChanged();
            }
        }
    }

    /**
     * Aumenta a quantidade de um item em um slot
     * @return true se conseguiu aumentar, false se não
     */
    public static boolean growItem(int slot, int count, RestrictedItemStackHandler itemHandler) {
        if (slot >= 0 && slot < itemHandler.getContainerSize() && count > 0) {
            ItemStack stack = itemHandler.getItem(slot);
            if (!stack.isEmpty()) {
                int newCount = stack.getCount() + count;
                int maxStack = Math.min(itemHandler.getMaxStackSize(), stack.getMaxStackSize());
                if (newCount <= maxStack) {
                    stack.setCount(newCount);
                    itemHandler.setChanged();
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Obtém o stack em um slot
     */
    public static ItemStack getStackInSlot(int slot, RestrictedItemStackHandler itemHandler) {
        if (slot >= 0 && slot < itemHandler.getContainerSize()) {
            return itemHandler.getItem(slot);
        }
        return ItemStack.EMPTY;
    }

    /**
     * Verifica se o inventário está vazio
     */
    public static boolean isEmpty(RestrictedItemStackHandler itemHandler) {
        return itemHandler.isEmpty();
    }

    /**
     * Conta quantos itens de um tipo específico existem
     */
    public static int countItem(Item item, RestrictedItemStackHandler itemHandler) {
        return itemHandler.countItem(item);
    }

    /**
     * Obtém o capability de item de um bloco
     */
    @Nullable
    public static RestrictedItemStackHandler getBlockCapabilityItemHandler(Level level, BlockPos pos, @Nullable Direction direction) {
        if (level == null || pos == null) {
            return null;
        }

        // Aqui você precisaria adaptar para sua implementação específica
        // Como estamos usando RestrictedItemStackHandler, precisamos verificar
        // se o capability retornado é do tipo correto
        var cap = level.getCapability(Capabilities.Item.BLOCK, pos, direction);
        if (cap instanceof RestrictedItemStackHandler handler) {
            return handler;
        }
        return null;
    }

    /**
     * Move itens entre handlers
     * @return Quantidade movida
     */
    public static int moveItems(RestrictedItemStackHandler from, RestrictedItemStackHandler to, int maxAmount) {
        int moved = 0;

        for (int slot = 0; slot < from.getContainerSize() && moved < maxAmount; slot++) {
            ItemStack stack = from.getItem(slot);
            if (stack.isEmpty()) continue;

            int amountToMove = Math.min(stack.getCount(), maxAmount - moved);
            ItemStack toMove = stack.copyWithCount(amountToMove);

            int inserted = insertItem(toMove, false, to);
            if (inserted > 0) {
                from.removeItem(slot, inserted);
                moved += inserted;
            }
        }

        return moved;
    }
}