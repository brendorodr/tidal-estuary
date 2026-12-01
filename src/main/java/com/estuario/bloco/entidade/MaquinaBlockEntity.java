package com.estuario.bloco.entidade;

import com.estuario.bloco.BlocoMaquina;
import com.estuario.energia.EnergiaMaquina;
import com.estuario.maquina.Status;
import com.estuario.maquina.TipoMaquina;
import com.estuario.maquina.Tier;
import com.estuario.menu.MaquinaMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Base de todas as maquinas: energia, inventario, dados da tela e animacao GeckoLib. */
public abstract class MaquinaBlockEntity extends BlockEntity implements GeoBlockEntity, MenuProvider {
    public static final int DADOS = 8;

    protected final TipoMaquina tipo;
    protected final Tier tier;
    protected final EnergiaMaquina energia;
    protected final ItemStackHandler itens;
    protected Status status = Status.OCIOSO;
    protected int producao;
    protected int extraA;
    protected int extraB;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    /** Sincroniza com a tela (valores de 16 bits, por isso a energia vai em duas partes). */
    protected final ContainerData dados = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case 0 -> energia.getEnergyStored() & 0xFFFF;
                case 1 -> (energia.getEnergyStored() >>> 16) & 0xFFFF;
                case 2 -> energia.getMaxEnergyStored() & 0xFFFF;
                case 3 -> (energia.getMaxEnergyStored() >>> 16) & 0xFFFF;
                case 4 -> producao;
                case 5 -> status.ordinal();
                case 6 -> extraA;
                case 7 -> extraB;
                default -> 0;
            };
        }

        @Override
        public void set(int i, int valor) {
        }

        @Override
        public int getCount() {
            return DADOS;
        }
    };

    protected MaquinaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        BlocoMaquina bloco = (BlocoMaquina) state.getBlock();
        this.tipo = bloco.getTipo();
        this.tier = bloco.getTier();
        this.energia = criarEnergia();
        this.itens = new ItemStackHandler(tipo.slots) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return itemValido(slot, stack);
            }
        };
    }

    protected EnergiaMaquina criarEnergia() {
        return new EnergiaMaquina(tipo.capacidade(tier), 0, tipo.saida(tier), this::setChanged);
    }

    // ------------------------------------------------------------------ logica
    public abstract void tickServidor();

    protected boolean itemValido(int slot, ItemStack stack) {
        return true;
    }

    /** Posicoes (x, y) dos slots da maquina na tela. */
    public abstract int[][] posicoesSlots();

    /** Botoes da tela (so a comporta usa). */
    public boolean botao(int id, Player player) {
        return false;
    }

    /** Energia exposta para outros mods/cabos em cada lado. */
    @Nullable
    public IEnergyStorage energiaLado(@Nullable Direction lado) {
        return energia.getMaxEnergyStored() > 0 ? energia.somenteSaida() : null;
    }

    protected void definirAtivo(boolean ativo) {
        BlockState s = getBlockState();
        if (level != null && s.getValue(BlocoMaquina.ATIVO) != ativo) {
            level.setBlock(worldPosition, s.setValue(BlocoMaquina.ATIVO, ativo), 3);
        }
    }

    public boolean estaAtivo() {
        return getBlockState().getValue(BlocoMaquina.ATIVO);
    }

    public void droparItens() {
        if (level == null) return;
        for (int i = 0; i < itens.getSlots(); i++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    itens.getStackInSlot(i));
        }
    }

    // ------------------------------------------------------------------ getters
    public TipoMaquina getTipo() {
        return tipo;
    }

    public Tier getTier() {
        return tier;
    }

    public EnergiaMaquina getEnergia() {
        return energia;
    }

    public ItemStackHandler getItens() {
        return itens;
    }

    /** Mesmo valor que a tela recebe (0..7), util para testes e integracoes. */
    public int valorTela(int indice) {
        return dados.get(indice);
    }

    // ------------------------------------------------------------------ salvar
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registros) {
        super.saveAdditional(tag, registros);
        tag.putInt("energia", energia.getEnergyStored());
        tag.put("itens", itens.serializeNBT(registros));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registros) {
        super.loadAdditional(tag, registros);
        energia.definir(tag.getInt("energia"));
        if (tag.contains("itens")) {
            CompoundTag t = tag.getCompound("itens");
            t.putInt("Size", tipo.slots);
            itens.deserializeNBT(registros, t);
        }
    }

    // ------------------------------------------------------------------ tela
    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventario, Player player) {
        return new MaquinaMenu(id, inventario, this, dados);
    }

    // ------------------------------------------------------------------ GeckoLib
    protected abstract void registrarAnimacoes(AnimatableManager.ControllerRegistrar controles);

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controles) {
        registrarAnimacoes(controles);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
