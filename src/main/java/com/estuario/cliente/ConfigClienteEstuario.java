package com.estuario.cliente;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Config do cliente (config/estuario-client.toml). */
public final class ConfigClienteEstuario {
    public static final ModConfigSpec SPEC;
    /** Idioma do Guia do Estuario: "auto" (segue o jogo), "pt_br" ou "en_us". */
    public static final ModConfigSpec.ConfigValue<String> IDIOMA_GUIA;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        IDIOMA_GUIA = b
                .comment("Idioma do Guia do Estuario: auto, pt_br ou en_us. / Estuary Guide language: auto, pt_br or en_us.")
                .define("idiomaGuia", "auto", v -> v instanceof String s && (s.equals("auto") || s.equals("pt_br") || s.equals("en_us")));
        SPEC = b.build();
    }

    private ConfigClienteEstuario() {}
}
