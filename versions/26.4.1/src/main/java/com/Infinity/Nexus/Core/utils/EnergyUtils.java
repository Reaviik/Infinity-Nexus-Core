package com.Infinity.Nexus.Core.utils;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities.Energy;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

public class EnergyUtils {
    public static EnergyHandler getItemEnergyStorage(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        try {
            return stack.getCapability(Energy.ITEM, null);
        } catch (Exception var2) {
            return null;
        }
    }

    public static boolean isItemEnergyStorage(ItemStack stack) {
        return stack.getCapability(Energy.ITEM, null) != null;
    }

    public static void extractEnergyFromRecipe(EnergyHandler energyStorage, int recipeEnergy, int machineLevel, int maxProgress, RestrictedItemStackHandler itemHandler, int[] upgradeSlots) {
        int speed = ModUtils.getSpeed(itemHandler, upgradeSlots) + 1;
        int strength = ModUtils.getStrength(itemHandler, upgradeSlots) * 10;
        int baseEnergy = (recipeEnergy + machineLevel * 20) / maxProgress;
        int speedAdjustedEnergy = baseEnergy * (speed + machineLevel);
        int efficiencyReduction = Math.multiplyExact(strength, speedAdjustedEnergy / 100);
        int finalEnergy = Math.max(speedAdjustedEnergy - efficiencyReduction, 1);

        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = energyStorage.extract(finalEnergy, transaction);
            if (extracted > 0) {
                transaction.commit();
            }
        }
    }

    public static @Nullable EnergyHandler getBlockCapabilityEnergyHandler(Level level, BlockPos pos, Direction direction) {
        return level.getCapability(Energy.BLOCK, pos, direction);
    }

    public static void fillItem(EnergyHandler energyStorage, RestrictedItemStackHandler itemHandler, int inputItemSlot, int outputItemSlot, int transferAmount) {
        ItemStack inputStack = getStackInSlot(itemHandler, inputItemSlot);
        EnergyHandler inputStorage = getItemEnergyStorage(inputStack);
        if (inputStorage != null) {
            if (energyStorage.getAmountAsInt() > 0) {
                transferEnergy(energyStorage, inputStorage, transferAmount);
                if (inputStorage.getAmountAsInt() > inputStorage.getCapacityAsInt()) {
                    ItemStack outputStack = getStackInSlot(itemHandler, outputItemSlot);
                    if (outputStack.isEmpty()) {
                        insertItem(itemHandler, outputItemSlot, inputStack);
                        extractItem(itemHandler, inputItemSlot, 1);
                    }
                }
            }
        }
    }

    public static void drainItem(EnergyHandler energyStorage, RestrictedItemStackHandler itemHandler, int inputItemSlot, int outputItemSlot, int transferAmount) {
        ItemStack inputStack = getStackInSlot(itemHandler, inputItemSlot);
        EnergyHandler outputStorage = getItemEnergyStorage(inputStack);
        if (outputStorage != null) {
            if (energyStorage.getAmountAsInt() > 0) {
                transferEnergy(outputStorage, energyStorage, transferAmount);
                if (outputStorage.getAmountAsInt() <= 0) {
                    ItemStack outputStack = getStackInSlot(itemHandler, outputItemSlot);
                    if (outputStack.isEmpty()) {
                        insertItem(itemHandler, outputItemSlot, inputStack);
                        extractItem(itemHandler, inputItemSlot, 1);
                    }
                }
            }
        }
    }

    public static int transferEnergy(EnergyHandler source, EnergyHandler target, int maxTransfer) {
        if (source != null && target != null && maxTransfer > 0) {
            int availableEnergy = source.getAmountAsInt();
            if (availableEnergy <= 0) {
                return 0;
            }
            int targetCapacity = target.getCapacityAsInt() - target.getAmountAsInt();
            if (targetCapacity <= 0) {
                return 0;
            }
            int transferAmount = Math.min(Math.min(availableEnergy, maxTransfer), targetCapacity);
            if (transferAmount > 0) {
                try (Transaction transaction = Transaction.openRoot()) {
                    int extracted = source.extract(transferAmount, transaction);
                    if (extracted > 0) {
                        int inserted = target.insert(extracted, transaction);
                        if (inserted > 0) {
                            transaction.commit();
                            return inserted;
                        }
                    }
                }
            }
            return 0;
        }
        return 0;
    }

    public static int extractEnergy(EnergyHandler source, int amount, boolean simulate) {
        if (source != null && amount > 0) {
            try (Transaction transaction = Transaction.openRoot()) {
                int extracted = source.extract(amount, transaction);
                if (!simulate && extracted > 0) {
                    transaction.commit();
                }
                return extracted;
            }
        }
        return 0;
    }

    public static int insertEnergy(EnergyHandler target, int amount, boolean simulate) {
        if (target != null && amount > 0) {
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = target.insert(amount, transaction);
                if (!simulate && inserted > 0) {
                    transaction.commit();
                }
                return inserted;
            }
        }
        return 0;
    }

    // ============ MÉTODOS CORRIGIDOS ============

    private static ItemStack getStackInSlot(RestrictedItemStackHandler handler, int slot) {
        if (slot >= 0 && slot < handler.getContainerSize()) {
            ItemStack resource = handler.getItem(slot);
            if (!resource.isEmpty()) {
                return resource;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void insertItem(RestrictedItemStackHandler handler, int slot, ItemStack stack) {
        if (slot >= 0 && slot < handler.getContainerSize() && !stack.isEmpty()) {
            try (Transaction transaction = Transaction.openRoot()) {
                // CORRIGIDO: usar insert em vez de insertItem
                handler.insertItem(slot, stack, transaction, false, false);
                transaction.commit();
            }
        }
    }

    private static void extractItem(RestrictedItemStackHandler handler, int slot, int amount) {
        if (slot >= 0 && slot < handler.getContainerSize() && amount > 0) {
            ItemStack resource = handler.getItem(slot);
            if (!resource.isEmpty()) {
                try (Transaction transaction = Transaction.openRoot()) {
                    handler.removeItem(slot, amount);
                    transaction.commit();
                }
            }
        }
    }
}