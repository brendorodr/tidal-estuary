package com.estuario.cliente;

import com.estuario.item.ItemMaquina;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/**
 * O GeoItemRenderer sobe o modelo 0.51 bloco (espera modelos centralizados na altura).
 * Nossos modelos sao de bloco, com a base em y = 0, entao descemos meio bloco para o
 * item ficar no lugar certo no inventario, na mao, no chao e na moldura.
 */
public class RendererItemMaquina extends GeoItemRenderer<ItemMaquina> {
    public RendererItemMaquina() {
        super(new ModeloItemMaquina());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext contexto, PoseStack pose,
                             MultiBufferSource buffers, int luz, int overlay) {
        pose.pushPose();
        pose.translate(0, -0.51, 0);
        super.renderByItem(stack, contexto, pose, buffers, luz, overlay);
        pose.popPose();
    }
}
