package com.Infinity.Nexus.Core.utils;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class FluidUtils {

    // ==================== VALIDAÇÃO ====================

    /**
     * Verifica se um ItemStack pode manipular fluidos
     */
    public static boolean isFluidHandlerItem(ItemStack stack) {
        return stack.getCapability(Capabilities.Fluid.ITEM, null) != null;
    }

    /**
     * Verifica se um fluido é válido para o sistema (ex: lubrificante)
     */
    public static boolean isSameFluid(FluidStack fluid1, FluidStack fluid2) {
        return FluidStack.isSameFluid(fluid1, fluid2);
    }

    /**
     * Verifica se um tanque pode receber um determinado fluido
     */
    public static boolean canTankAcceptFluid(FluidStacksResourceHandler tank, FluidStack stack) {
        return tank.isValid(0, FluidResource.of(stack));
    }

    /**
     * Obtém o handler de fluido de um item como FluidStacksResourceHandler
     */
    public static FluidStacksResourceHandler getFluidItemHandler(ItemStack stack) {
        if (stack.isEmpty() || !isFluidHandlerItem(stack)) {
            return null;
        }
        return (FluidStacksResourceHandler) stack.getCapability(Capabilities.Fluid.ITEM, null);
    }

    // ==================== TRANSFERÊNCIA ITEM → TANQUE ====================

    /**
     * Transfere fluido de um item para um tanque
     * @return quantidade transferida (em mb)
     */
    public static int transferFromItemToTank(FluidStacksResourceHandler tank, RestrictedItemStackHandler itemHandler,
                                             int outputFluidSlot, int inputFluidSlot) {
        ItemStack itemStack = getStackInSlot(itemHandler, inputFluidSlot);
        if (itemStack.getItem() instanceof BucketItem) {
            return drainBucketToTank(tank, itemHandler, inputFluidSlot, outputFluidSlot);
        }

        FluidStacksResourceHandler fluidHandler = getFluidItemHandler(itemStack);
        if (fluidHandler == null) return 0;

        // Simula a transferência primeiro
        FluidResource fluidResource = fluidHandler.getResource(0);
        if (fluidResource.isEmpty()) return 0;

        int available = fluidHandler.getAmountAsInt(0);
        if (available <= 0) return 0;

        try (Transaction transaction = Transaction.openRoot()) {
            // Verifica quanto o tanque pode receber
            int tankSpace = tank.getCapacityAsInt(0, FluidResource.EMPTY) - tank.getAmountAsInt(0);
            int transferAmount = Math.min(available, tankSpace);
            if (transferAmount <= 0) return 0;

            // Simula a transferência
            int simulatedInsert = tank.insert(0, fluidResource, transferAmount, transaction);
            if (simulatedInsert <= 0) return 0;

            // Executa a transferência real
            int drained = fluidHandler.extract(0, fluidResource, simulatedInsert, transaction);
            if (drained > 0) {
                int inserted = tank.insert(0, fluidResource, drained, transaction);
                if (inserted > 0) {
                    transaction.commit();
                    return inserted;
                }
            }
            return 0;
        }
    }

    // ==================== TRANSFERÊNCIA TANQUE → ITEM ====================

    /**
     * Transfere fluido de um tanque para um item
     * @return quantidade transferida (em mb)
     */
    public static int transferFromTankToItem(FluidStacksResourceHandler tank, RestrictedItemStackHandler itemHandler,
                                             int outputFluidSlot, int inputFluidSlot) {
        ItemStack itemStack = getStackInSlot(itemHandler, inputFluidSlot);
        // Lida com criação de recipientes cheios (baldes, etc)
        if (itemStack.getItem() instanceof BucketItem) {
            fillBucketFromTank(tank, itemHandler, inputFluidSlot, outputFluidSlot);
            return 0;
        }

        FluidStacksResourceHandler fluidHandler = getFluidItemHandler(itemStack);
        if (fluidHandler == null) return 0;

        // Verifica quanto o item pode receber
        FluidResource tankFluid = tank.getResource(0);
        if (tankFluid.isEmpty()) return 0;

        int tankAmount = tank.getAmountAsInt(0);
        if (tankAmount <= 0) return 0;

        try (Transaction transaction = Transaction.openRoot()) {
            // Verifica quanto o item pode receber
            int itemSpace = fluidHandler.getCapacityAsInt(0, FluidResource.EMPTY) - fluidHandler.getAmountAsInt(0);
            int transferAmount = Math.min(tankAmount, itemSpace);
            if (transferAmount <= 0) return 0;

            // Simula a transferência
            int simulatedExtract = tank.extract(0, tankFluid, transferAmount, transaction);
            if (simulatedExtract <= 0) return 0;

            // Executa a transferência real
            int drained = tank.extract(0, tankFluid, simulatedExtract, transaction);
            if (drained > 0) {
                int inserted = fluidHandler.insert(0, tankFluid, drained, transaction);
                if (inserted > 0) {
                    transaction.commit();
                    return inserted;
                }
            }
            return 0;
        }
    }

    public static int fillBucketFromTank(FluidStacksResourceHandler tank, RestrictedItemStackHandler itemHandler,
                                         int bucketSlot, int outputSlot) {
        FluidResource tankFluid = tank.getResource(0);
        if (tankFluid.isEmpty() || tank.getAmountAsInt(0) < 1000) {
            return 0;
        }

        ItemStack bucket = getStackInSlot(itemHandler, bucketSlot);
        if (bucket.getItem() != Items.BUCKET || bucket.getCount() < 1) {
            return 0;
        }

        ItemStack outputStack = getStackInSlot(itemHandler, outputSlot);
        if (!outputStack.isEmpty() &&
                (!outputStack.is(tankFluid.getFluid().getBucket()) ||
                        outputStack.getCount() >= outputStack.getMaxStackSize())) {
            return 0;
        }

        Item bucketItem = BuiltInRegistries.ITEM.getValue(tankFluid.getFluid().getBucket());
        if (bucketItem == null || bucketItem == Items.AIR) {
            return 0;
        }
        ItemStack filledBucket = new ItemStack(bucketItem);

        try (Transaction transaction = Transaction.openRoot()) {
            int drained = tank.extract(0, tankFluid, 1000, transaction);
            if (drained > 0) {
                // Remove o balde vazio
                extractItem(itemHandler, bucketSlot, 1, transaction);

                // Insere o balde cheio
                if (outputStack.isEmpty()) {
                    insertItem(itemHandler, outputSlot, filledBucket, transaction);
                } else {
                    outputStack.grow(1);
                }
                transaction.commit();
                return 1000;
            }
            return 0;
        }
    }

    public static int drainBucketToTank(FluidStacksResourceHandler tank, RestrictedItemStackHandler itemHandler,
                                        int bucketSlot, int outputSlot) {
        if (tank.getCapacityAsInt(0, FluidResource.EMPTY) - tank.getAmountAsInt(0) < 1000) {
            return 0;
        }

        ItemStack bucket = getStackInSlot(itemHandler, bucketSlot);
        if (!(bucket.getItem() instanceof BucketItem bucketItem) || bucket.isEmpty()) {
            return 0;
        }

        FluidStack fluidStack = new FluidStack(bucketItem.getContent(), 1000);
        FluidResource fluidResource = FluidResource.of(fluidStack);

        if (!tank.getResource(0).isEmpty() && !isSameFluid(fluidStack, tank.getResource(0).toStack(tank.getAmountAsInt(0)))) {
            return 0;
        }

        ItemStack outputStack = getStackInSlot(itemHandler, outputSlot);
        if (!outputStack.isEmpty() &&
                (!outputStack.is(Items.BUCKET) || outputStack.getCount() >= outputStack.getMaxStackSize())) {
            return 0;
        }

        try (Transaction transaction = Transaction.openRoot()) {
            int filled = tank.insert(0, fluidResource, 1000, transaction);
            if (filled == 1000) {
                // Remove o balde cheio
                extractItem(itemHandler, bucketSlot, 1, transaction);

                // Insere o balde vazio
                if (outputStack.isEmpty()) {
                    insertItem(itemHandler, outputSlot, new ItemStack(Items.BUCKET), transaction);
                } else {
                    outputStack.grow(1);
                }
                transaction.commit();
                return 1000;
            }
            return 0;
        }
    }

    // ==================== OPERAÇÕES COMUNS ====================

    /**
     * Verifica se um item contém um fluido específico
     */
    public static boolean containsFluid(ItemStack itemStack, FluidStack fluidStack) {
        FluidStacksResourceHandler handler = getFluidItemHandler(itemStack);
        if (handler == null) return false;

        FluidResource containedFluid = handler.getResource(0);
        return !containedFluid.isEmpty() && containedFluid.is(fluidStack.getFluid());
    }

    /**
     * Obtém a quantidade de fluido em um item
     */
    public static int getFluidAmountInItem(ItemStack itemStack) {
        FluidStacksResourceHandler handler = getFluidItemHandler(itemStack);
        if (handler == null) return 0;
        return handler.getAmountAsInt(0);
    }

    /**
     * Obtém a capacidade máxima de um item para fluidos
     */
    public static int getItemFluidCapacity(ItemStack itemStack) {
        FluidStacksResourceHandler handler = getFluidItemHandler(itemStack);
        if (handler == null) return 0;
        return handler.getCapacityAsInt(0, FluidResource.EMPTY);
    }

    // ==================== GETTERS ====================

    public static FluidStack getFluidInItem(ItemStack itemStack) {
        FluidStacksResourceHandler handler = getFluidItemHandler(itemStack);
        if (handler == null) return FluidStack.EMPTY;
        return handler.getResource(0).toStack(handler.getAmountAsInt(0));
    }

    // ==================== BLOCKS ====================

    public static boolean isBlockFluidHandler(BlockPos pos, Level level) {
        return level.getCapability(Capabilities.Fluid.BLOCK, pos, null) != null;
    }

    // ========= TRANSFERÊNCIA TANQUE → TANQUE ========

    public static void transferFromTankToTank(FluidStacksResourceHandler toOutput, FluidStacksResourceHandler toInput, int amount) {
        if (toOutput.getResource(0).isEmpty() || amount <= 0) return;

        FluidResource outputFluid = toOutput.getResource(0);
        try (Transaction transaction = Transaction.openRoot()) {
            int drained = toOutput.extract(0, outputFluid, amount, transaction);
            if (drained > 0) {
                int inserted = toInput.insert(0, outputFluid, drained, transaction);
                if (inserted > 0) {
                    transaction.commit();
                }
            }
        }
    }

    public static void transferFromTankToTank(FluidStacksResourceHandler toOutput, FluidStacksResourceHandler toInput) {
        transferFromTankToTank(toOutput, toInput, Integer.MAX_VALUE);
    }

    // ==================== GETTERS ====================

    public static FluidStacksResourceHandler getBlockFluidHandler(BlockPos pos, Level level) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null) return null;
        //TODO Verify
        return (FluidStacksResourceHandler) level.getCapability(Capabilities.Fluid.BLOCK, pos, null);
    }

    public static FluidStack getFluidStack(BlockPos pos, Level level) {
        if (!isBlockFluidHandler(pos, level)) return FluidStack.EMPTY;
        FluidStacksResourceHandler handler = getBlockFluidHandler(pos, level);
        if (handler == null) return FluidStack.EMPTY;
        return handler.getResource(0).toStack(handler.getAmountAsInt(0));
    }

    public static boolean canInsertFluid(BlockPos pos, Level level, FluidStack fluidStack) {
        if (fluidStack.isEmpty()) return false;
        if (!isBlockFluidHandler(pos, level)) return false;
        FluidStacksResourceHandler tank = getBlockFluidHandler(pos, level);
        if (tank == null) return false;

        FluidResource fluidResource = FluidResource.of(fluidStack);
        return tank.isValid(0, fluidResource);
    }

    // ==================== EXECUTES ====================

    public static void drainFluidFromTank(FluidStacksResourceHandler tank, int amount) {
        if (amount <= 0 || tank.getAmountAsInt(0) <= 0) return;
        FluidResource fluid = tank.getResource(0);
        if (fluid.isEmpty()) return;

        try (Transaction transaction = Transaction.openRoot()) {
            tank.extract(0, fluid, amount, transaction);
            transaction.commit();
        }
    }

    public static void fillFluidToTank(FluidStacksResourceHandler tank, FluidStack fluidStack) {
        if (fluidStack.isEmpty()) return;

        FluidResource fluidResource = FluidResource.of(fluidStack);
        if (tank.getCapacityAsInt(0, FluidResource.EMPTY) - tank.getAmountAsInt(0) < fluidStack.getAmount()) return;

        FluidResource currentFluid = tank.getResource(0);
        if (!currentFluid.isEmpty() && !isSameFluid(fluidStack, currentFluid.toStack(tank.getAmountAsInt(0)))) return;

        try (Transaction transaction = Transaction.openRoot()) {
            tank.insert(0, fluidResource, fluidStack.getAmount(), transaction);
            transaction.commit();
        }
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private static ItemStack getStackInSlot(RestrictedItemStackHandler handler, int slot) {
        if (slot < 0 || slot >= handler.getContainerSize()) {
            return ItemStack.EMPTY;
        }
        return handler.getItem(slot);
    }

    private static void insertItem(RestrictedItemStackHandler handler, int slot, ItemStack stack,
                                   TransactionContext transaction) {
        if (slot < 0 || slot >= handler.getContainerSize() || stack.isEmpty()) return;
        handler.insertItem(slot, stack, transaction, false, false);
    }

    private static void extractItem(RestrictedItemStackHandler handler, int slot, int amount,
                                    TransactionContext transaction) {
        if (slot < 0 || slot >= handler.getContainerSize() || amount <= 0) return;
        ItemResource resource = ItemResource.of(handler.getItem(slot));
        if (resource.isEmpty()) return;
        handler.extractItem(slot, amount, transaction, false, false);
    }
}