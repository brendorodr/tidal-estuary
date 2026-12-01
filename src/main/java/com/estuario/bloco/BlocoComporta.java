package com.estuario.bloco;

import com.estuario.maquina.TipoMaquina;
import com.estuario.maquina.Tier;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Comporta: abre e fecha (botao na tela ou redstone). Aberta, da bonus as turbinas proximas. */
public class BlocoComporta extends BlocoMaquina {
    public static final BooleanProperty ABERTA = BooleanProperty.create("aberta");

    public static final MapCodec<BlocoComporta> CODEC = simpleCodec(BlocoComporta::new);

    public BlocoComporta(Properties properties) {
        super(properties, TipoMaquina.COMPORTA, Tier.BASICO);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockState estadoPadrao(BlockState s) {
        return super.estadoPadrao(s).setValue(ABERTA, false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ABERTA);
    }
}
