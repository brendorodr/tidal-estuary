package com.estuario.cliente;

import com.estuario.Estuario;
import com.estuario.item.ItemMaquina;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/** O mesmo modelo do bloco, usado para desenhar o item no inventario e na mao. */
public class ModeloItemMaquina extends GeoModel<ItemMaquina> {
    @Override
    public ResourceLocation getModelResource(ItemMaquina item) {
        return Estuario.id("geo/block/" + item.getTipo().modelo + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ItemMaquina item) {
        return ModeloMaquina.textura(item.getTipo().modelo, item.getTier().sufixo);
    }

    @Override
    public ResourceLocation getAnimationResource(ItemMaquina item) {
        return Estuario.id("animations/block/" + item.getTipo().modelo + ".animation.json");
    }
}
