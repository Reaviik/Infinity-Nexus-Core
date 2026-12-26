package com.Infinity.Nexus.Core.utils;


import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public abstract class ModEnergyStorage extends SimpleEnergyHandler {
    public ModEnergyStorage(int capacity, int maxTransfer) {
        super(capacity, maxTransfer);
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        int extractedEnergy = super.extract(amount, transaction);
        if(extractedEnergy != 0) {
            onEnergyChanged();
        }

        return extractedEnergy;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        int receiveEnergy = super.insert(amount, transaction);
        if(receiveEnergy != 0) {
            onEnergyChanged();
        }

        return receiveEnergy;
    }

    public int setEnergy(int energy) {
        this.energy = energy;
        return energy;
    }

    public abstract void onEnergyChanged();

}