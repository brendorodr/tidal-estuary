package com.estuario.menu;

import com.estuario.bloco.entidade.MaquinaBlockEntity;
import com.estuario.maquina.Status;
import com.estuario.registro.ModMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

/** Um menu para todas as maquinas; os slots vem da propria maquina. */
public class MaquinaMenu extends AbstractContainerMenu {
    public final MaquinaBlockEntity maquina;
    private final ContainerData dados;
    private final int slotsMaquina;

    /** Lado do cliente: le a posicao do bloco enviada pelo servidor. */
    public MaquinaMenu(int id, Inventory inventario, RegistryFriendlyByteBuf buf) {
        this(id, inventario, (MaquinaBlockEntity) inventario.player.level().getBlockEntity(buf.readBlockPos()),
                new SimpleContainerData(MaquinaBlockEntity.DADOS));
    }

    public MaquinaMenu(int id, Inventory inventario, MaquinaBlockEntity maquina, ContainerData dados) {
        super(ModMenus.MAQUINA.get(), id);
        this.maquina = maquina;
        this.dados = dados;
        int[][] pos = maquina.posicoesSlots();
        this.slotsMaquina = pos.length;
        for (int i = 0; i < pos.length; i++) {
            addSlot(new SlotItemHandler(maquina.getItens(), i, pos[i][0], pos[i][1]));
        }
        for (int linha = 0; linha < 3; linha++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventario, col + linha * 9 + 9, 8 + col * 18, 84 + linha * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventario, col, 8 + col * 18, 142));
        }
        addDataSlots(dados);
    }

    // ------------------------------------------------------------ dados para a tela
    public int energia() {
        return (dados.get(0) & 0xFFFF) | ((dados.get(1) & 0xFFFF) << 16);
    }

    public int capacidade() {
        return (dados.get(2) & 0xFFFF) | ((dados.get(3) & 0xFFFF) << 16);
    }

    public int producao() {
        return dados.get(4);
    }

    public Status status() {
        return Status.de(dados.get(5));
    }

    public int extraA() {
        return dados.get(6);
    }

    public int extraB() {
        return dados.get(7);
    }

    // ------------------------------------------------------------ comportamento
    @Override
    public boolean clickMenuButton(Player player, int id) {
        return maquina.botao(id, player);
    }

    @Override
    public boolean stillValid(Player player) {
        return !maquina.isRemoved()
                && player.distanceToSqr(maquina.getBlockPos().getCenter()) <= 64.0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int indice) {
        Slot slot = slots.get(indice);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack original = slot.getItem();
        ItemStack copia = original.copy();
        int fimInventario = slotsMaquina + 36;
        if (indice < slotsMaquina) {
            if (!moveItemStackTo(original, slotsMaquina, fimInventario, true)) return ItemStack.EMPTY;
        } else {
            if (slotsMaquina == 0 || !moveItemStackTo(original, 0, slotsMaquina, false)) {
                if (indice < slotsMaquina + 27) {
                    if (!moveItemStackTo(original, slotsMaquina + 27, fimInventario, false)) return ItemStack.EMPTY;
                } else if (!moveItemStackTo(original, slotsMaquina, slotsMaquina + 27, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }
        if (original.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (original.getCount() == copia.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, original);
        return copia;
    }
}
