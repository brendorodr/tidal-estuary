package com.estuario.bloco;

import com.estuario.bloco.entidade.AcumuladorBlockEntity;
import com.estuario.maquina.TipoMaquina;
import com.estuario.maquina.Tier;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Acumulador: guarda o nivel de carga (0..8) no estado para a animacao e o comparador. */
public class BlocoAcumulador extends BlocoMaquina {
    public static final IntegerProperty NIVEL = IntegerProperty.create("nivel", 0, 8);

    private final MapCodec<BlocoAcumulador> codecProprio;

    public BlocoAcumulador(Properties properties, Tier tier) {
        super(properties, TipoMaquina.ACUMULADOR, tier);
        this.codecProprio = simpleCodec(p -> new BlocoAcumulador(p, tier));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return codecProprio;
    }

    @Override
    protected BlockState estadoPadrao(BlockState s) {
        return super.estadoPadrao(s).setValue(NIVEL, 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(NIVEL);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof AcumuladorBlockEntity a) {
            int cap = a.getEnergia().getMaxEnergyStored();
            return cap <= 0 ? 0 : Math.round(15f * a.getEnergia().getEnergyStored() / cap);
        }
        return 0;
    }
}
