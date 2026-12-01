package com.estuario.registro;

import com.estuario.Estuario;
import com.estuario.bloco.entidade.AcumuladorBlockEntity;
import com.estuario.bloco.entidade.ComportaBlockEntity;
import com.estuario.bloco.entidade.MembranaBlockEntity;
import com.estuario.bloco.entidade.MoinhoBlockEntity;
import com.estuario.bloco.entidade.TurbinaBlockEntity;
import com.estuario.cabo.CaboBlockEntity;
import com.estuario.maquina.TipoMaquina;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@SuppressWarnings("DataFlowIssue") // build(null) e o padrao para block entities sem DataFixer
public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Estuario.MODID);

    public static final Supplier<BlockEntityType<MoinhoBlockEntity>> MOINHO =
            registrar("moinho_de_mare", MoinhoBlockEntity::new, TipoMaquina.MOINHO);
    public static final Supplier<BlockEntityType<TurbinaBlockEntity>> TURBINA =
            registrar("turbina_de_mare", TurbinaBlockEntity::new, TipoMaquina.TURBINA);
    public static final Supplier<BlockEntityType<MembranaBlockEntity>> MEMBRANA =
            registrar("membrana_osmotica", MembranaBlockEntity::new, TipoMaquina.MEMBRANA);
    public static final Supplier<BlockEntityType<AcumuladorBlockEntity>> ACUMULADOR =
            registrar("acumulador_de_mare", AcumuladorBlockEntity::new, TipoMaquina.ACUMULADOR);
    public static final Supplier<BlockEntityType<ComportaBlockEntity>> COMPORTA =
            registrar("comporta", ComportaBlockEntity::new, TipoMaquina.COMPORTA);

    public static final Supplier<BlockEntityType<CaboBlockEntity>> CABO = BLOCK_ENTITIES.register("cabo",
            () -> BlockEntityType.Builder.of(CaboBlockEntity::new,
                    ModBlocks.CABOS.stream().map(b -> b.get()).toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    private static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> registrar(
            String nome, BlockEntityType.BlockEntitySupplier<T> fabrica, TipoMaquina tipo) {
        return BLOCK_ENTITIES.register(nome, () -> BlockEntityType.Builder.of(fabrica, ModBlocks.blocos(tipo)).build(null));
    }

    private ModBlockEntities() {}
}
