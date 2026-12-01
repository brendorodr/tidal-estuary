package com.estuario;

import com.estuario.registro.ModAttachments;
import com.estuario.registro.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Entrega o Guia do Estuario uma unica vez por jogador, por mundo/servidor. */
@EventBusSubscriber(modid = Estuario.MODID)
public final class GuiaInicial {
    private GuiaInicial() {}

    @SubscribeEvent
    public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer jogador) {
            darSeNecessario(jogador);
        }
    }

    /** Devolve true se entregou o livro agora. */
    public static boolean darSeNecessario(Player jogador) {
        if (!ConfigEstuario.darGuia() || jogador.getData(ModAttachments.GANHOU_GUIA)) return false;
        ItemStack livro = new ItemStack(ModItems.GUIA_DO_ESTUARIO.get());
        if (!jogador.getInventory().add(livro)) {
            jogador.drop(livro, false);
        }
        jogador.setData(ModAttachments.GANHOU_GUIA, true);
        return true;
    }
}
