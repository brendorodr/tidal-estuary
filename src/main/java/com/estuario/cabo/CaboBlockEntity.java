package com.estuario.cabo;

import com.estuario.registro.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/** Guarda a referencia da rede (nao tica, nao salva nada: a rede e remontada quando preciso). */
public class CaboBlockEntity extends BlockEntity {
    @Nullable
    private RedeDeCabos rede;

    public CaboBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CABO.get(), pos, state);
    }

    void definirRede(RedeDeCabos rede) {
        this.rede = rede;
    }

    public void invalidarRede() {
        if (rede != null) rede.invalidar();
        rede = null;
    }

    @Nullable
    public RedeDeCabos getRede() {
        if (level == null || level.isClientSide) return null;
        if (rede == null || rede.invalida()) {
            if (!(getBlockState().getBlock() instanceof CaboBlock tipo)) return null;
            rede = RedeDeCabos.construir(level, worldPosition, tipo);
        }
        return rede;
    }

    @Override
    public void setRemoved() {
        invalidarRede();
        super.setRemoved();
    }

    /** O que outros mods/maquinas enxergam neste lado do cabo. */
    public IEnergyStorage energiaLado(@Nullable Direction lado) {
        BlockPos origem = lado == null ? null : worldPosition.relative(lado);
        return new IEnergyStorage() {
            @Override
            public int receiveEnergy(int max, boolean simular) {
                RedeDeCabos r = getRede();
                return r == null ? 0 : r.receber(level, origem, max, simular);
            }

            @Override
            public int extractEnergy(int max, boolean simular) {
                return 0;
            }

            @Override
            public int getEnergyStored() {
                return 0;
            }

            @Override
            public int getMaxEnergyStored() {
                return getBlockState().getBlock() instanceof CaboBlock c ? c.getTransferencia() : 0;
            }

            @Override
            public boolean canExtract() {
                return false;
            }

            @Override
            public boolean canReceive() {
                return true;
            }
        };
    }
}
