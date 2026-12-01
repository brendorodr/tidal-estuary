package com.estuario.cabo;

import com.estuario.maquina.Tier;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

/**
 * Cabo de energia. Liga em cabos do MESMO tier e em qualquer bloco que tenha energia (FE).
 * Pode ficar dentro d'agua (waterlogged) — ideal para ligar turbinas submersas.
 */
public class CaboBlock extends Block implements EntityBlock, SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final Map<Direction, BooleanProperty> LIGACOES = PipeBlock.PROPERTY_BY_DIRECTION;

    private static final VoxelShape NUCLEO = Block.box(5.5, 5.5, 5.5, 10.5, 10.5, 10.5);
    private static final Map<Direction, VoxelShape> BRACOS = Map.of(
            Direction.NORTH, Block.box(6, 6, 0, 10, 10, 5.5),
            Direction.SOUTH, Block.box(6, 6, 10.5, 10, 10, 16),
            Direction.WEST, Block.box(0, 6, 6, 5.5, 10, 10),
            Direction.EAST, Block.box(10.5, 6, 6, 16, 10, 10),
            Direction.DOWN, Block.box(6, 0, 6, 10, 5.5, 10),
            Direction.UP, Block.box(6, 10.5, 6, 10, 16, 10));

    private final Tier tier;
    private final int transferencia;
    private final MapCodec<CaboBlock> codec;
    private final Map<BlockState, VoxelShape> formas = new HashMap<>();

    public CaboBlock(Properties properties, Tier tier, int transferencia) {
        super(properties);
        this.tier = tier;
        this.transferencia = transferencia;
        this.codec = simpleCodec(p -> new CaboBlock(p, tier, transferencia));
        BlockState s = stateDefinition.any().setValue(WATERLOGGED, false);
        for (BooleanProperty p : LIGACOES.values()) s = s.setValue(p, false);
        registerDefaultState(s);
    }

    public Tier getTier() {
        return tier;
    }

    public int getTransferencia() {
        return transferencia;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
        LIGACOES.values().forEach(builder::add);
    }

    // ------------------------------------------------------------------ ligacoes
    private boolean liga(LevelAccessor level, BlockPos pos, Direction d) {
        BlockPos viz = pos.relative(d);
        BlockState estado = level.getBlockState(viz);
        if (estado.getBlock() == this) return true;
        if (estado.getBlock() instanceof CaboBlock) return false;
        return level instanceof Level l && l.getCapability(Capabilities.EnergyStorage.BLOCK, viz, d.getOpposite()) != null;
    }

    private BlockState comLigacoes(BlockState s, LevelAccessor level, BlockPos pos) {
        for (Direction d : Direction.values()) s = s.setValue(LIGACOES.get(d), liga(level, pos, d));
        return s;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        boolean agua = ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER;
        return comLigacoes(defaultBlockState().setValue(WATERLOGGED, agua), ctx.getLevel(), ctx.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction d, BlockState vizinho, LevelAccessor level,
                                     BlockPos pos, BlockPos posVizinho) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        invalidar(level, pos);
        return state.setValue(LIGACOES.get(d), liga(level, pos, d));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState antigo, boolean movido) {
        super.onPlace(state, level, pos, antigo, movido);
        if (level.isClientSide) return;
        BlockState certo = comLigacoes(state, level, pos);
        if (certo != state) level.setBlock(pos, certo, 2);
        for (Direction d : Direction.values()) invalidar(level, pos.relative(d));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState novo, boolean movido) {
        if (!state.is(novo.getBlock())) {
            invalidar(level, pos);
        }
        super.onRemove(state, level, pos, novo, movido);
        if (!state.is(novo.getBlock())) {
            for (Direction d : Direction.values()) invalidar(level, pos.relative(d));
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block bloco, BlockPos origem, boolean movido) {
        super.neighborChanged(state, level, pos, bloco, origem, movido);
        invalidar(level, pos);
    }

    private static void invalidar(LevelAccessor level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof CaboBlockEntity be) be.invalidarRede();
    }

    // ------------------------------------------------------------------ forma, agua, entidade
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return formas.computeIfAbsent(state, s -> {
            VoxelShape forma = NUCLEO;
            for (Direction d : Direction.values()) {
                if (s.getValue(LIGACOES.get(d))) forma = Shapes.or(forma, BRACOS.get(d));
            }
            return forma;
        });
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return !state.getValue(WATERLOGGED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CaboBlockEntity(pos, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable(tier.chaveTraducao()).withStyle(ChatFormatting.AQUA));
        linhas.add(Component.translatable("tooltip.estuario.transferencia", String.format("%,d", transferencia))
                .withStyle(ChatFormatting.GREEN));
        linhas.add(Component.translatable("tooltip.estuario.cabo").withStyle(ChatFormatting.DARK_GRAY));
    }
}
