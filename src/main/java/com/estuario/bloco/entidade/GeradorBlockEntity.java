package com.estuario.bloco.entidade;

import com.estuario.energia.EnergiaUtil;
import com.estuario.maquina.Status;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.FluidTags;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * Gerador: produz energia, carrega o item do slot 0 e envia o resto
 * para todos os vizinhos que aceitam FE (acumulador, cabos de outros mods...).
 */
public abstract class GeradorBlockEntity extends MaquinaBlockEntity {
    public static final int SLOT_CARGA = 0;

    private final RawAnimation animacao;

    protected GeradorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, String animacao) {
        super(type, pos, state);
        this.animacao = RawAnimation.begin().thenLoop("animation." + tipo.modelo + "." + animacao);
    }

    /** Calcula quanto gerar neste tick e atualiza status/extraA/extraB. */
    protected abstract int calcularGeracao();

    @Override
    public void tickServidor() {
        if (level == null) return;
        int gerar = calcularGeracao();
        int gerado = 0;
        if (gerar > 0) {
            gerado = energia.gerar(gerar);
            if (gerado == 0) status = Status.CHEIO;
        }
        producao = gerado;

        int saida = energia.saidaMaxima();
        EnergiaUtil.carregarItem(itens.getStackInSlot(SLOT_CARGA), energia, saida);
        EnergiaUtil.empurrar(level, worldPosition, energia, saida, Direction.values());
        definirAtivo(producao > 0);
    }

    @Override
    protected boolean itemValido(int slot, ItemStack stack) {
        return slot != SLOT_CARGA || EnergiaUtil.guardaEnergia(stack);
    }

    @Override
    public int[][] posicoesSlots() {
        return new int[][]{{152, 54}};
    }

    protected int contarAgua(Iterable<BlockPos> posicoes) {
        int n = 0;
        for (BlockPos p : posicoes) {
            FluidState f = level.getFluidState(p);
            if (f.is(FluidTags.WATER)) n++;
        }
        return n;
    }

    @Override
    protected void registrarAnimacoes(AnimatableManager.ControllerRegistrar controles) {
        controles.add(new AnimationController<>(this, "principal", 5, estado -> {
            if (estaAtivo()) {
                estado.getController().setAnimationSpeed(tier.velocidade);
                return estado.setAndContinue(animacao);
            }
            return PlayState.STOP;
        }));
    }
}
