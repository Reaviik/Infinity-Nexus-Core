package com.Infinity.Nexus.Core.itemStackHandler;

import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public class RestrictedItemStackHandler implements WorldlyContainer {
    private final ItemStack[] stacks;
    private final int size;
    private final Set<Integer> restrictedInsertSlots;
    private final Set<Integer> restrictedExtractSlots;
    private final Predicate<ItemResource> allowedFilter;

    // Configuração de faces - cada face pode ter diferentes slots disponíveis
    private final Map<Direction, int[]> slotsForFace;

    // Callback para notificar mudanças
    private Runnable onChangeCallback = () -> {};
    private SlotValidator slotValidator = (slot, resource) -> true;
    private SlotPlacementValidator slotPlacementValidator = (slot, stack) -> true;

    public RestrictedItemStackHandler(int size) {
        this(size, Set.of(), Set.of(), (resource) -> true);
    }

    public RestrictedItemStackHandler(int size,
                                      Set<Integer> restrictedInsertSlots,
                                      Set<Integer> restrictedExtractSlots,
                                      Predicate<ItemResource> allowedFilter) {
        this.size = size;
        this.stacks = new ItemStack[size];
        for (int i = 0; i < size; i++) {
            stacks[i] = ItemStack.EMPTY;
        }
        this.restrictedInsertSlots = restrictedInsertSlots != null ? restrictedInsertSlots : Set.of();
        this.restrictedExtractSlots = restrictedExtractSlots != null ? restrictedExtractSlots : Set.of();
        this.allowedFilter = allowedFilter != null ? allowedFilter : (resource) -> true;
        this.slotsForFace = new HashMap<>();

        // Configuração padrão de faces (pode ser sobrescrita)
        setupDefaultFaceConfiguration();
    }

    /**
     * Configuração padrão de faces - pode ser sobrescrita pelo usuário
     */
    protected void setupDefaultFaceConfiguration() {
        // Por padrão, todas as faces acessam todos os slots
        int[] allSlots = new int[size];
        for (int i = 0; i < size; i++) allSlots[i] = i;

        for (Direction dir : Direction.values()) {
            slotsForFace.put(dir, allSlots.clone());
        }
    }

    /**
     * Permite configurar quais slots são acessíveis por cada face
     */
    public void setSlotsForFace(Direction direction, int[] slots) {
        slotsForFace.put(direction, slots.clone());
    }

    /**
     * Define um validador personalizado para slots
     */
    public void setSlotValidator(SlotValidator validator) {
        this.slotValidator = validator;
    }

    /**
     * Define um validador personalizado para canPlaceItem
     */
    public void setSlotPlacementValidator(SlotPlacementValidator validator) {
        this.slotPlacementValidator = validator;
    }

    /**
     * Define callback para mudanças no inventário
     */
    public void setOnChangeCallback(Runnable callback) {
        this.onChangeCallback = callback;
    }

    // ============ MÉTODOS PRINCIPAIS ============

    public ItemStack insertItem(int slot, ItemStack stack, TransactionContext transaction, boolean simulate, boolean fromAutomation) {
        if (fromAutomation && isSlotRestrictedForInsert(slot)) {
            return stack;
        }

        ItemResource resource = ItemResource.of(stack);
        if (!allowedFilter.test(resource) || !slotValidator.isValid(slot, resource)) {
            return stack;
        }

        ItemStack currentStack = stacks[slot];
        int maxStackSize = Math.min(getMaxStackSize(), stack.getMaxStackSize());
        int spaceAvailable = maxStackSize - currentStack.getCount();

        if (spaceAvailable <= 0) {
            return stack;
        }

        int amountToInsert = Math.min(stack.getCount(), spaceAvailable);

        if (!simulate) {
            if (currentStack.isEmpty()) {
                stacks[slot] = stack.copyWithCount(amountToInsert);
            } else {
                currentStack.grow(amountToInsert);
            }
            onContentsChanged(slot);
        }

        return stack.getCount() > amountToInsert ?
                stack.copyWithCount(stack.getCount() - amountToInsert) :
                ItemStack.EMPTY;
    }

    public ItemStack extractItem(int slot, int amount, TransactionContext transaction, boolean simulate, boolean fromAutomation) {
        if (fromAutomation && isSlotRestrictedForExtract(slot)) {
            return ItemStack.EMPTY;
        }

        ItemStack currentStack = stacks[slot];
        if (currentStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int amountToExtract = Math.min(amount, currentStack.getCount());

        if (!simulate) {
            ItemStack extracted = currentStack.copyWithCount(amountToExtract);
            currentStack.shrink(amountToExtract);
            if (currentStack.isEmpty()) {
                stacks[slot] = ItemStack.EMPTY;
            }
            onContentsChanged(slot);
            return extracted;
        }

        return currentStack.copyWithCount(amountToExtract);
    }

    // ============ IMPLEMENTAÇÃO WORLDLYCONTAINER ============

    @Override
    public int[] getSlotsForFace(Direction direction) {
        return slotsForFace.getOrDefault(direction, new int[0]).clone();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        if (isSlotRestrictedForInsert(slot)) {
            return false;
        }

        ItemResource resource = ItemResource.of(stack);
        if (!allowedFilter.test(resource) || !slotValidator.isValid(slot, resource)) {
            return false;
        }

        // Verifica se o slot está disponível para esta face
        int[] availableSlots = slotsForFace.get(direction);
        if (availableSlots != null) {
            for (int availableSlot : availableSlots) {
                if (availableSlot == slot) {
                    return canPlaceItem(slot, stack);
                }
            }
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        if (isSlotRestrictedForExtract(slot)) {
            return false;
        }

        // Verifica se o slot está disponível para esta face
        int[] availableSlots = slotsForFace.get(direction);
        if (availableSlots != null) {
            for (int availableSlot : availableSlots) {
                if (availableSlot == slot) {
                    return true;
                }
            }
        }
        return false;
    }

    // ============ IMPLEMENTAÇÃO CONTAINER ============

    @Override
    public int getContainerSize() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        if (slot >= 0 && slot < size) {
            return stacks[slot];
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = stacks[slot];
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int amountToRemove = Math.min(amount, stack.getCount());
        ItemStack removed = stack.copyWithCount(amountToRemove);
        stack.shrink(amountToRemove);

        if (stack.isEmpty()) {
            stacks[slot] = ItemStack.EMPTY;
        }

        onContentsChanged(slot);
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot >= 0 && slot < size) {
            ItemStack stack = stacks[slot];
            stacks[slot] = ItemStack.EMPTY;
            return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < size) {
            stacks[slot] = stack.copy();
            onContentsChanged(slot);
        }
    }

    @Override
    public void setChanged() {
        onChangeCallback.run();
    }

    @Override
    public boolean stillValid(Player player) {
        return true; // Pode ser implementado com verificação de distância
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        ItemResource resource = ItemResource.of(stack);
        return allowedFilter.test(resource) &&
                slotValidator.isValid(slot, resource) &&
                slotPlacementValidator.isValid(slot, stack);
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    // ============ MÉTODOS AUXILIARES ============

    protected void onContentsChanged(int slot) {
        onChangeCallback.run();
    }

    private boolean isSlotRestrictedForInsert(int slot) {
        return restrictedInsertSlots.contains(slot);
    }

    private boolean isSlotRestrictedForExtract(int slot) {
        return restrictedExtractSlots.contains(slot);
    }

    // ============ INTERFACES FUNCIONAIS ============

    @FunctionalInterface
    public interface SlotValidator {
        boolean isValid(int slot, ItemResource resource);
    }

    @FunctionalInterface
    public interface SlotPlacementValidator {
        boolean isValid(int slot, ItemStack stack);
    }

    // ============ MÉTODOS ADICIONAIS ============

    public void clearContent() {
        for (int i = 0; i < size; i++) {
            stacks[i] = ItemStack.EMPTY;
        }
        onChangeCallback.run();
    }

    public int countItem(Item item) {
        int count = 0;
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty() && stack.getItem() == item) {
                count += stack.getCount();
            }
        }
        return count;
    }

    // Método para acessar o array interno (usado pelo MinerBlockEntity)
    public ItemStack[] getStacks() {
        return stacks;
    }
}