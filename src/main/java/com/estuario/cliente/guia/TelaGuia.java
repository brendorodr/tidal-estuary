package com.estuario.cliente.guia;

import com.estuario.Estuario;
import com.estuario.maquina.TipoMaquina;
import com.estuario.registro.ModBlocks;
import com.estuario.registro.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.lwjgl.glfw.GLFW;

/**
 * Livro-guia do mod: duas paginas por vez, sumario clicavel, icones e receitas desenhadas.
 * Os textos vem do arquivo de traducao (guia.estuario.<capitulo>.titulo / .texto);
 * cada "\n" no texto vira um novo paragrafo.
 */
public class TelaGuia extends Screen {
    private static final int L = 292, A = 188;
    private static final int PAG_L = 120, PAG_A = 148;
    private static final int COR_TEXTO = 0xFF3A2E24;
    private static final int COR_TITULO = 0xFF1F4E5A;

    /** Um capitulo do guia. */
    private record Capitulo(String id, Supplier<ItemStack> icone, List<String> receitas) {}

    private static final List<Capitulo> CAPITULOS = List.of(
            new Capitulo("inicio", () -> new ItemStack(ModItems.GUIA_DO_ESTUARIO.get()), List.of("guia_do_estuario")),
            new Capitulo("mare", () -> new ItemStack(Items.CLOCK), List.of()),
            new Capitulo("moinho", () -> maquina(TipoMaquina.MOINHO, 0), List.of("moinho_de_mare")),
            new Capitulo("turbina", () -> maquina(TipoMaquina.TURBINA, 0), List.of("turbina_de_mare")),
            new Capitulo("comporta", () -> maquina(TipoMaquina.COMPORTA, 0), List.of("comporta", "concreto_de_barragem")),
            new Capitulo("membrana", () -> maquina(TipoMaquina.MEMBRANA, 0), List.of("membrana_osmotica", "filtro_osmotico")),
            new Capitulo("acumulador", () -> maquina(TipoMaquina.ACUMULADOR, 0), List.of("acumulador_de_mare")),
            new Capitulo("cabos", () -> new ItemStack(ModBlocks.CABOS.get(0).get()), List.of("cabo_de_cobre", "cabo_reforcado")),
            new Capitulo("tiers", () -> maquina(TipoMaquina.TURBINA, 2), List.of("turbina_de_mare_reforcada", "turbina_de_mare_avancada")));

    private static ItemStack maquina(TipoMaquina tipo, int tier) {
        return new ItemStack(ModBlocks.MAQUINAS.get(tipo).get(tier).get());
    }

    /** Lembra a ultima pagina aberta enquanto o jogo estiver aberto. */
    private static int ultimoEspalhamento;

    private final List<List<Elemento>> paginas = new ArrayList<>();
    private final List<Integer> inicioCapitulo = new ArrayList<>();
    private final List<Clicavel> clicaveis = new ArrayList<>();
    private int espalhamento;
    private int x0, y0;
    private ItemStack sobMouse = ItemStack.EMPTY;
    private PageButton avancar, voltar;
    private Button botaoPt, botaoEn;

    public TelaGuia() {
        super(Component.translatable("guia.estuario.titulo"));
    }

    // ------------------------------------------------------------------ montagem
    @Override
    protected void init() {
        x0 = (width - L) / 2;
        y0 = (height - A) / 2;
        if (paginas.isEmpty()) montar();
        espalhamento = Math.min(ultimoEspalhamento, totalEspalhamentos() - 1);

        voltar = addRenderableWidget(new PageButton(x0 + 14, y0 + A - 22, false, b -> mudar(-1), true));
        avancar = addRenderableWidget(new PageButton(x0 + L - 37, y0 + A - 22, true, b -> mudar(1), true));
        addRenderableWidget(Button.builder(IdiomaGuia.componente("guia.estuario.sumario"), b -> irPara(0))
                .bounds(x0 + L / 2 - 32, y0 + A - 23, 64, 16).build());

        // escolha do idioma do livro (independente do idioma do jogo)
        int yIdioma = Math.max(2, y0 - 18);
        botaoPt = addRenderableWidget(Button.builder(Component.literal("PT"), b -> trocarIdioma(IdiomaGuia.PT))
                .bounds(x0 + L - 58, yIdioma, 28, 16).build());
        botaoEn = addRenderableWidget(Button.builder(Component.literal("EN"), b -> trocarIdioma(IdiomaGuia.EN))
                .bounds(x0 + L - 28, yIdioma, 28, 16).build());
        botaoPt.active = !IdiomaGuia.PT.equals(IdiomaGuia.idioma());
        botaoEn.active = !IdiomaGuia.EN.equals(IdiomaGuia.idioma());
        atualizarBotoes();
    }

