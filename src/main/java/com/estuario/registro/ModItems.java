package com.estuario.registro;

import com.estuario.Estuario;
import com.estuario.bloco.BlocoMaquina;
import com.estuario.item.GuiaItem;
import com.estuario.item.ItemMaquina;
import com.estuario.maquina.TipoMaquina;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Estuario.MODID);

    public static final List<DeferredItem<ItemMaquina>> MAQUINAS = new ArrayList<>();

    public static final DeferredItem<BlockItem> CONCRETO_DE_BARRAGEM =
            ITEMS.registerSimpleBlockItem("concreto_de_barragem", ModBlocks.CONCRETO_DE_BARRAGEM);

    public static final DeferredItem<Item> FILTRO_OSMOTICO = ITEMS.register("filtro_osmotico",
            () -> new Item(new Item.Properties().durability(3600)) {
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> linhas, TooltipFlag flag) {
                    linhas.add(Component.translatable("tooltip.estuario.filtro").withStyle(ChatFormatting.GRAY));
                }
            });

    public static final DeferredItem<GuiaItem> GUIA_DO_ESTUARIO = ITEMS.register("guia_do_estuario",
            () -> new GuiaItem(new Item.Properties().stacksTo(1)));

    public static final List<DeferredItem<BlockItem>> CABOS = ModBlocks.CABOS.stream()
            .map(b -> ITEMS.registerSimpleBlockItem(b.getId().getPath(), b))
            .toList();

    static {
        for (TipoMaquina tipo : TipoMaquina.values()) {
            for (DeferredBlock<? extends BlocoMaquina> bloco : ModBlocks.MAQUINAS.get(tipo)) {
                MAQUINAS.add(ITEMS.register(bloco.getId().getPath(),
                        () -> new ItemMaquina(bloco.get(), new Item.Properties())));
            }
        }
    }

    private ModItems() {}
}
