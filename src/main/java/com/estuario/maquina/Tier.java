package com.estuario.maquina;

/** Tiers dos geradores e acumuladores. */
public enum Tier {
    BASICO("basico", 1, 1, 1.0f),
    REFORCADO("reforcado", 3, 4, 1.5f),
    AVANCADO("avancado", 8, 16, 2.2f);

    /** Parte do nome da textura: textures/block/<modelo>_<sufixo>.png */
    public final String sufixo;
    /** Multiplicador de geracao (geradores). */
    public final int multGeracao;
    /** Multiplicador de capacidade/transferencia (acumuladores). */
    public final int multArmazenamento;
    /** Velocidade da animacao. */
    public final float velocidade;

    Tier(String sufixo, int multGeracao, int multArmazenamento, float velocidade) {
        this.sufixo = sufixo;
        this.multGeracao = multGeracao;
        this.multArmazenamento = multArmazenamento;
        this.velocidade = velocidade;
    }

    public String chaveTraducao() {
        return "tier.estuario." + sufixo;
    }
}