    private void trocarIdioma(String idioma) {
        if (idioma.equals(IdiomaGuia.idioma())) return;
        IdiomaGuia.escolher(idioma);
        paginas.clear();
        inicioCapitulo.clear();
        int esp = espalhamento;
        rebuildWidgets();          // chama init(): remonta as paginas no idioma novo
        irParaEspalhamento(esp);
    }

    private void montar() {
        List<Elemento> sumario = new ArrayList<>();
        sumario.add(new Cabecalho(new ItemStack(ModItems.GUIA_DO_ESTUARIO.get()), IdiomaGuia.componente("guia.estuario.titulo")));
        adicionarTexto(sumario, "guia.estuario.subtitulo");
        sumario.add(new Espaco(6));
        for (int i = 0; i < CAPITULOS.size(); i++) sumario.add(new EntradaSumario(CAPITULOS.get(i), i));
        paginar(sumario);

        for (Capitulo c : CAPITULOS) {
            inicioCapitulo.add(paginas.size());
            List<Elemento> els = new ArrayList<>();
            els.add(new Cabecalho(c.icone().get(), IdiomaGuia.componente("guia.estuario." + c.id() + ".titulo")));
            adicionarTexto(els, "guia.estuario." + c.id() + ".texto");
            for (String r : c.receitas()) els.add(new Receita(Estuario.id(r)));
            paginar(els);
        }
        if (paginas.size() % 2 == 1) paginas.add(new ArrayList<>());
    }

    private void adicionarTexto(List<Elemento> els, String chave) {
        String[] paragrafos = IdiomaGuia.texto(chave).split("\n");
        for (int p = 0; p < paragrafos.length; p++) {
            if (p > 0) els.add(new Espaco(4));
            for (FormattedCharSequence linha : font.split(Component.literal(paragrafos[p]), PAG_L)) {
                els.add(new Linha(linha));
            }
        }
    }

    /** Cada bloco comeca numa pagina nova e quebra quando a pagina enche. */
    private void paginar(List<Elemento> els) {
        List<Elemento> atual = new ArrayList<>();
        int usado = 0;
        for (Elemento e : els) {
            if (usado + e.altura() > PAG_A && !atual.isEmpty()) {
                paginas.add(atual);
                atual = new ArrayList<>();
                usado = 0;
                if (e instanceof Espaco) continue;
            }
            atual.add(e);
            usado += e.altura();
        }
        paginas.add(atual);
    }

    private int totalEspalhamentos() {
        return Math.max(1, (paginas.size() + 1) / 2);
    }

    private void mudar(int delta) {
        irParaEspalhamento(espalhamento + delta);
    }

    private void irPara(int pagina) {
        irParaEspalhamento(pagina / 2);
    }

    private void irParaEspalhamento(int e) {
        espalhamento = Math.max(0, Math.min(totalEspalhamentos() - 1, e));
        ultimoEspalhamento = espalhamento;
        atualizarBotoes();
    }

    private void atualizarBotoes() {
        if (voltar != null) voltar.visible = espalhamento > 0;
        if (avancar != null) avancar.visible = espalhamento < totalEspalhamentos() - 1;
    }

