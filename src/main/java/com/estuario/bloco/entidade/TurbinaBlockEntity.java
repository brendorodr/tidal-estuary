package com.estuario.bloco.entidade;

import com.estuario.maquina.Mare;
import com.estuario.maquina.Status;
import com.estuario.registro.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Turbina de mare: precisa estar submersa (pelo menos 4 dos 6 lados com agua).
 * Gera com a corrente da mare. Uma Comporta aberta a ate 4 blocos multiplica a
 * geracao (ate x2, conforme o Concreto de Barragem em volta da comporta).
 */
public class TurbinaBlockEntity extends GeradorBlockEntity {
    public static final int AGUA_MINIMA = 4;
    public static final int RAIO_COMPORTA = 4;
    private int agua = -1;
    private double bonus = 1.0;

    public TurbinaBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TURBINA.get(), pos, state, "girando");
    }

    @Override
    protected int calcularGeracao() {
        long t = level.getGameTime();
        if (agua < 0 || t % 20 == 0) {
            List<BlockPos> lados = new ArrayList<>();
            for (Direction d : Direction.values()) lados.add(worldPosition.relative(d));
            agua = contarAgua(lados);
        }
        if (t % 40 == 0) bonus = procurarComporta();
        extraA = agua;
        extraB = (int) Math.round((bonus - 1.0) * 100);
        if (!Mare.temMare(level)) {
            status = Status.SEM_MARE;
            return 0;
        }
        if (agua < AGUA_MINIMA) {
            status = Status.SEM_AGUA;
            return 0;
        }
        double fator = Mare.fatorCorrente(level) * (agua / 6.0) * bonus;
        status = Mare.corrente(level) < 0.2 ? Status.MARE_PARADA : Status.GERANDO;
        return Math.max(1, (int) Math.round(tipo.geracao(tier) * fator));
    }

    private double procurarComporta() {
        double melhor = 1.0;
        BlockPos a = worldPosition.offset(-RAIO_COMPORTA, -RAIO_COMPORTA, -RAIO_COMPORTA);
        BlockPos b = worldPosition.offset(RAIO_COMPORTA, RAIO_COMPORTA, RAIO_COMPORTA);
        for (BlockPos p : BlockPos.betweenClosed(a, b)) {
            if (level.getBlockEntity(p) instanceof ComportaBlockEntity c) {
                melhor = Math.max(melhor, c.getBonus());
            }
        }
        return melhor;
    }
}
