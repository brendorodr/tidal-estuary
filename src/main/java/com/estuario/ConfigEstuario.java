package com.estuario;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Config comum (config/estuario-common.toml). */
public final class ConfigEstuario {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue DAR_GUIA_AO_ENTRAR;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        DAR_GUIA_AO_ENTRAR = b
                .comment("Dar o Guia do Estuario a cada jogador na primeira vez que ele entra no mundo/servidor.",
                        "Give the Estuary Guide to each player the first time they join the world/server.")
                .define("darGuiaAoEntrar", true);
        SPEC = b.build();
    }

    /** Le a opcao sem quebrar se a config ainda nao carregou (vale o padrao). */
    public static boolean darGuia() {
        try {
            return DAR_GUIA_AO_ENTRAR.get();
        } catch (IllegalStateException naoCarregada) {
            return true;
        }
    }

    private ConfigEstuario() {}
}
