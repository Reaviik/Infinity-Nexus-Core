package com.Infinity.Nexus.Core.slots;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import com.Infinity.Nexus.Core.utils.ModUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;

/**
 * Slot restritivo que funciona com o WorldlyRestrictedItemStackHandler
 * Versão simplificada sem dependência de ResourceHandlerSlot
 */
public class RestrictiveSlot extends Slot {
    final RestrictedItemStackHandler handler;
    private final int stackSize;
    private final int index;

    public RestrictiveSlot(RestrictedItemStackHandler handler, int index, int x, int y, int stackSize) {
        super(handler, index, x, y, Slot.Section.CONTAINER);
        this.handler = handler;
        this.stackSize = stackSize;
        this.index = index;
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        // Verifica se é upgrade ou componente - NÃO permite
        if (ModUtils.isUpgrade(stack) || ModUtils.isComponent(stack)) {
            return false;
        }

        if (stack.isEmpty()) {
            return false;
        }

        // Usa o método canPlaceItem do handler que já aplica o filtro
        return handler.canPlaceItem(index, stack);
    }

    @Override
    public boolean mayPickup(Player playerIn) {
        ItemStack currentStack = handler.getItem(index);
        if (currentStack.isEmpty()) {
            return false;
        }

        // Verifica se pode extrair testando se o slot permite
        return handler.canTakeItem(handler, index, currentStack);
    }

    @Override
    @Nonnull
    public ItemStack remove(int amount) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }

        // Usa o handler para extrair o item
        ItemStack currentStack = handler.getItem(index);
        if (currentStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int amountToExtract = Math.min(amount, currentStack.getCount());
        return handler.removeItem(index, amountToExtract);
    }

    @Override
    public int getMaxStackSize() {
        return stackSize;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        // Obtém a capacidade máxima para este slot
        int handlerMax = handler.getMaxStackSize();
        int stackMax = stack.getMaxStackSize();
        return Math.min(stackSize, Math.min(handlerMax, stackMax));
    }

    public int getSlotIndex() {
        return index;
    }

    @Override
    public boolean isSameInventory(Slot other) {
        return other instanceof RestrictiveSlot rhs && rhs.handler == this.handler;
    }

    @Override
    public void setChanged() {
        handler.setChanged();
    }

    @Override
    public void set(ItemStack stack) {
        handler.setItem(index, stack);
    }

    @Override
    public ItemStack getItem() {
        return handler.getItem(index);
    }

    @Override
    public boolean hasItem() {
        return !getItem().isEmpty();
    }
}