package com.estuario.maquina;

import net.minecraft.world.level.Level;

/**
 * Modelo de mare: dois ciclos completos por dia do Minecraft (12000 ticks cada).
 * A corrente e mais forte no meio da enchente/vazante e quase para no estofo
 * (mare cheia ou vazia). Lua cheia e lua nova dao mares de sizigia (mais fortes).
 */
public final class Mare {
    private Mare() {}

    public static boolean temMare(Level level) {
        return !level.dimensionType().hasFixedTime();
    }

    private static double angulo(Level level) {
        return 2 * Math.PI * (level.getDayTime() % 12000L) / 12000.0;
    }

    /** Altura da mare, 0 (vazia) a 1 (cheia). */
    public static double nivel(Level level) {
        return 0.5 + 0.5 * Math.sin(angulo(level));
    }

    /** Intensidade da corrente, 0 a 1. */
    public static double corrente(Level level) {
        return Math.abs(Math.cos(angulo(level)));
    }

    public static boolean enchendo(Level level) {
        return Math.cos(angulo(level)) > 0;
    }

    /** Sizigia (lua cheia/nova) = 1.0, quadratura = 0.6, resto = 0.8. */
    public static double forcaLua(Level level) {
        int fase = level.getMoonPhase();
        if (fase == 0 || fase == 4) return 1.0;
        if (fase == 2 || fase == 6) return 0.6;
        return 0.8;
    }

    /** Fator final usado pelos geradores de corrente (moinho e turbina). */
    public static double fatorCorrente(Level level) {
        if (!temMare(level)) return 0;
        return forcaLua(level) * (0.1 + 0.9 * corrente(level));
    }
}
