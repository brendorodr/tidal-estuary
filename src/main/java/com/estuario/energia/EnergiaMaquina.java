package com.estuario.energia;

import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Armazenamento de energia (FE) das maquinas. Os metodos de IEnergyStorage respeitam
 * os limites de entrada/saida; gerar() e retirar() sao para uso interno da maquina.
 */
public class EnergiaMaquina implements IEnergyStorage {
    private int energia;
    private final int capacidade;
    private final int entrada;
    private final int saida;
    private final Runnable aoMudar;
    private int recebidoNoTick;

    public EnergiaMaquina(int capacidade, int entrada, int saida, Runnable aoMudar) {
        this.capacidade = capacidade;
        this.entrada = entrada;
        this.saida = saida;
        this.aoMudar = aoMudar;
    }

    @Override
    public int receiveEnergy(int max, boolean simular) {
        if (entrada <= 0) return 0;
        int r = Math.min(capacidade - energia, Math.min(entrada, max));
        if (!simular && r > 0) {
            energia += r;
            recebidoNoTick += r;
            aoMudar.run();
        }
        return Math.max(r, 0);
    }

    @Override
    public int extractEnergy(int max, boolean simular) {
        if (saida <= 0) return 0;
        int r = Math.min(energia, Math.min(saida, max));
        if (!simular && r > 0) {
            energia -= r;
            aoMudar.run();
        }
        return Math.max(r, 0);
    }

    @Override
    public int getEnergyStored() {
        return energia;
    }

    @Override
    public int getMaxEnergyStored() {
        return capacidade;
    }

    @Override
    public boolean canExtract() {
        return saida > 0;
    }

    @Override
    public boolean canReceive() {
        return entrada > 0;
    }

    /** Coloca energia ignorando o limite de entrada (geracao propria). */
    public int gerar(int quantidade) {
        int r = Math.max(0, Math.min(capacidade - energia, quantidade));
        if (r > 0) {
            energia += r;
            aoMudar.run();
        }
        return r;
    }

    /** Tira energia ignorando o limite de saida. */
    public int retirar(int quantidade) {
        int r = Math.max(0, Math.min(energia, quantidade));
        if (r > 0) {
            energia -= r;
            aoMudar.run();
        }
        return r;
    }

    public void definir(int valor) {
        energia = Math.max(0, Math.min(capacidade, valor));
    }

    public boolean cheio() {
        return energia >= capacidade;
    }

    /** Quanto entrou por receiveEnergy desde a ultima chamada (zera o contador). */
    public int consumirRecebido() {
        int r = recebidoNoTick;
        recebidoNoTick = 0;
        return r;
    }

    public int saidaMaxima() {
        return saida;
    }

    /** Visao para outros mods: so deixa tirar energia. */
    public IEnergyStorage somenteSaida() {
        return new Visao(this, false, true);
    }

    /** Visao para outros mods: so deixa colocar energia. */
    public IEnergyStorage somenteEntrada() {
        return new Visao(this, true, false);
    }

    private record Visao(EnergiaMaquina base, boolean recebe, boolean extrai) implements IEnergyStorage {
        @Override
        public int receiveEnergy(int max, boolean simular) {
            return recebe ? base.receiveEnergy(max, simular) : 0;
        }

        @Override
        public int extractEnergy(int max, boolean simular) {
            return extrai ? base.extractEnergy(max, simular) : 0;
        }

        @Override
        public int getEnergyStored() {
            return base.getEnergyStored();
        }

        @Override
        public int getMaxEnergyStored() {
            return base.getMaxEnergyStored();
        }

        @Override
        public boolean canExtract() {
            return extrai && base.canExtract();
        }

        @Override
        public boolean canReceive() {
            return recebe && base.canReceive();
        }
    }
}
