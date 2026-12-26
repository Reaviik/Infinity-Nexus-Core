//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.Infinity.Nexus.Core.utils;

import com.Infinity.Nexus.Core.component.CoreDataComponents;
import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import com.Infinity.Nexus.Core.items.ModItems;
import com.Infinity.Nexus.Core.items.custom.ComponentItem;
import com.Infinity.Nexus.Core.items.custom.UpgradeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities.Item;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class ModUtils {
    public static int getComponentLevel(ItemStack stack) {
        if (stack.getItem() == ModItems.REDSTONE_COMPONENT.get()) {
            return 1;
        } else if (stack.getItem() == ModItems.BASIC_COMPONENT.get()) {
            return 2;
        } else if (stack.getItem() == ModItems.REINFORCED_COMPONENT.get()) {
            return 3;
        } else if (stack.getItem() == ModItems.LOGIC_COMPONENT.get()) {
            return 4;
        } else if (stack.getItem() == ModItems.ADVANCED_COMPONENT.get()) {
            return 5;
        } else if (stack.getItem() == ModItems.REFINED_COMPONENT.get()) {
            return 6;
        } else if (stack.getItem() == ModItems.INTEGRAL_COMPONENT.get()) {
            return 7;
        } else if (stack.getItem() == ModItems.INFINITY_COMPONENT.get()) {
            return 8;
        } else {
            return stack.getItem() == ModItems.ANCESTRAL_COMPONENT.get() ? 9 : 0;
        }
    }

    public static String cycleSideValue(String side) {
        String var10000;
        switch (side) {
            case "down" -> var10000 = "north";
            case "north" -> var10000 = "south";
            case "south" -> var10000 = "west";
            case "west" -> var10000 = "east";
            case "east" -> var10000 = "up";
            default -> var10000 = "down";
        }

        return var10000;
    }

    private static Direction getPushDirection(String side) {
        Direction var10000;
        switch (side) {
            case "down" -> var10000 = Direction.DOWN;
            case "north" -> var10000 = Direction.NORTH;
            case "south" -> var10000 = Direction.SOUTH;
            case "west" -> var10000 = Direction.WEST;
            case "east" -> var10000 = Direction.EAST;
            default -> var10000 = Direction.UP;
        }

        return var10000;
    }

    public static int getSpeed(RestrictedItemStackHandler itemHandler, int[] upgradeSlots) {
        int speed = 0;

        for(int i : upgradeSlots) {
            ItemResource resource = ItemResource.of(itemHandler.getItem(i));
            if (!resource.isEmpty()) {
                ItemStack stack = resource.toStack(itemHandler.getItem(i).getCount());
                if (stack.getItem() == ModItems.SPEED_UPGRADE.get()) {
                    speed += stack.getCount();
                } else if (stack.getItem() == ModItems.PUSHER_UPGRADE.get()) {
                    speed += 4;
                }
            }
        }

        return speed;
    }

    public static int getStrength(RestrictedItemStackHandler itemHandler, int[] upgradeSlots) {
        int strength = 0;

        for(int i : upgradeSlots) {
            ItemResource resource = ItemResource.of(itemHandler.getItem(i));
            if (!resource.isEmpty()) {
                ItemStack stack = resource.toStack(itemHandler.getItem(i).getCount());
                if (stack.getItem() == ModItems.STRENGTH_UPGRADE.get()) {
                    strength += stack.getCount();
                }
            }
        }

        return strength;
    }

    public static int getMuffler(RestrictedItemStackHandler itemHandler, int[] upgradeSlots) {
        int muffler = 0;

        for(int i : upgradeSlots) {
            ItemResource resource = ItemResource.of(itemHandler.getItem(i));
            if (!resource.isEmpty()) {
                ItemStack stack = resource.toStack(itemHandler.getItem(i).getCount());
                if (stack.getItem() == ModItems.MUFFLER_UPGRADE.get()) {
                    ++muffler;
                }
            }
        }

        return muffler;
    }

    public static boolean getPusher(RestrictedItemStackHandler itemHandler, int[] upgradeSlots) {
        for(int i : upgradeSlots) {
            ItemResource resource = ItemResource.of(itemHandler.getItem(i));
            if (!resource.isEmpty()) {
                ItemStack stack = resource.toStack(itemHandler.getItem(i).getCount());
                if (stack.getItem() == ModItems.PUSHER_UPGRADE.get()) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean isUpgrade(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof UpgradeItem;
    }

    public static boolean canPlaceItemInContainer(ItemStack itemStack, int slotIndex, ResourceHandler<ItemResource> handler) {
        if (slotIndex >= 0 && slotIndex < handler.size()) {
            ItemResource slotResource = (ItemResource)handler.getResource(slotIndex);

            // Verifica se o slot está vazio
            if (slotResource.isEmpty()) {
                // Verifica se há espaço disponível no slot
                int slotCapacity = handler.getCapacityAsInt(slotIndex, ItemResource.of(itemStack));
                int stackCapacity = itemStack.getMaxStackSize();
                // O espaço disponível é o mínimo entre a capacidade do slot e o max stack size
                int availableSpace = Math.min(slotCapacity, stackCapacity);
                return itemStack.getCount() <= availableSpace;
            }

            // Verifica se os itens são compatíveis
            if (!itemStack.is(slotResource.getItem())) {
                return false;
            }

            if (!ItemStack.isSameItemSameComponents(itemStack, slotResource.toStack())) {
                return false;
            }

            // Verifica se há espaço para adicionar mais itens
            int slotCapacity = handler.getCapacityAsInt(slotIndex, slotResource);
            int stackCapacity = itemStack.getMaxStackSize();
            int slotCount = slotResource.toStack().getCount();
            int itemCount = itemStack.getCount();

            // O espaço máximo disponível é o mínimo entre a capacidade do slot e o max stack size
            int maxStackInSlot = Math.min(slotCapacity, stackCapacity);

            // Verifica se cabe o item inteiro no slot
            return (slotCount + itemCount) <= maxStackInSlot;
        }
        return false;
    }

    public static boolean canPlaceItemInContainer(ItemStack itemStack, int slotIndex, RestrictedItemStackHandler handler) {
        if (slotIndex >= 0 && slotIndex < handler.getContainerSize()) {
            ItemStack slotResource = handler.getItem(slotIndex);
            if (slotResource.isEmpty()) {
                return true;
            } else {
                if (!itemStack.is(slotResource.getItem())) {
                    return false;
                } else if (!ItemStack.isSameItemSameComponents(itemStack, slotResource)) {
                    return false;
                } else {
                    int slotCapacity = handler.getMaxStackSize(slotResource);
                    int stackCapacity = itemStack.getMaxStackSize();
                    int slotCount = slotResource.getCount();
                    int itemCount = itemStack.getCount();
                    if (itemCount + slotCount > slotCapacity) {
                        return false;
                    } else {
                        return itemCount + slotCount <= stackCapacity;
                    }
                }
            }
        } else {
            return false;
        }
    }

    public static boolean isComponent(ItemStack stack) {
        return stack.getItem() instanceof ComponentItem;
    }

    public static void useComponent(ItemStack component, Level level, BlockPos pos) {
        if (component.getItem() == ModItems.ANCESTRAL_COMPONENT.get()) {
            int uses = (Integer)component.getOrDefault(CoreDataComponents.ANCESTRAL_COMPONENT_USES, 1);
            boolean isInfinite = (Boolean)component.getOrDefault(CoreDataComponents.ANCESTRAL_COMPONENT_DURABILITY, false);
            if (uses <= 1 && !isInfinite) {
                component.shrink(1);
                SoundUtils.playSound(level, pos, SoundSource.BLOCKS, SoundEvents.LAVA_EXTINGUISH, 0.1F, 1.0F);
            } else if (isInfinite) {
                component.set(CoreDataComponents.ANCESTRAL_COMPONENT_USES, uses - 1);
            } else {
                component.set(CoreDataComponents.ANCESTRAL_COMPONENT_USES, uses - 1);
            }
        } else if (component.getDamageValue() >= component.getMaxDamage() && component.getItem() != ModItems.INFINITY_COMPONENT.get()) {
            component.shrink(1);
            SoundUtils.playSound(level, pos, SoundSource.BLOCKS, (SoundEvent)SoundEvents.ITEM_BREAK.value(), 0.1F, 1.0F);
        } else {
            component.setDamageValue(component.getDamageValue() + 1);
        }

    }

    public static boolean canInsert(ResourceHandler<ItemResource> itemHandler, int slots, ItemStack stack) {
        if (slots >= 0 && slots < itemHandler.size()) {
            ItemResource resource = (ItemResource)itemHandler.getResource(slots);
            return resource.isEmpty() && !isUpgrade(stack) && !isComponent(stack);
        } else {
            return false;
        }
    }

    public static void ejectItemsWhePusher(BlockPos pos, int[] componentSlot, int[] outputSlot, RestrictedItemStackHandler inventory, Level level) {
        if (getPusher(inventory, componentSlot)) {
            try {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity != null) {
                    int pusherSlot = getPusherSlot(inventory);
                    if (pusherSlot == -1) {
                        return;
                    }

                    ItemResource pusherResource = ItemResource.of(inventory.getItem(pusherSlot));
                    if (pusherResource.isEmpty()) {
                        return;
                    }

                    ItemStack pusherStack = pusherResource.toStack(inventory.getItem(pusherSlot).getCount());
                    String directionStr = (String)pusherStack.getOrDefault(CoreDataComponents.PUSHER_DIRECTION, "up");
                    Direction direction = getPushDirection(directionStr);
                    ResourceHandler destinationInventory = level.getCapability(Item.BLOCK, pos.relative(direction), null);
                    if (destinationInventory != null) {
                        for(int i : outputSlot) {
                            ItemResource outputResource = ItemResource.of(inventory.getItem(i));
                            if (!outputResource.isEmpty()) {
                                int outputAmount = inventory.getItem(i).getCount();
                                ItemStack outputStack = outputResource.toStack(outputAmount);
                                if (!outputStack.isEmpty()) {
                                    for(int j = 0; j < destinationInventory.size(); ++j) {
                                        ItemResource destResource = (ItemResource)destinationInventory.getResource(j);
                                        ItemStack destStack = destResource.isEmpty() ? ItemStack.EMPTY : destResource.toStack(destinationInventory.getAmountAsInt(j));
                                        if (destinationInventory.isValid(j, ItemResource.of(outputStack)) && (destStack.isEmpty() || destStack.getItem() == outputStack.getItem())) {
                                            int slotLimit = destinationInventory.getCapacityAsInt(j, ItemResource.EMPTY);

                                            try (Transaction transaction = Transaction.openRoot()) {
                                                if (destStack.isEmpty()) {
                                                    int inserted = destinationInventory.insert(j, ItemResource.of(outputStack), outputAmount, transaction);
                                                    if (inserted > 0) {
                                                        inventory.extractItem(i, inserted, transaction, false, false);
                                                        transaction.commit();
                                                        break;
                                                    }
                                                } else {
                                                    int destCount = destStack.getCount();
                                                    if (destCount + outputAmount <= slotLimit) {
                                                        int inserted = destinationInventory.insert(j, ItemResource.of(outputStack), outputAmount, transaction);
                                                        if (inserted > 0) {
                                                            inventory.extractItem(i, inserted, transaction, false, false);
                                                            inventory.extractItem(i, inserted, transaction, false, false);
                                                            transaction.commit();
                                                            break;
                                                        }
                                                    } else if (destCount + 1 <= slotLimit) {
                                                        int inserted = destinationInventory.insert(j, ItemResource.of(outputStack), 1, transaction);
                                                        if (inserted > 0) {
                                                            inventory.extractItem(i, 1, transaction, false, false);
                                                            transaction.commit();
                                                            ejectItemsWhePusher(pos, componentSlot, outputSlot, inventory, level);
                                                            break;
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }

    }

    private static int getPusherSlot(RestrictedItemStackHandler inventory) {
        for(int i = 0; i < inventory.getMaxStackSize(); ++i) {
            ItemResource resource = ItemResource.of(inventory.getItem(i));
            if (!resource.isEmpty()) {
                ItemStack stack = resource.toStack(inventory.getItem(i).getCount());
                if (stack.getItem() == ModItems.PUSHER_UPGRADE.get()) {
                    return i;
                }
            }
        }

        return -1;
    }

    private static void extractItem(RestrictedItemStackHandler handler, int slot, int amount) {
        if (slot >= 0 && slot < handler.getContainerSize() && amount > 0) {
            ItemResource resource = ItemResource.of(handler.getItem(slot));
            if (!resource.isEmpty()) {
                try (Transaction transaction = Transaction.openRoot()) {
                    handler.extractItem(slot, amount, transaction, false, false);
                    transaction.commit();
                }

            }
        }
    }

    private static void insertItem(RestrictedItemStackHandler handler, int slot, ItemStack stack) {
        if (slot >= 0 && slot < handler.getContainerSize() && !stack.isEmpty()) {
            try (Transaction transaction = Transaction.openRoot()) {
                handler.insertItem(slot, stack, transaction, false, false);
                transaction.commit();
            }

        }
    }
}
