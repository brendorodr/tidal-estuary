package com.estuario.bloco.entidade;

import com.estuario.maquina.Status;
import com.estuario.registro.ModBlockEntities;
import com.estuario.registro.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Membrana osmotica (energia azul): gera quando agua doce encontra agua salgada.
 * Precisa de: agua em pelo menos 2 lados, bioma de RIO e bioma de OCEANO/PRAIA
 * a ate 16 blocos (um estuario!) e um Filtro Osmotico, que gasta 1 ponto por segundo.
 * A geracao e constante (nao depende da mare) — complementa moinhos e turbinas.
 */
public class MembranaBlockEntity extends GeradorBlockEntity {
    public static final int SLOT_FILTRO = 1;
    public static final int AGUA_MINIMA = 2;
    public static final int RAIO_BIOMA = 16;

    private int agua = -1;
    private boolean oceano;
    private boolean rio;
    private boolean biomasLidos;

    public MembranaBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MEMBRANA.get(), pos, state, "filtrando");
    }

    @Override
    protected int calcularGeracao() {
        long t = level.getGameTime();
        if (agua < 0 || t % 20 == 0) {
            List<BlockPos> lados = new ArrayList<>();
            for (Direction d : Direction.values()) lados.add(worldPosition.relative(d));
            agua = contarAgua(lados);
        }
        if (!biomasLidos || t % 200 == 0) lerBiomas();

        ItemStack filtro = itens.getStackInSlot(SLOT_FILTRO);
        extraA = filtro.isEmpty() ? 0
                : Math.round(100f * (filtro.getMaxDamage() - filtro.getDamageValue()) / filtro.getMaxDamage());
        extraB = (oceano ? 1 : 0) | (rio ? 2 : 0);

        if (agua < AGUA_MINIMA) {
            status = Status.SEM_AGUA;
            return 0;
        }
        if (!oceano || !rio) {
            status = Status.SEM_GRADIENTE;
            return 0;
        }
        if (filtro.isEmpty()) {
            status = Status.SEM_FILTRO;
            return 0;
        }
        if (energia.cheio()) {
            status = Status.CHEIO;
            return 0;
        }
        if (t % 20 == 0) gastarFiltro(filtro);
        status = Status.GERANDO;
        return tipo.geracao(tier);
    }

    private void gastarFiltro(ItemStack filtro) {
        int dano = filtro.getDamageValue() + 1;
        if (dano >= filtro.getMaxDamage()) {
            itens.setStackInSlot(SLOT_FILTRO, ItemStack.EMPTY);
        } else {
            filtro.setDamageValue(dano);
            setChanged();
        }
    }

    private void lerBiomas() {
        biomasLidos = true;
        oceano = false;
        rio = false;
        for (int dx = -RAIO_BIOMA; dx <= RAIO_BIOMA; dx += 8) {
            for (int dz = -RAIO_BIOMA; dz <= RAIO_BIOMA; dz += 8) {
                Holder<Biome> b = level.getBiome(worldPosition.offset(dx, 0, dz));
                if (b.is(BiomeTags.IS_OCEAN) || b.is(BiomeTags.IS_BEACH)) oceano = true;
                if (b.is(BiomeTags.IS_RIVER)) rio = true;
            }
        }
    }

    @Override
    protected boolean itemValido(int slot, ItemStack stack) {
        if (slot == SLOT_FILTRO) return stack.is(ModItems.FILTRO_OSMOTICO.get());
        return super.itemValido(slot, stack);
    }

    @Override
    public int[][] posicoesSlots() {
        return new int[][]{{152, 54}, {152, 18}};
    }
}