    // ------------------------------------------------------------------ desenho
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        super.renderBackground(g, mouseX, mouseY, parcial);
        // capa
        g.fill(x0, y0, x0 + L, y0 + A, 0xFF143840);
        g.fill(x0 + 2, y0 + 2, x0 + L - 2, y0 + A - 2, 0xFF1F4E5A);
        // paginas
        int meio = x0 + L / 2;
        g.fill(x0 + 7, y0 + 6, meio - 1, y0 + A - 6, 0xFFE9DDC3);
        g.fill(meio + 1, y0 + 6, x0 + L - 7, y0 + A - 6, 0xFFE9DDC3);
        g.fill(x0 + 8, y0 + 7, meio - 2, y0 + A - 7, 0xFFF4EBD6);
        g.fill(meio + 2, y0 + 7, x0 + L - 8, y0 + A - 7, 0xFFF4EBD6);
        // dobra central
        g.fillGradient(meio - 6, y0 + 7, meio - 1, y0 + A - 7, 0x00000000, 0x22000000);
        g.fillGradient(meio + 1, y0 + 7, meio + 6, y0 + A - 7, 0x22000000, 0x00000000);
        g.fill(meio - 1, y0 + 6, meio + 1, y0 + A - 6, 0xFF143840);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        super.render(g, mouseX, mouseY, parcial);
        sobMouse = ItemStack.EMPTY;
        clicaveis.clear();
        int esq = espalhamento * 2;
        desenharPagina(g, esq, x0 + 18, y0 + 14, mouseX, mouseY);
        desenharPagina(g, esq + 1, x0 + L / 2 + 10, y0 + 14, mouseX, mouseY);

