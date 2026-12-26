package com.Infinity.Nexus.Core.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.List;

/*
 *  BluSunrize
 *  Copyright (c) 2021
 *
 *  This code is licensed under "Blu's License of Common Sense"
 *  https://github.com/BluSunrize/ImmersiveEngineering/blob/1.19.2/LICENSE
 *
 *  Slightly Modified Version by: Kaupenjoe
 *  Updated to use EnergyHandler
 */
public class EnergyInfoArea {
    private final int xPos;
    private final int yPos;
    private final int width;
    private final int height;
    private final EnergyHandler energy;

    public EnergyInfoArea(int xMin, int yMin, EnergyHandler energy) {
        this(xMin, yMin, energy, 6, 62);
    }

    public EnergyInfoArea(int xMin, int yMin, EnergyHandler energy, int width, int height) {
        xPos = xMin;
        yPos = yMin;
        this.width = width;
        this.height = height;
        this.energy = energy;
    }

    public List<Component> getTooltips() {
        return List.of(Component.literal(energy.getAmountAsInt()+" / "+energy.getCapacityAsInt()+" FE"));
    }

    public void render(GuiGraphicsExtractor guiGraphics) {
        int stored = energy.getAmountAsInt();
        int capacity = energy.getCapacityAsInt();

        if (capacity > 0) {
            int storedHeight = (int) (height * (stored / (float) capacity));
            guiGraphics.fillGradient(
                    xPos,
                    yPos + (height - storedHeight),
                    xPos + width,
                    yPos + height,
                    0x99D60000,
                    0x99D60000
            );
        }
    }

    public void renderHorizontal(GuiGraphicsExtractor guiGraphics) {
        int stored = energy.getAmountAsInt();
        int capacity = energy.getCapacityAsInt();

        if (capacity > 0) {
            int filledWidth = (int) (width * ((float) stored / capacity));
            guiGraphics.fillGradient(
                    xPos,
                    yPos,
                    xPos + filledWidth,
                    yPos + height,
                    0x99D60000,
                    0x99D60000
            );
        }
    }

    // Método para obter o energy handler
    public EnergyHandler getEnergyHandler() {
        return energy;
    }

    // Método para obter a energia armazenada como int
    public int getStored() {
        return energy.getAmountAsInt();
    }

    // Método para obter a capacidade como int
    public int getCapacity() {
        return energy.getCapacityAsInt();
    }

    // Método para obter a porcentagem de energia
    public float getPercentage() {
        int capacity = energy.getCapacityAsInt();
        return capacity > 0 ? (float) energy.getAmountAsInt() / capacity : 0f;
    }

    // Método para verificar se está cheio
    public boolean isFull() {
        return energy.getAmountAsInt() >= energy.getCapacityAsInt();
    }

    // Método para verificar se está vazio
    public boolean isEmpty() {
        return energy.getAmountAsInt() <= 0;
    }

    // Método para inserir energia (com transação)
    public int insertEnergy(int amount, boolean simulate) {
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = energy.insert(amount, transaction);
            if (!simulate && inserted > 0) {
                transaction.commit();
            }
            return inserted;
        }
    }

    // Método para extrair energia (com transação)
    public int extractEnergy(int amount, boolean simulate) {
        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = energy.extract(amount, transaction);
            if (!simulate && extracted > 0) {
                transaction.commit();
            }
            return extracted;
        }
    }
}