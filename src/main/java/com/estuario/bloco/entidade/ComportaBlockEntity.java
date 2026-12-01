package com.estuario.bloco.entidade;

import com.estuario.bloco.BlocoComporta;
import com.estuario.maquina.Status;
import com.estuario.registro.ModBlockEntities;
import com.estuario.registro.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * Comporta de barragem. Aberta, multiplica a geracao das turbinas a ate 4 blocos:
 * bonus = 1 + (Concreto de Barragem a ate 3 blocos, maximo 24) / 24  ->  ate x2.
 * Modos de redstone: ignorar, abrir com sinal, fechar com sinal.
 */
public class ComportaBlockEntity extends MaquinaBlockEntity {
    public static final int RAIO_CONCRETO = 3;
    public static final int MAX_CONCRETO = 24;
    private static final RawAnimation ABRIR = RawAnimation.begin()
            .thenPlay("animation.comporta.abrir").thenLoop("animation.comporta.aberta");
    private static final RawAnimation FECHAR = RawAnimation.begin().thenPlay("animation.comporta.fechar");
    private static final RawAnimation ABERTA = RawAnimation.begin().thenLoop("animation.comporta.aberta");

    private int modo;
    private int concreto = -1;
    private Boolean ultimaAberta;
    private boolean mudouNoCliente;

    public ComportaBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COMPORTA.get(), pos, state);
    }

    public boolean estaAberta() {
        return getBlockState().getValue(BlocoComporta.ABERTA);
    }

    public double getBonus() {
        if (!estaAberta()) return 1.0;
        return 1.0 + Math.min(Math.max(concreto, 0), MAX_CONCRETO) / (double) MAX_CONCRETO;
    }

    private void definirAberta(boolean aberta) {
        if (level == null || estaAberta() == aberta) return;
        level.setBlock(worldPosition, getBlockState().setValue(BlocoComporta.ABERTA, aberta), 3);
        level.playSound(null, worldPosition, aberta ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundSource.BLOCKS, 1f, 0.7f);
        setChanged();
    }

    @Override
    public void tickServidor() {
        if (level == null) return;
        long t = level.getGameTime();
        if (t % 10 == 0 && modo != 0) {
            boolean sinal = level.hasNeighborSignal(worldPosition);
            definirAberta(modo == 1 ? sinal : !sinal);
        }
        if (concreto < 0 || t % 40 == 0) {
            int n = 0;
            BlockPos a = worldPosition.offset(-RAIO_CONCRETO, -RAIO_CONCRETO, -RAIO_CONCRETO);
            BlockPos b = worldPosition.offset(RAIO_CONCRETO, RAIO_CONCRETO, RAIO_CONCRETO);
            for (BlockPos p : BlockPos.betweenClosed(a, b)) {
                if (level.getBlockState(p).is(ModBlocks.CONCRETO_DE_BARRAGEM.get())) n++;
            }
            concreto = n;
        }
        extraA = Math.min(concreto, MAX_CONCRETO);
        extraB = (int) Math.round((1.0 + extraA / (double) MAX_CONCRETO - 1.0) * 100);
        producao = modo;
        status = estaAberta() ? Status.ABERTA : Status.FECHADA;
    }

    /** 0 = abrir/fechar, 1 = trocar modo de redstone. */
    @Override
    public boolean botao(int id, Player player) {
        if (id == 0) {
            modo = 0;
            definirAberta(!estaAberta());
            return true;
        }
        if (id == 1) {
            modo = (modo + 1) % 3;
            setChanged();
            return true;
        }
        return false;
    }

    @Nullable
    @Override
    public IEnergyStorage energiaLado(@Nullable Direction lado) {
        return null;
    }

    @Override
    public int[][] posicoesSlots() {
        return new int[0][];
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registros) {
        super.saveAdditional(tag, registros);
        tag.putInt("modo", modo);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registros) {
        super.loadAdditional(tag, registros);
        modo = tag.getInt("modo");
    }

    @Override
    protected void registrarAnimacoes(AnimatableManager.ControllerRegistrar controles) {
        controles.add(new AnimationController<>(this, "painel", 0, estado -> {
            boolean aberta = estaAberta();
            if (ultimaAberta == null) {
                ultimaAberta = aberta;
            } else if (aberta != ultimaAberta) {
                ultimaAberta = aberta;
                mudouNoCliente = true;
                estado.getController().forceAnimationReset();
            }
            if (aberta) return estado.setAndContinue(mudouNoCliente ? ABRIR : ABERTA);
            return mudouNoCliente ? estado.setAndContinue(FECHAR) : PlayState.STOP;
        }));
    }
}
