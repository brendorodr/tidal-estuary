package com.estuario.maquina;

import net.minecraft.network.chat.Component;

/** O que a maquina esta fazendo, mostrado na tela. */
public enum Status {
    GERANDO, SEM_AGUA, MARE_PARADA, SEM_GRADIENTE, SEM_FILTRO, CHEIO, SEM_MARE, ABERTA, FECHADA, ATIVO, OCIOSO;

    public Component texto() {
        return Component.translatable("status.estuario." + name().toLowerCase());
    }

    public boolean bom() {
        return this == GERANDO || this == ATIVO || this == ABERTA || this == MARE_PARADA;
    }

    public static Status de(int i) {
        Status[] v = values();
        return i >= 0 && i < v.length ? v[i] : OCIOSO;
    }
}
