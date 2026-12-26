package com.Infinity.Nexus.Core.inventory;

import com.Infinity.Nexus.Core.utils.ModUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.concurrent.atomic.AtomicBoolean;

public class LinkedInventory {
    public static boolean insertItem(String name, Level level, ItemStack stack, IItemHandler itemHandler, int[] OUTPUT_SLOT){
        AtomicBoolean success = new AtomicBoolean(false);
        String[] parts = name.substring(1, name.length() - 1).split(",");
        int xl = 0;
        int yl = 0;
        int zl = 0;
        String facel = "up";

        for (String part : parts) {
            String[] keyValue = part.split("=");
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
            //Se o bloco na coordenada tiver um inventario então ->
            var Object = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
            if(Object != null) {
                //Para cada slot no inventario do bloco
                for (int slot = 0; slot < Object.getSlots(); slot++) {
                    if (ModUtils.canPlaceItemInContainer(stack.copy(), slot, Object) && Object.isItemValid(slot, stack.copy())) {
                        Object.insertItem(slot, stack.copy(), false);
                        success.set(true);
                        break;
                    }
                }
            }
                //Para cada slot no inventario da máquina.
                for (int slot = 0; slot < Object.getSlots(); slot++) {
                    for (int outputSlot : OUTPUT_SLOT) {
                        ItemStack outputItem = itemHandler.getStackInSlot(outputSlot).copy();
                        if (!outputItem.isEmpty() && Object.isItemValid(slot, stack.copy()) && ModUtils.canPlaceItemInContainer(outputItem, slot, Object)) {
                            Object.insertItem(slot, outputItem, false);
                            itemHandler.extractItem(outputSlot, outputItem.getCount(), false);
                            success.set(true);
                            break;
                        }
                    }
                }
            }
        return success.get();
    }
    private static boolean canLink(BlockEntity blockEntity) {
        return (int) Math.sqrt(blockEntity.getBlockPos().distSqr(blockEntity.getBlockPos())) < 100;
    }
    private static Direction getLinkedSide(String side) {
        return switch (side) {
            case "down" -> Direction.DOWN;
            case "north" -> Direction.NORTH;
            case "south" -> Direction.SOUTH;
            case "west" -> Direction.WEST;
            case "east" -> Direction.EAST;
            default -> Direction.UP;
        };
    }
}
