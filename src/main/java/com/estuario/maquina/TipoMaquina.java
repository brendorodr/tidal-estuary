package com.estuario.maquina;

/**
 * Cada familia de maquina. Os numeros sao do Tier I; os outros tiers multiplicam
 * (geradores: x3 e x8; acumuladores: x4 e x16).
 */
public enum TipoMaquina {
    //           modelo                 FE/t   capacidade  saida/transf.  slots
    MOINHO("moinho_de_mare", 20, 20_000, 200, 1),
    TURBINA("turbina_de_mare", 40, 40_000, 400, 1),
    MEMBRANA("membrana_osmotica", 12, 20_000, 200, 2),
    ACUMULADOR("acumulador_de_mare", 0, 500_000, 1_000, 2),
    COMPORTA("comporta", 0, 0, 0, 0);

    public final String modelo;
    private final int geracaoBase;
    private final int capacidadeBase;
    private final int saidaBase;
    public final int slots;

    TipoMaquina(String modelo, int geracaoBase, int capacidadeBase, int saidaBase, int slots) {
        this.modelo = modelo;
        this.geracaoBase = geracaoBase;
        this.capacidadeBase = capacidadeBase;
        this.saidaBase = saidaBase;
        this.slots = slots;
    }

    public boolean ehGerador() {
        return geracaoBase > 0;
    }

    public int geracao(Tier t) {
        return geracaoBase * t.multGeracao;
    }

    public int capacidade(Tier t) {
        return capacidadeBase * (this == ACUMULADOR ? t.multArmazenamento : t.multGeracao);
    }

    public int saida(Tier t) {
        return saidaBase * (this == ACUMULADOR ? t.multArmazenamento : t.multGeracao);
    }

    public String chaveDica() {
        return switch (this) {
            case MOINHO -> "tooltip.estuario.moinho";
            case TURBINA -> "tooltip.estuario.turbina";
            case MEMBRANA -> "tooltip.estuario.membrana";
            case ACUMULADOR -> "tooltip.estuario.acumulador";
            case COMPORTA -> "tooltip.estuario.comporta";
        };
    }
}
