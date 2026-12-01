package com.estuario.bloco.entidade;

import com.estuario.bloco.BlocoAcumulador;
import com.estuario.bloco.BlocoMaquina;
import com.estuario.energia.EnergiaMaquina;
import com.estuario.energia.EnergiaUtil;
import com.estuario.maquina.Status;
import com.estuario.registro.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * Acumulador de mare: guarda energia. Recebe por todos os lados menos a frente
 * e envia pela frente (a faixa amarela e preta). Slot 0 carrega um item,
 * slot 1 descarrega um item para dentro do acumulador.
 */
public class AcumuladorBlockEntity extends MaquinaBlockEntity {
    public static final int SLOT_CARREGAR = 0;
    public static final int SLOT_DESCARREGAR = 1;
    private static final RawAnimation ATIVO = RawAnimation.begin().thenLoop("animation.acumulador_de_mare.ativo");

    public AcumuladorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ACUMULADOR.get(), pos, state);
    }

    @Override
    protected EnergiaMaquina criarEnergia() {
        int t = tipo.saida(tier);
        return new EnergiaMaquina(tipo.capacidade(tier), t, t, this::setChanged);
    }

    private Direction frente() {
        return getBlockState().getValue(BlocoMaquina.FACING);
    }

    @Nullable
    @Override
    public IEnergyStorage energiaLado(@Nullable Direction lado) {
        if (lado == null) return energia;
        return lado == frente() ? energia.somenteSaida() : energia.somenteEntrada();
    }

    @Override
    public void tickServidor() {
        if (level == null) return;
        int t = energia.saidaMaxima();
        int doItem = EnergiaUtil.descarregarItem(itens.getStackInSlot(SLOT_DESCARREGAR), energia, t);
        int recebido = energia.consumirRecebido() + doItem;
        int paraItem = EnergiaUtil.carregarItem(itens.getStackInSlot(SLOT_CARREGAR), energia, t);
        int enviado = EnergiaUtil.empurrar(level, worldPosition, energia, t, frente()) + paraItem;

        extraA = recebido;
        extraB = enviado;
        producao = enviado;
        boolean ativo = recebido > 0 || enviado > 0;
        status = energia.cheio() ? Status.CHEIO : ativo ? Status.ATIVO : Status.OCIOSO;

        int cap = energia.getMaxEnergyStored();
        int nivel = cap <= 0 ? 0 : (int) Math.ceil(8.0 * energia.getEnergyStored() / cap);
        BlockState s = getBlockState();
        if (s.getValue(BlocoAcumulador.NIVEL) != nivel || s.getValue(BlocoMaquina.ATIVO) != ativo) {
            level.setBlock(worldPosition, s.setValue(BlocoAcumulador.NIVEL, nivel).setValue(BlocoMaquina.ATIVO, ativo), 3);
            level.updateNeighbourForOutputSignal(worldPosition, s.getBlock());
        }
    }

    /** Fracao de carga 0..1, lida no cliente pelo estado do bloco (para a animacao). */
    public float fracaoCliente() {
        return getBlockState().getValue(BlocoAcumulador.NIVEL) / 8f;
    }

    @Override
    protected boolean itemValido(int slot, ItemStack stack) {
        return EnergiaUtil.guardaEnergia(stack);
    }

    @Override
    public int[][] posicoesSlots() {
        return new int[][]{{152, 18}, {152, 54}};
    }

    @Override
    protected void registrarAnimacoes(AnimatableManager.ControllerRegistrar controles) {
        controles.add(new AnimationController<>(this, "luz", 3, estado ->
                estaAtivo() ? estado.setAndContinue(ATIVO) : PlayState.STOP));
    }
}
