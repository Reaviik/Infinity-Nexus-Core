package com.Infinity.Nexus.Core.slots;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.NotNull;

public class FluidItemSlot extends RestrictiveSlot {
    public FluidItemSlot(RestrictedItemStackHandler itemHandler,
                         int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition, 1);

    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        //TODO Try fix
        return stack.getCapability(Capabilities.Fluid.ITEM, null) != null;
    }
}