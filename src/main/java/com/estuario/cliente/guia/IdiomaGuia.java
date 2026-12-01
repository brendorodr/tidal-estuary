package com.estuario.cliente.guia;

import com.estuario.Estuario;
import com.estuario.cliente.ConfigClienteEstuario;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.GsonHelper;

/**
 * Textos do guia num idioma escolhido dentro do livro, sem depender do idioma do jogo.
 * Le direto assets/estuario/lang/<idioma>.json.
 */
public final class IdiomaGuia {
    public static final String PT = "pt_br";
    public static final String EN = "en_us";

    private static final Map<String, Map<String, String>> CACHE = new HashMap<>();

    private IdiomaGuia() {}

    /** Idioma atual do livro (o salvo na config, ou o do jogo na primeira vez). */
    public static String atual() {
        String salvo;
        try {
            salvo = ConfigClienteEstuario.IDIOMA_GUIA.get();
        } catch (IllegalStateException naoCarregada) {
            salvo = "auto";
        }
        if (PT.equals(salvo) || EN.equals(salvo)) return salvo;
        String jogo = Minecraft.getInstance().getLanguageManager().getSelected();
        return jogo != null && jogo.startsWith("pt") ? PT : EN;
    }

    public static void escolher(String idioma) {
        try {
            ConfigClienteEstuario.IDIOMA_GUIA.set(idioma);
            ConfigClienteEstuario.IDIOMA_GUIA.save();
        } catch (IllegalStateException naoCarregada) {
            // sem config carregada: vale so ate fechar o jogo
        }
        escolhidoNaSessao = idioma;
    }

    private static String escolhidoNaSessao;

    private static String idiomaEfetivo() {
        return escolhidoNaSessao != null ? escolhidoNaSessao : atual();
    }

    /** Texto da chave no idioma do livro (cai para o idioma do jogo se faltar). */
    public static String texto(String chave) {
        String t = tabela(idiomaEfetivo()).get(chave);
        return t != null ? t : Component.translatable(chave).getString();
    }

    public static Component componente(String chave) {
        return Component.literal(texto(chave));
    }

    public static String idioma() {
        return idiomaEfetivo();
    }

    private static Map<String, String> tabela(String idioma) {
        return CACHE.computeIfAbsent(idioma, IdiomaGuia::carregar);
    }

    private static Map<String, String> carregar(String idioma) {
        Map<String, String> mapa = new HashMap<>();
        Optional<Resource> arquivo = Minecraft.getInstance().getResourceManager()
                .getResource(Estuario.id("lang/" + idioma + ".json"));
        if (arquivo.isEmpty()) return mapa;
        try (Reader leitor = arquivo.get().openAsReader()) {
            JsonObject json = GsonHelper.parse(leitor);
            for (Map.Entry<String, JsonElement> e : json.entrySet()) {
                if (e.getValue().isJsonPrimitive()) mapa.put(e.getKey(), e.getValue().getAsString());
            }
        } catch (Exception erro) {
            Estuario.LOGGER.warn("Nao foi possivel ler lang/{}.json do guia", idioma, erro);
        }
        return mapa;
    }

    /** Limpa o cache (ex.: depois de recarregar os resource packs). */
    public static void limparCache() {
        CACHE.clear();
    }
}
