package com.Infinity.Nexus.Core.block.entity;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nonnull;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

/*
 * WrappedHandler by noeppi_noeppi
 * under https://github.com/ModdingX/LibX/blob/1.19/LICENSE
 *
 * Atualizado para usar ItemStacksResourceHandler com IndexModifier
 */
public class WrappedHandler {
    private final ItemStacksResourceHandler handler;
    private final IndexModifier<ItemResource> slotModifier;
    private final Predicate<Integer> extract;
    private final BiPredicate<Integer, ItemStack> insert;

    public WrappedHandler(ItemStacksResourceHandler itemHandler,
                          IndexModifier<ItemResource> slotModifier,
                          Predicate<Integer> extract,
                          BiPredicate<Integer, ItemStack> insert) {
        this.handler = itemHandler;
        this.slotModifier = slotModifier;
        this.extract = extract;
        this.insert = insert;
    }

    public void setStackInSlot(int slot, @Nonnull ItemStack stack) {
        if (slotModifier != null) {
            // Usa IndexModifier para definir diretamente
            slotModifier.set(slot, ItemResource.of(stack), stack.getCount());
        } else {
            // Fallback usando transação
            try (Transaction transaction = Transaction.openRoot()) {
                // Limpa o slot primeiro
                ItemResource currentResource = handler.getResource(slot);
                if (!currentResource.isEmpty()) {
                    handler.extract(slot, currentResource, (int) handler.getAmountAsLong(slot), transaction);
                }

                // Insere o novo item
                if (!stack.isEmpty()) {
                    handler.insert(slot, ItemResource.of(stack), stack.getCount(), transaction);
                }
                transaction.commit();
            }
        }
    }

    public int getSlots() {
        return handler.size();
    }

    @Nonnull
    public ItemStack getStackInSlot(int slot) {
        ItemResource resource = handler.getResource(slot);
        int amount = (int) handler.getAmountAsLong(slot);
        return resource.toStack(amount);
    }

    @Nonnull
    public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
        if (!insert.test(slot, stack)) {
            return stack;
        }

        ItemResource resource = ItemResource.of(stack);
        int amount = stack.getCount();

        if (!simulate) {
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = handler.insert(slot, resource, amount, transaction);
                if (inserted > 0) {
                    transaction.commit();
                    if (inserted >= amount) {
                        return ItemStack.EMPTY;
                    } else {
                        ItemStack remaining = stack.copy();
                        remaining.setCount(amount - inserted);
                        return remaining;
                    }
                }
                return stack;
            }
        } else {
            // Simulação - verifica se pode inserir
            int currentAmount = (int) handler.getAmountAsLong(slot);
            ItemResource currentResource = handler.getResource(slot);

            if (currentAmount == 0 || currentResource.equals(resource)) {
                int capacity = handler.getCapacityAsInt(slot, resource);
                int canInsert = Math.min(amount, capacity - currentAmount);
                if (canInsert >= amount) {
                    return ItemStack.EMPTY;
                } else {
                    ItemStack remaining = stack.copy();
                    remaining.setCount(amount - canInsert);
                    return remaining;
                }
            }
            return stack;
        }
    }

    @Nonnull
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (!extract.test(slot)) {
            return ItemStack.EMPTY;
        }

        ItemResource resource = handler.getResource(slot);
        if (resource.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int currentAmount = (int) handler.getAmountAsLong(slot);
        int extracted = Math.min(amount, currentAmount);

        if (!simulate) {
            try (Transaction transaction = Transaction.openRoot()) {
                int actuallyExtracted = handler.extract(slot, resource, extracted, transaction);
                if (actuallyExtracted > 0) {
                    transaction.commit();
                    return resource.toStack(actuallyExtracted);
                }
                return ItemStack.EMPTY;
            }
        } else {
            return resource.toStack(extracted);
        }
    }

    public int getSlotLimit(int slot) {
        return handler.getCapacityAsInt(slot, ItemResource.EMPTY);
    }

    public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
        return insert.test(slot, stack) && handler.isValid(slot, ItemResource.of(stack));
    }

    // Método para compatibilidade com código antigo que espera IItemHandlerModifiable
    @Deprecated
    public IItemHandlerModifiable toLegacy() {
        return new IItemHandlerModifiable() {
            @Override
            public void setStackInSlot(int slot, @Nonnull ItemStack stack) {
                WrappedHandler.this.setStackInSlot(slot, stack);
            }

            @Override
            public int getSlots() {
                return WrappedHandler.this.getSlots();
            }

            @Nonnull
            @Override
            public ItemStack getStackInSlot(int slot) {
                return WrappedHandler.this.getStackInSlot(slot);
            }

            @Nonnull
            @Override
            public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
                return WrappedHandler.this.insertItem(slot, stack, simulate);
            }

            @Nonnull
            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return WrappedHandler.this.extractItem(slot, amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return WrappedHandler.this.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
                return WrappedHandler.this.isItemValid(slot, stack);
            }
        };
    }

    // Interface para compatibilidade com código antigo
    @Deprecated
    public interface IItemHandlerModifiable {
        void setStackInSlot(int slot, @Nonnull ItemStack stack);
        int getSlots();
        @Nonnull ItemStack getStackInSlot(int slot);
        @Nonnull ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate);
        @Nonnull ItemStack extractItem(int slot, int amount, boolean simulate);
        int getSlotLimit(int slot);
        boolean isItemValid(int slot, @Nonnull ItemStack stack);
    }
}