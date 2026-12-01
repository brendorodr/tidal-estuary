package com.estuario.registro;

import com.estuario.Estuario;
import com.estuario.bloco.BlocoAcumulador;
import com.estuario.bloco.BlocoComporta;
import com.estuario.bloco.BlocoMaquina;
import com.estuario.cabo.CaboBlock;
import com.estuario.maquina.TipoMaquina;
import com.estuario.maquina.Tier;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Estuario.MODID);

    /** Todas as maquinas, por tipo, na ordem dos tiers. */
    public static final Map<TipoMaquina, List<DeferredBlock<? extends BlocoMaquina>>> MAQUINAS = new EnumMap<>(TipoMaquina.class);

    public static final DeferredBlock<Block> CONCRETO_DE_BARRAGEM = BLOCKS.register("concreto_de_barragem",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.5F, 12.0F)
                    .sound(SoundType.STONE).requiresCorrectToolForDrops()));

    /** Cabos de energia: Tier I (cobre), II (reforcado), III (avancado). FE/t por rede. */
    public static final List<DeferredBlock<CaboBlock>> CABOS = List.of(
            cabo("cabo_de_cobre", Tier.BASICO, 1_000, MapColor.COLOR_ORANGE),
            cabo("cabo_reforcado", Tier.REFORCADO, 4_000, MapColor.METAL),
            cabo("cabo_avancado", Tier.AVANCADO, 16_000, MapColor.WARPED_NYLIUM));

    private static DeferredBlock<CaboBlock> cabo(String id, Tier tier, int transferencia, MapColor cor) {
        return BLOCKS.register(id, () -> new CaboBlock(BlockBehaviour.Properties.of().mapColor(cor)
                .strength(0.6F).sound(SoundType.COPPER).noOcclusion().forceSolidOff(), tier, transferencia));
    }

    static {
        maquina(TipoMaquina.MOINHO, "moinho_de_mare", "moinho_de_mare_reforcado", "moinho_de_mare_avancado");
        maquina(TipoMaquina.TURBINA, "turbina_de_mare", "turbina_de_mare_reforcada", "turbina_de_mare_avancada");
        maquina(TipoMaquina.MEMBRANA, "membrana_osmotica", "membrana_osmotica_reforcada", "membrana_osmotica_avancada");
        maquina(TipoMaquina.ACUMULADOR, "acumulador_de_mare", "acumulador_de_mare_reforcado", "acumulador_de_mare_avancado");
        List<DeferredBlock<? extends BlocoMaquina>> comporta = new ArrayList<>();
        comporta.add(BLOCKS.register("comporta", () -> new BlocoComporta(propriedades(TipoMaquina.COMPORTA))));
        MAQUINAS.put(TipoMaquina.COMPORTA, comporta);
    }

    private static void maquina(TipoMaquina tipo, String... ids) {
        List<DeferredBlock<? extends BlocoMaquina>> lista = new ArrayList<>();
        Tier[] tiers = Tier.values();
        for (int i = 0; i < ids.length; i++) {
            Tier tier = tiers[i];
            if (tipo == TipoMaquina.ACUMULADOR) {
                lista.add(BLOCKS.register(ids[i], () -> new BlocoAcumulador(propriedades(tipo), tier)));
            } else {
                lista.add(BLOCKS.register(ids[i], () -> new BlocoMaquina(propriedades(tipo), tipo, tier)));
            }
        }
        MAQUINAS.put(tipo, lista);
    }

    private static BlockBehaviour.Properties propriedades(TipoMaquina tipo) {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.of().noOcclusion();
        return switch (tipo) {
            case MOINHO -> p.mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD);
            case COMPORTA -> p.mapColor(MapColor.STONE).strength(3.5F, 12.0F).sound(SoundType.STONE)
                    .requiresCorrectToolForDrops();
            default -> p.mapColor(MapColor.METAL).strength(3.5F, 6.0F).sound(SoundType.METAL)
                    .requiresCorrectToolForDrops();
        };
    }

    public static Block[] blocos(TipoMaquina tipo) {
        return MAQUINAS.get(tipo).stream().map(DeferredBlock::get).toArray(Block[]::new);
    }

    private ModBlocks() {}
}
