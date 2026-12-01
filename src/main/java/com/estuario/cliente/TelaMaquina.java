package com.estuario.cliente;

import com.estuario.maquina.Mare;
import com.estuario.maquina.Status;
import com.estuario.maquina.TipoMaquina;
import com.estuario.menu.MaquinaMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;

/**
 * Tela de todas as maquinas. O fundo e desenhado em codigo (estilo vanilla), com
 * barra de energia, slots da maquina, painel de informacoes e botoes da comporta.
 */
public class TelaMaquina extends AbstractContainerScreen<MaquinaMenu> {
    private static final int BARRA_X = 8, BARRA_Y = 18, BARRA_L = 14, BARRA_A = 54;
    private static final int PAINEL_X = 26, PAINEL_Y = 17, PAINEL_L = 120, PAINEL_A = 56;

    private final TipoMaquina tipo;
    private Button botaoAbrir;
    private Button botaoRedstone;

    public TelaMaquina(MaquinaMenu menu, Inventory inventario, Component titulo) {
        super(menu, inventario, titulo);
        this.tipo = menu.maquina.getTipo();
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = imageHeight - 94;
    }

    private boolean temEnergia() {
        return tipo != TipoMaquina.COMPORTA;
    }

    @Override
    protected void init() {
        super.init();
        if (tipo == TipoMaquina.COMPORTA) {
            botaoAbrir = addRenderableWidget(Button.builder(Component.empty(), b -> clicar(0))
                    .bounds(leftPos + 8, topPos + 52, 50, 20).build());
            botaoRedstone = addRenderableWidget(Button.builder(Component.empty(), b -> clicar(1))
                    .bounds(leftPos + 60, topPos + 52, 108, 20).build());
            atualizarBotoes();
        }
    }

    private void clicar(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private void atualizarBotoes() {
        if (botaoAbrir == null) return;
        boolean aberta = menu.status() == Status.ABERTA;
        botaoAbrir.setMessage(Component.translatable(aberta ? "gui.estuario.fechar" : "gui.estuario.abrir"));
        botaoRedstone.setMessage(Component.translatable("gui.estuario.redstone." + Math.max(0, Math.min(2, menu.producao()))));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        atualizarBotoes();
    }

    // ------------------------------------------------------------------ desenho
    @Override
    protected void renderBg(GuiGraphics g, float parcial, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        // painel principal estilo vanilla
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF000000);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFFFFFFFF);
        g.fill(x + 2, y + 2, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFFC6C6C6);

        for (Slot s : menu.slots) {
            moldura(g, x + s.x - 1, y + s.y - 1, 18, 18, 0xFF8B8B8B);
        }

        int painelX = temEnergia() ? PAINEL_X : 8;
        int painelL = temEnergia() ? PAINEL_L : 160;
        int painelA = tipo == TipoMaquina.COMPORTA ? 32 : PAINEL_A;
        moldura(g, x + painelX, y + PAINEL_Y, painelL, painelA, 0xFF2B2F33);

        if (temEnergia()) {
            moldura(g, x + BARRA_X, y + BARRA_Y, BARRA_L, BARRA_A, 0xFF1E1E1E);
            int cap = menu.capacidade();
            int altura = cap <= 0 ? 0 : (int) ((long) menu.energia() * (BARRA_A - 2) / cap);
            int topo = y + BARRA_Y + BARRA_A - 1 - altura;
            g.fillGradient(x + BARRA_X + 1, topo, x + BARRA_X + BARRA_L - 1, y + BARRA_Y + BARRA_A - 1,
                    0xFF7FF0FF, 0xFF1C8FA8);
        }
    }

    /** Caixa afundada: sombra em cima/esquerda, luz embaixo/direita. */
    private static void moldura(GuiGraphics g, int x, int y, int l, int a, int miolo) {
        g.fill(x, y, x + l, y + a, 0xFF373737);
        g.fill(x + 1, y + 1, x + l, y + a, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + l - 1, y + a - 1, miolo);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);

        List<Component> linhas = linhas();
        float escala = 0.7f;
        int px = (temEnergia() ? PAINEL_X : 8) + 3;
        int py = PAINEL_Y + 3;
        g.pose().pushPose();
        g.pose().translate(px, py, 0);
        g.pose().scale(escala, escala, 1f);
        for (int i = 0; i < linhas.size(); i++) {
            int cor = i == linhas.size() - 1 ? (menu.status().bom() ? 0x7CFC9A : 0xFF8A65) : 0xE0E0E0;
            g.drawString(font, linhas.get(i), 0, i * 11, cor, false);
        }
        g.pose().popPose();
    }

    private static String n(int v) {
        return String.format("%,d", v);
    }

    private List<Component> linhas() {
        List<Component> l = new ArrayList<>();
        Level level = menu.maquina.getLevel();
        if (temEnergia()) {
            l.add(Component.translatable("gui.estuario.energia", n(menu.energia()), n(menu.capacidade())));
        }
        switch (tipo) {
            case MOINHO, TURBINA -> {
                l.add(Component.translatable("gui.estuario.producao", n(menu.producao())));
                if (level != null) {
                    l.add(Component.translatable("gui.estuario.mare", Math.round(Mare.nivel(level) * 100),
                            Component.translatable(Mare.enchendo(level) ? "gui.estuario.enchente" : "gui.estuario.vazante")));
                }
                if (tipo == TipoMaquina.MOINHO) {
                    l.add(Component.translatable("gui.estuario.agua_roda", menu.extraA()));
                } else {
                    l.add(Component.translatable("gui.estuario.agua_lados", menu.extraA())
                            .append("  ").append(Component.translatable("gui.estuario.bonus", menu.extraB())));
                }
            }
            case MEMBRANA -> {
                l.add(Component.translatable("gui.estuario.producao", n(menu.producao())));
                l.add(Component.translatable("gui.estuario.filtro", menu.extraA()));
                l.add(Component.translatable("gui.estuario.gradiente", simNao((menu.extraB() & 1) != 0),
                        simNao((menu.extraB() & 2) != 0)));
            }
            case ACUMULADOR -> {
                l.add(Component.translatable("gui.estuario.entrada", n(menu.extraA())));
                l.add(Component.translatable("gui.estuario.saida", n(menu.extraB())));
            }
            case COMPORTA -> l.add(Component.translatable("gui.estuario.concreto", menu.extraA())
                    .append("  ").append(Component.translatable("gui.estuario.bonus", menu.extraB())));
        }
        l.add(menu.status().texto());
        return l;
    }

    private static Component simNao(boolean v) {
        return Component.translatable(v ? "gui.estuario.sim" : "gui.estuario.nao");
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        super.render(g, mouseX, mouseY, parcial);
        if (temEnergia() && mouseX >= leftPos + BARRA_X && mouseX < leftPos + BARRA_X + BARRA_L
                && mouseY >= topPos + BARRA_Y && mouseY < topPos + BARRA_Y + BARRA_A) {
            g.renderTooltip(font, Component.translatable("gui.estuario.energia", n(menu.energia()), n(menu.capacidade())),
                    mouseX, mouseY);
        }
        renderTooltip(g, mouseX, mouseY);
    }
}
