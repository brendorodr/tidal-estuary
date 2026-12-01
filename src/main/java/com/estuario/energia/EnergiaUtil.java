package com.estuario.energia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class EnergiaUtil {
    private EnergiaUtil() {}

    /** Envia energia para os blocos vizinhos (cabos, maquinas, acumuladores). Devolve o total enviado. */
    public static int empurrar(Level level, BlockPos pos, EnergiaMaquina fonte, int max, Direction... lados) {
        int enviado = 0;
        for (Direction lado : lados) {
            if (enviado >= max || fonte.getEnergyStored() <= 0) break;
            IEnergyStorage alvo = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(lado), lado.getOpposite());
            if (alvo == null || !alvo.canReceive()) continue;
            int pode = Math.min(max - enviado, fonte.getEnergyStored());
            int aceito = alvo.receiveEnergy(pode, false);
            fonte.retirar(aceito);
            enviado += aceito;
        }
        return enviado;
    }

    /** Carrega um item que guarda energia (bateria de qualquer mod). */
    public static int carregarItem(ItemStack item, EnergiaMaquina fonte, int max) {
        if (item.isEmpty() || fonte.getEnergyStored() <= 0) return 0;
        IEnergyStorage alvo = item.getCapability(Capabilities.EnergyStorage.ITEM);
        if (alvo == null || !alvo.canReceive()) return 0;
        int aceito = alvo.receiveEnergy(Math.min(max, fonte.getEnergyStored()), false);
        return fonte.retirar(aceito);
    }

    /** Descarrega um item que guarda energia para dentro da maquina. */
    public static int descarregarItem(ItemStack item, EnergiaMaquina destino, int max) {
        if (item.isEmpty() || destino.cheio()) return 0;
        IEnergyStorage origem = item.getCapability(Capabilities.EnergyStorage.ITEM);
        if (origem == null || !origem.canExtract()) return 0;
        int espaco = destino.getMaxEnergyStored() - destino.getEnergyStored();
        int tirado = origem.extractEnergy(Math.min(max, espaco), false);
        return destino.gerar(tirado);
    }

    public static boolean guardaEnergia(ItemStack item) {
        return item.getCapability(Capabilities.EnergyStorage.ITEM) != null;
    }
}
