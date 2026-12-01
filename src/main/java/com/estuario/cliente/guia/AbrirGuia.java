package com.estuario.cliente.guia;

import net.minecraft.client.Minecraft;

/** Ponte do item (codigo comum) para a tela (so cliente). */
public final class AbrirGuia {
    private AbrirGuia() {}

    public static void abrir() {
        Minecraft.getInstance().setScreen(new TelaGuia());
    }
}
