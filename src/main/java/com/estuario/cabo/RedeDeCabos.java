package com.estuario.cabo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * Uma rede = todos os cabos do MESMO tipo ligados entre si. Os cabos nao guardam
 * energia: o que entra numa ponta e repassado na hora para as outras pontas
 * (maquinas, acumuladores, cabos de outros mods), dividido por igual.
 * O limite por tick e o do tier do cabo, somando tudo o que passa pela rede.
 */
public final class RedeDeCabos {
    public static final int MAX_CABOS = 4096;

    /** Bloco vizinho a um cabo que aceita/fornece energia, visto pelo lado `lado`. */
    public record Ponta(BlockPos pos, Direction lado) {}

    private final List<BlockPos> cabos;
    private final List<Ponta> pontas;
    private final int limite;
    private boolean invalida;
    private long tickAtual = Long.MIN_VALUE;
    private int usadoNoTick;
    private int rodizio;

    private RedeDeCabos(List<BlockPos> cabos, List<Ponta> pontas, int limite) {
        this.cabos = cabos;
        this.pontas = pontas;
        this.limite = limite;
    }

    public boolean invalida() {
        return invalida;
    }

    public void invalidar() {
        invalida = true;
    }

    public int tamanho() {
        return cabos.size();
    }

    public int pontas() {
        return pontas.size();
    }

    /** Monta a rede a partir de um cabo (busca em largura pelos cabos do mesmo tipo). */
    public static RedeDeCabos construir(Level level, BlockPos inicio, CaboBlock tipo) {
        List<BlockPos> cabos = new ArrayList<>();
        List<Ponta> pontas = new ArrayList<>();
        Set<BlockPos> vistos = new HashSet<>();
        ArrayDeque<BlockPos> fila = new ArrayDeque<>();
        fila.add(inicio.immutable());
        vistos.add(inicio.immutable());
        while (!fila.isEmpty() && cabos.size() < MAX_CABOS) {
            BlockPos atual = fila.poll();
            cabos.add(atual);
            for (Direction d : Direction.values()) {
                BlockPos viz = atual.relative(d);
                if (!level.isLoaded(viz)) continue;
                var estado = level.getBlockState(viz);
                if (estado.getBlock() == tipo) {
                    if (vistos.add(viz.immutable())) fila.add(viz.immutable());
                } else if (!(estado.getBlock() instanceof CaboBlock)
                        && level.getCapability(Capabilities.EnergyStorage.BLOCK, viz, d.getOpposite()) != null) {
                    pontas.add(new Ponta(viz.immutable(), d.getOpposite()));
                }
            }
        }
        RedeDeCabos rede = new RedeDeCabos(cabos, pontas, tipo.getTransferencia());
        for (BlockPos p : cabos) {
            if (level.getBlockEntity(p) instanceof CaboBlockEntity be) be.definirRede(rede);
        }
        return rede;
    }

    /**
     * Energia entrando na rede vinda de `origem` (que nao recebe de volta).
     * Devolve quanto foi aceito pelas outras pontas.
     */
    public int receber(Level level, @Nullable BlockPos origem, int max, boolean simular) {
        long t = level.getGameTime();
        if (t != tickAtual) {
            tickAtual = t;
            usadoNoTick = 0;
        }
        int disponivel = Math.min(max, limite - usadoNoTick);
        if (disponivel <= 0) return 0;

        List<IEnergyStorage> alvos = new ArrayList<>();
        for (Ponta p : pontas) {
            if (p.pos().equals(origem)) continue;
            IEnergyStorage alvo = level.getCapability(Capabilities.EnergyStorage.BLOCK, p.pos(), p.lado());
            if (alvo != null && alvo.canReceive()) alvos.add(alvo);
        }
        if (alvos.isEmpty()) return 0;

        int n = alvos.size();
        int inicio = Math.floorMod(rodizio++, n);
        int restante = disponivel;
        for (int i = 0; i < n && restante > 0; i++) {
            IEnergyStorage alvo = alvos.get((inicio + i) % n);
            int parte = (restante + (n - i) - 1) / (n - i);
            restante -= alvo.receiveEnergy(parte, simular);
        }
        int enviado = disponivel - restante;
        if (!simular) usadoNoTick += enviado;
        return enviado;
    }
}
