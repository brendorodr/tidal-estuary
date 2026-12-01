package com.estuario.cliente;

import com.estuario.Estuario;
import com.estuario.bloco.entidade.AcumuladorBlockEntity;
import com.estuario.bloco.entidade.MaquinaBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/**
 * Modelo GeckoLib de uma familia de maquinas. Geometria e animacao sao compartilhadas
 * entre os tiers; a textura muda: textures/block/<modelo>_<tier>.png
 */
public class ModeloMaquina<T extends MaquinaBlockEntity> extends GeoModel<T> {
    private final String modelo;
    private final ResourceLocation geo;
    private final ResourceLocation animacao;

    public ModeloMaquina(String modelo) {
        this.modelo = modelo;
        this.geo = Estuario.id("geo/block/" + modelo + ".geo.json");
        this.animacao = Estuario.id("animations/block/" + modelo + ".animation.json");
    }

    public static ResourceLocation textura(String modelo, String tier) {
        return Estuario.id("textures/block/" + modelo + "_" + tier + ".png");
    }

    @Override
    public ResourceLocation getModelResource(T maquina) {
        return geo;
    }

    @Override
    public ResourceLocation getTextureResource(T maquina) {
        return textura(modelo, maquina.getTier().sufixo);
    }

    @Override
    public ResourceLocation getAnimationResource(T maquina) {
        return animacao;
    }

    @Override
    public void setCustomAnimations(T maquina, long instanceId, AnimationState<T> estado) {
        super.setCustomAnimations(maquina, instanceId, estado);
        if (maquina instanceof AcumuladorBlockEntity acumulador) {
            float f = Math.max(0.02f, acumulador.fracaoCliente());
            getBone("nivel").ifPresent(osso -> osso.setScaleY(f));
        }
    }
}
