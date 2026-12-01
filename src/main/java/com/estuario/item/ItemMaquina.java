package com.estuario.item;

import com.estuario.bloco.BlocoMaquina;
import com.estuario.maquina.TipoMaquina;
import com.estuario.maquina.Tier;
import net.minecraft.world.item.BlockItem;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Item das maquinas: desenhado pelo GeckoLib, com o mesmo modelo e textura do bloco. */
public class ItemMaquina extends BlockItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ItemMaquina(BlocoMaquina bloco, Properties properties) {
        super(bloco, properties);
    }

    public TipoMaquina getTipo() {
        return ((BlocoMaquina) getBlock()).getTipo();
    }

    public Tier getTier() {
        return ((BlocoMaquina) getBlock()).getTier();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controles) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
