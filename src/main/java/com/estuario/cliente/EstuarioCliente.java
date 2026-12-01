package com.estuario.cliente;

import com.estuario.Estuario;
import com.estuario.bloco.entidade.MaquinaBlockEntity;
import com.estuario.item.ItemMaquina;
import com.estuario.registro.ModBlockEntities;
import com.estuario.registro.ModItems;
import com.estuario.registro.ModMenus;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoItemRenderer;

@EventBusSubscriber(modid = Estuario.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class EstuarioCliente {
    private EstuarioCliente() {}

    @SubscribeEvent
    public static void registrarRenderers(EntityRenderersEvent.RegisterRenderers event) {
        registrar(event, ModBlockEntities.MOINHO.get(), "moinho_de_mare");
        registrar(event, ModBlockEntities.TURBINA.get(), "turbina_de_mare");
        registrar(event, ModBlockEntities.MEMBRANA.get(), "membrana_osmotica");
        registrar(event, ModBlockEntities.ACUMULADOR.get(), "acumulador_de_mare");
        registrar(event, ModBlockEntities.COMPORTA.get(), "comporta");
    }

    private static <T extends MaquinaBlockEntity> void registrar(EntityRenderersEvent.RegisterRenderers event,
                                                                  BlockEntityType<T> tipo, String modelo) {
        event.registerBlockEntityRenderer(tipo, ctx -> new GeoBlockRenderer<>(new ModeloMaquina<T>(modelo)));
    }

    @SubscribeEvent
    public static void registrarTelas(RegisterMenuScreensEvent event) {
        event.register(ModMenus.MAQUINA.get(), TelaMaquina::new);
    }

    /** Itens das maquinas desenhados pelo GeckoLib (mesmo modelo do bloco). */
    @SubscribeEvent
    public static void registrarItens(RegisterClientExtensionsEvent event) {
        Item[] itens = ModItems.MAQUINAS.stream().map(i -> (Item) i.get()).toArray(Item[]::new);
        event.registerItem(new IClientItemExtensions() {
            private GeoItemRenderer<ItemMaquina> renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new GeoItemRenderer<>(new ModeloItemMaquina());
                return renderer;
            }
        }, itens);
    }
}
