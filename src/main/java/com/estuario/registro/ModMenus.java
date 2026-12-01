package com.estuario.registro;

import com.estuario.Estuario;
import com.estuario.menu.MaquinaMenu;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Estuario.MODID);

    public static final Supplier<MenuType<MaquinaMenu>> MAQUINA =
            MENUS.register("maquina", () -> IMenuTypeExtension.create(MaquinaMenu::new));

    private ModMenus() {}
}
