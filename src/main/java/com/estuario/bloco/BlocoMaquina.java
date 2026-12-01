package com.estuario.bloco;

import com.estuario.bloco.entidade.AcumuladorBlockEntity;
import com.estuario.bloco.entidade.ComportaBlockEntity;
import com.estuario.bloco.entidade.MaquinaBlockEntity;
import com.estuario.bloco.entidade.MembranaBlockEntity;
import com.estuario.bloco.entidade.MoinhoBlockEntity;
import com.estuario.bloco.entidade.TurbinaBlockEntity;
import com.estuario.maquina.TipoMaquina;
import com.estuario.maquina.Tier;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Bloco base de todas as maquinas animadas. Quem desenha no mundo e o GeckoLib
 * (RenderShape.ENTITYBLOCK_ANIMATED); o modelo JSON do bloco so tem a particula.
 */
public class BlocoMaquina extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ATIVO = BooleanProperty.create("ativo");

    private final TipoMaquina tipo;
    private final Tier tier;
    private final MapCodec<BlocoMaquina> codec;

    public BlocoMaquina(Properties properties, TipoMaquina tipo, Tier tier) {
        super(properties);
        this.tipo = tipo;
        this.tier = tier;
        this.codec = simpleCodec(p -> new BlocoMaquina(p, tipo, tier));
        registerDefaultState(estadoPadrao(stateDefinition.any()));
    }

    protected BlockState estadoPadrao(BlockState s) {
        return s.setValue(FACING, Direction.NORTH).setValue(ATIVO, false);
    }

    public TipoMaquina getTipo() {
        return tipo;
    }

    public Tier getTier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ATIVO);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (tipo) {
            case MOINHO -> new MoinhoBlockEntity(pos, state);
            case TURBINA -> new TurbinaBlockEntity(pos, state);
            case MEMBRANA -> new MembranaBlockEntity(pos, state);
            case ACUMULADOR -> new AcumuladorBlockEntity(pos, state);
            case COMPORTA -> new ComportaBlockEntity(pos, state);
        };
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (l, p, s, be) -> {
            if (be instanceof MaquinaBlockEntity maquina) maquina.tickServidor();
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MaquinaBlockEntity maquina) {
            player.openMenu(maquina, buf -> buf.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState novo, boolean movido) {
        if (!state.is(novo.getBlock()) && level.getBlockEntity(pos) instanceof MaquinaBlockEntity maquina) {
            maquina.droparItens();
        }
        super.onRemove(state, level, pos, novo, movido);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> linhas, TooltipFlag flag) {
        if (tipo != TipoMaquina.COMPORTA) {
            linhas.add(Component.translatable(tier.chaveTraducao()).withStyle(ChatFormatting.AQUA));
        }
        if (tipo.ehGerador()) {
            linhas.add(Component.translatable("tooltip.estuario.geracao", String.format("%,d", tipo.geracao(tier)))
                    .withStyle(ChatFormatting.GREEN));
        }
        if (tipo.capacidade(tier) > 0) {
            linhas.add(Component.translatable("tooltip.estuario.capacidade", String.format("%,d", tipo.capacidade(tier)))
                    .withStyle(ChatFormatting.GRAY));
            linhas.add(Component.translatable("tooltip.estuario.transferencia", String.format("%,d", tipo.saida(tier)))
                    .withStyle(ChatFormatting.GRAY));
        }
        linhas.add(Component.translatable(tipo.chaveDica()).withStyle(ChatFormatting.DARK_GRAY));
    }
}
