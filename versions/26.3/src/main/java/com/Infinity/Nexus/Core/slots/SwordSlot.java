package com.Infinity.Nexus.Core.slots;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.NotNull;

public class SwordSlot extends RestrictiveSlot {
    public SwordSlot(RestrictedItemStackHandler itemHandler,
                     int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition, 1);
    }
    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return stack.has(DataComponents.WEAPON);
    }
}