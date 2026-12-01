package com.estuario.item;

import com.estuario.cliente.guia.AbrirGuia;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Guia do Estuario: botao direito abre o livro com a wiki do mod. */
public class GuiaItem extends Item {
    public GuiaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand mao) {
        if (level.isClientSide) {
            AbrirGuia.abrir(); // so roda no cliente; o servidor nunca carrega a tela
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(mao), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable("tooltip.estuario.guia").withStyle(ChatFormatting.GRAY));
    }
}
