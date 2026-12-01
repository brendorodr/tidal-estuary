package com.estuario.registro;

import com.estuario.Estuario;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Estuario.MODID);

    public static final Supplier<CreativeModeTab> ESTUARIO = TABS.register("estuario", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.estuario"))
            .icon(() -> new ItemStack(ModItems.MAQUINAS.get(3).get()))
            .displayItems((params, saida) -> {
                saida.accept(ModItems.GUIA_DO_ESTUARIO.get());
                saida.accept(ModItems.CONCRETO_DE_BARRAGEM.get());
                saida.accept(ModItems.FILTRO_OSMOTICO.get());
                ModItems.CABOS.forEach(i -> saida.accept(i.get()));
                ModItems.MAQUINAS.forEach(i -> saida.accept(i.get()));
            })
            .build());

    private ModTabs() {}
}
