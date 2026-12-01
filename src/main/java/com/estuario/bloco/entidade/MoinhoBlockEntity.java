package com.estuario.bloco.entidade;

import com.estuario.maquina.Mare;
import com.estuario.maquina.Status;
import com.estuario.registro.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Moinho de mare: a roda precisa de agua embaixo (area 3x3 logo abaixo do bloco).
 * Gera com a corrente da mare: forte no meio da enchente/vazante, fraco no estofo.
 */
public class MoinhoBlockEntity extends GeradorBlockEntity {
    public static final int AGUA_MINIMA = 3;
    private int agua = -1;

    public MoinhoBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MOINHO.get(), pos, state, "girando");
    }

    @Override
    protected int calcularGeracao() {
        if (agua < 0 || level.getGameTime() % 20 == 0) {
            BlockPos baixo = worldPosition.below();
            agua = contarAgua(BlockPos.betweenClosed(baixo.offset(-1, 0, -1), baixo.offset(1, 0, 1)));
        }
        extraA = agua;
        if (!Mare.temMare(level)) {
            status = Status.SEM_MARE;
            return 0;
        }
        if (agua < AGUA_MINIMA) {
            status = Status.SEM_AGUA;
            return 0;
        }
        double fator = Mare.fatorCorrente(level) * (agua / 9.0);
        status = Mare.corrente(level) < 0.2 ? Status.MARE_PARADA : Status.GERANDO;
        return Math.max(1, (int) Math.round(tipo.geracao(tier) * fator));
    }
}
