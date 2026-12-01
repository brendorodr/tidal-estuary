package com.estuario.registro;

import com.estuario.bloco.entidade.MaquinaBlockEntity;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Expoe energia (FE) e inventario das maquinas para cabos, funis e outros mods. */
public final class ModCapabilities {
    private ModCapabilities() {}

    public static void registrar(RegisterCapabilitiesEvent event) {
        List<Supplier<? extends BlockEntityType<? extends MaquinaBlockEntity>>> comEnergia = List.of(
                ModBlockEntities.MOINHO, ModBlockEntities.TURBINA, ModBlockEntities.MEMBRANA, ModBlockEntities.ACUMULADOR);
        for (Supplier<? extends BlockEntityType<? extends MaquinaBlockEntity>> tipo : comEnergia) {
            registrarTipo(event, tipo.get());
        }
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.CABO.get(),
                (cabo, lado) -> cabo.energiaLado(lado));
    }

    private static <T extends MaquinaBlockEntity> void registrarTipo(RegisterCapabilitiesEvent event, BlockEntityType<T> tipo) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, tipo, (be, lado) -> be.energiaLado(lado));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, tipo, (be, lado) -> be.getItens());
    }
}