        // numeros das paginas
        String n1 = String.valueOf(esq + 1), n2 = String.valueOf(esq + 2);
        g.drawString(font, n1, x0 + L / 4 - font.width(n1) / 2 + 2, y0 + A - 19, 0xFF9C8B6E, false);
        if (esq + 1 < paginas.size()) {
            g.drawString(font, n2, x0 + 3 * L / 4 - font.width(n2) / 2 - 2, y0 + A - 19, 0xFF9C8B6E, false);
        }
        if (!sobMouse.isEmpty()) g.renderTooltip(font, sobMouse, mouseX, mouseY);
    }

    private void desenharPagina(GuiGraphics g, int indice, int x, int y, int mx, int my) {
        if (indice < 0 || indice >= paginas.size()) return;
        int cy = y;
        for (Elemento e : paginas.get(indice)) {
            e.desenhar(g, x, cy, mx, my);
            cy += e.altura();
        }
    }

    private void itemComTooltip(GuiGraphics g, ItemStack stack, int x, int y, int mx, int my) {
        if (stack.isEmpty()) return;
        g.renderItem(stack, x, y);
        g.renderItemDecorations(font, stack, x, y);
        if (mx >= x && mx < x + 16 && my >= y && my < y + 16) sobMouse = stack;
    }

    // ------------------------------------------------------------------ entrada
    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        if (botao == 0) {
            for (Clicavel c : clicaveis) {
                if (mx >= c.x && mx < c.x + c.l && my >= c.y && my < c.y + c.a) {
                    irPara(inicioCapitulo.get(c.capitulo));
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, botao);
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (tecla == GLFW.GLFW_KEY_RIGHT || tecla == GLFW.GLFW_KEY_PAGE_DOWN) {
            mudar(1);
            return true;
        }
        if (tecla == GLFW.GLFW_KEY_LEFT || tecla == GLFW.GLFW_KEY_PAGE_UP) {
            mudar(-1);
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (sy != 0) {
            mudar(sy < 0 ? 1 : -1);
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------ elementos
    private interface Elemento {
        int altura();

        void desenhar(GuiGraphics g, int x, int y, int mx, int my);
    }

    private record Clicavel(int x, int y, int l, int a, int capitulo) {}

    private final class Espaco implements Elemento {
        private final int h;

        Espaco(int h) {
            this.h = h;
        }

        public int altura() {
            return h;
        }

        public void desenhar(GuiGraphics g, int x, int y, int mx, int my) {
        }
    }

    private final class Linha implements Elemento {
        private final FormattedCharSequence texto;

        Linha(FormattedCharSequence texto) {
            this.texto = texto;
        }

        public int altura() {
            return 10;
        }

        public void desenhar(GuiGraphics g, int x, int y, int mx, int my) {
            g.drawString(font, texto, x, y, COR_TEXTO, false);
        }
    }

    private final class Cabecalho implements Elemento {
        private final ItemStack icone;
        private final Component titulo;

        Cabecalho(ItemStack icone, Component titulo) {
            this.icone = icone;
            this.titulo = titulo;
        }

        public int altura() {
            return 24;
        }

        public void desenhar(GuiGraphics g, int x, int y, int mx, int my) {
            itemComTooltip(g, icone, x, y, mx, my);
            g.drawString(font, titulo.copy().withStyle(s -> s.withBold(true)), x + 20, y + 4, COR_TITULO, false);
            g.fill(x, y + 19, x + PAG_L, y + 20, 0x553A2E24);
        }
    }

    private final class EntradaSumario implements Elemento {
        private final Capitulo capitulo;
        private final int indice;

        EntradaSumario(Capitulo capitulo, int indice) {
            this.capitulo = capitulo;
            this.indice = indice;
        }

        public int altura() {
            return 15;
        }

        public void desenhar(GuiGraphics g, int x, int y, int mx, int my) {
            boolean sobre = mx >= x && mx < x + PAG_L && my >= y && my < y + 14;
            g.pose().pushPose();
            g.pose().translate(x, y + 1, 0);
            g.pose().scale(0.75f, 0.75f, 1f);
            g.renderItem(capitulo.icone().get(), 0, 0);
            g.pose().popPose();
            Component nome = IdiomaGuia.componente("guia.estuario." + capitulo.id() + ".titulo");
            if (sobre) nome = nome.copy().withStyle(s -> s.withUnderlined(true));
            g.drawString(font, nome, x + 16, y + 3, sobre ? COR_TITULO : COR_TEXTO, false);
            clicaveis.add(new Clicavel(x, y, PAG_L, 14, indice));
        }
    }

    private final class Receita implements Elemento {
        private final ResourceLocation id;

        Receita(ResourceLocation id) {
            this.id = id;
        }

        public int altura() {
            return 64;
        }

        public void desenhar(GuiGraphics g, int x, int y, int mx, int my) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            Optional<RecipeHolder<?>> holder = mc.level.getRecipeManager().byKey(id);
            int gx = x + 2, gy = y + 4;
            for (int i = 0; i < 9; i++) slot(g, gx + (i % 3) * 18, gy + (i / 3) * 18);
            slot(g, gx + 82, gy + 18);
            g.drawString(font, "→", gx + 62, gy + 22, COR_TEXTO, false);
            if (holder.isEmpty()) return;

            Recipe<?> receita = holder.get().value();
            NonNullList<Ingredient> ingredientes = receita.getIngredients();
            int larguraReceita = receita instanceof ShapedRecipe s ? s.getWidth() : 3;
            long tempo = Util.getMillis() / 1000;
            for (int i = 0; i < ingredientes.size(); i++) {
                ItemStack[] opcoes = ingredientes.get(i).getItems();
                if (opcoes.length == 0) continue;
                ItemStack stack = opcoes[(int) (tempo % opcoes.length)];
                int col = i % larguraReceita, lin = i / larguraReceita;
                itemComTooltip(g, stack, gx + col * 18 + 1, gy + lin * 18 + 1, mx, my);
            }
            itemComTooltip(g, receita.getResultItem(mc.level.registryAccess()), gx + 83, gy + 19, mx, my);
        }

        private void slot(GuiGraphics g, int x, int y) {
            g.fill(x, y, x + 18, y + 18, 0xFF8B7A5E);
            g.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFF8E8);
            g.fill(x + 1, y + 1, x + 17, y + 17, 0xFFD8CBB0);
        }
    }
}
