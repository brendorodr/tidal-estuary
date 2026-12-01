package com.estuario;

import com.estuario.registro.ModBlockEntities;
import com.estuario.registro.ModBlocks;
import com.estuario.registro.ModCapabilities;
import com.estuario.registro.ModItems;
import com.estuario.registro.ModMenus;
import com.estuario.registro.ModTabs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Estuario.MODID)
public class Estuario {
    public static final String MODID = "estuario";

    public Estuario(IEventBus modBus) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModTabs.TABS.register(modBus);
        modBus.addListener(ModCapabilities::registrar);
    }

    public static ResourceLocation id(String caminho) {
        return ResourceLocation.fromNamespaceAndPath(MODID, caminho);
    }
}
