package com.estuario.teste;

import com.estuario.Estuario;
import com.estuario.bloco.BlocoComporta;
import com.estuario.bloco.BlocoMaquina;
import com.estuario.bloco.entidade.AcumuladorBlockEntity;
import com.estuario.bloco.entidade.ComportaBlockEntity;
import com.estuario.bloco.entidade.MaquinaBlockEntity;
import com.estuario.GuiaInicial;
import com.estuario.cabo.CaboBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import com.estuario.maquina.Status;
import com.estuario.maquina.TipoMaquina;
import com.estuario.registro.ModBlocks;
import com.estuario.registro.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Testes automaticos (rodam com: gradle runGameTestServer). Montam cada cenario
 * num mundo de teste, deixam o jogo rodar e conferem a energia de verdade.
 */
@GameTestHolder(Estuario.MODID)
@PrefixGameTestTemplate(false)
public final class TestesEstuario {
    private TestesEstuario() {}

    private static Block maquina(TipoMaquina tipo, int tier) {
        return ModBlocks.MAQUINAS.get(tipo).get(tier).get();
    }

    private static MaquinaBlockEntity be(GameTestHelper h, BlockPos p) {
        return (MaquinaBlockEntity) h.getBlockEntity(p);
    }

    private static void aguaEmVolta(GameTestHelper h, BlockPos centro) {
        for (Direction d : Direction.values()) h.setBlock(centro.relative(d), Blocks.WATER);
    }

    @GameTest(template = "vazio")
    public static void moinhoGeraComAguaEMare(GameTestHelper h) {
        h.getLevel().setDayTime(0);
        for (int x = 1; x <= 3; x++) for (int z = 1; z <= 3; z++) h.setBlock(new BlockPos(x, 1, z), Blocks.WATER);
        BlockPos p = new BlockPos(2, 2, 2);
        h.setBlock(p, maquina(TipoMaquina.MOINHO, 0));
        h.succeedWhen(() -> {
            MaquinaBlockEntity m = be(h, p);
            h.assertTrue(m.getEnergia().getEnergyStored() > 0, "moinho nao gerou energia");
            h.assertTrue(m.valorTela(5) == Status.GERANDO.ordinal(), "status do moinho: " + Status.de(m.valorTela(5)));
            h.assertTrue(m.valorTela(6) >= 3, "moinho nao viu a agua");
        });
    }

    @GameTest(template = "vazio")
    public static void moinhoSemAguaNaoGera(GameTestHelper h) {
        BlockPos p = new BlockPos(2, 2, 2);
        h.setBlock(p, maquina(TipoMaquina.MOINHO, 0));
        h.runAfterDelay(40, () -> {
            MaquinaBlockEntity m = be(h, p);
            h.assertTrue(m.getEnergia().getEnergyStored() == 0, "moinho gerou sem agua");
            h.assertTrue(m.valorTela(5) == Status.SEM_AGUA.ordinal(), "status errado: " + Status.de(m.valorTela(5)));
            h.succeed();
        });
    }

    @GameTest(template = "vazio")
    public static void tierAvancadoGeraMais(GameTestHelper h) {
        h.getLevel().setDayTime(0);
        BlockPos a = new BlockPos(1, 2, 1);
        BlockPos b = new BlockPos(5, 2, 5);
        aguaEmVolta(h, a);
        aguaEmVolta(h, b);
        h.setBlock(a, maquina(TipoMaquina.TURBINA, 0));
        h.setBlock(b, maquina(TipoMaquina.TURBINA, 2));
        h.succeedWhen(() -> {
            int basica = be(h, a).valorTela(4);
            int avancada = be(h, b).valorTela(4);
            h.assertTrue(basica > 0, "turbina basica nao gerou");
            h.assertTrue(avancada >= basica * 7, "tier III deveria gerar ~8x: " + basica + " vs " + avancada);
        });
    }

    @GameTest(template = "vazio")
    public static void comportaAbertaDaBonusNaTurbina(GameTestHelper h) {
        h.getLevel().setDayTime(0);
        BlockPos turbina = new BlockPos(2, 2, 2);
        aguaEmVolta(h, turbina);
        h.setBlock(turbina, maquina(TipoMaquina.TURBINA, 0));
        BlockPos comporta = new BlockPos(5, 2, 2);
        h.setBlock(comporta, ModBlocks.MAQUINAS.get(TipoMaquina.COMPORTA).get(0).get()
                .defaultBlockState().setValue(BlocoComporta.ABERTA, true));
        for (int z = 0; z <= 5; z++) h.setBlock(new BlockPos(6, 1, z), ModBlocks.CONCRETO_DE_BARRAGEM.get());
        h.succeedWhen(() -> {
            MaquinaBlockEntity t = be(h, turbina);
            h.assertTrue(t.valorTela(7) > 0, "turbina sem bonus da comporta");
            h.assertTrue(t.valorTela(4) > 40, "turbina com bonus deveria passar de 40 FE/t: " + t.valorTela(4));
        });
    }

    @GameTest(template = "vazio")
    public static void comportaAbreComRedstone(GameTestHelper h) {
        BlockPos p = new BlockPos(2, 2, 2);
        h.setBlock(p, ModBlocks.MAQUINAS.get(TipoMaquina.COMPORTA).get(0).get());
        ((ComportaBlockEntity) be(h, p)).botao(1, null); // modo: abre com sinal
        h.setBlock(new BlockPos(3, 2, 2), Blocks.REDSTONE_BLOCK);
        h.succeedWhen(() -> h.assertBlockProperty(p, BlocoComporta.ABERTA, true));
    }

    @GameTest(template = "vazio")
    public static void acumuladorRecebeDoGerador(GameTestHelper h) {
        h.getLevel().setDayTime(0);
        for (int x = 1; x <= 3; x++) for (int z = 1; z <= 3; z++) h.setBlock(new BlockPos(x, 1, z), Blocks.WATER);
        BlockPos moinho = new BlockPos(2, 2, 2);
        BlockPos acumulador = new BlockPos(2, 3, 2);
        h.setBlock(moinho, maquina(TipoMaquina.MOINHO, 0));
        h.setBlock(acumulador, maquina(TipoMaquina.ACUMULADOR, 0));
        h.succeedWhen(() -> h.assertTrue(be(h, acumulador).getEnergia().getEnergyStored() > 0,
                "acumulador nao recebeu energia do moinho"));
    }

    @GameTest(template = "vazio")
    public static void acumuladorEnviaSoPelaFrente(GameTestHelper h) {
        BlockPos origem = new BlockPos(3, 2, 3);
        BlockPos frente = new BlockPos(3, 2, 2);   // norte = frente (FACING padrao)
        BlockPos lado = new BlockPos(4, 2, 3);
        h.setBlock(origem, maquina(TipoMaquina.ACUMULADOR, 0));
        h.setBlock(frente, maquina(TipoMaquina.ACUMULADOR, 0));
        h.setBlock(lado, maquina(TipoMaquina.ACUMULADOR, 0));
        be(h, origem).getEnergia().definir(100_000);
        h.succeedWhen(() -> {
            h.assertTrue(be(h, frente).getEnergia().getEnergyStored() > 0, "nao enviou pela frente");
            h.assertTrue(be(h, lado).getEnergia().getEnergyStored() == 0, "enviou pelo lado");
            h.assertBlockProperty(origem, BlocoMaquina.FACING, Direction.NORTH);
        });
    }

    @GameTest(template = "vazio")
    public static void acumuladorCarregaNivelEComparador(GameTestHelper h) {
        BlockPos p = new BlockPos(2, 2, 2);
        h.setBlock(p, maquina(TipoMaquina.ACUMULADOR, 0));
        AcumuladorBlockEntity a = (AcumuladorBlockEntity) be(h, p);
        a.getEnergia().definir(a.getEnergia().getMaxEnergyStored());
        h.succeedWhen(() -> h.assertTrue(a.valorTela(5) == Status.CHEIO.ordinal(), "acumulador cheio sem status CHEIO"));
    }

    @GameTest(template = "vazio")
    public static void membranaPrecisaDeRioEOceano(GameTestHelper h) {
        BlockPos p = new BlockPos(2, 2, 2);
        aguaEmVolta(h, p);
        h.setBlock(p, maquina(TipoMaquina.MEMBRANA, 0));
        be(h, p).getItens().setStackInSlot(1, new ItemStack(ModItems.FILTRO_OSMOTICO.get()));
        // o mundo de teste e planicie: sem rio e sem oceano -> nao pode gerar
        h.runAfterDelay(30, () -> {
            MaquinaBlockEntity m = be(h, p);
            h.assertTrue(m.valorTela(5) == Status.SEM_GRADIENTE.ordinal(), "status: " + Status.de(m.valorTela(5)));
            h.assertTrue(m.getEnergia().getEnergyStored() == 0, "membrana gerou sem gradiente");
            h.succeed();
        });
    }

    // ------------------------------------------------------------------ cabos
    private static Block cabo(int tier) {
        return ModBlocks.CABOS.get(tier).get();
    }

    @GameTest(template = "vazio")
    public static void caboLevaEnergiaDoMoinhoAoAcumulador(GameTestHelper h) {
        h.getLevel().setDayTime(0);
        for (int x = 0; x <= 2; x++) for (int z = 0; z <= 2; z++) h.setBlock(new BlockPos(x, 1, z), Blocks.WATER);
        h.setBlock(new BlockPos(1, 2, 1), maquina(TipoMaquina.MOINHO, 0));
        for (int x = 2; x <= 4; x++) h.setBlock(new BlockPos(x, 2, 1), cabo(0));
        BlockPos acumulador = new BlockPos(5, 2, 1);
        h.setBlock(acumulador, maquina(TipoMaquina.ACUMULADOR, 0));
        h.succeedWhen(() -> {
            h.assertTrue(be(h, acumulador).getEnergia().getEnergyStored() > 0, "energia nao chegou pelo cabo");
            h.assertBlockProperty(new BlockPos(3, 2, 1), CaboBlock.LIGACOES.get(Direction.EAST), true);
        });
    }

    @GameTest(template = "vazio")
    public static void cabosDeTiersDiferentesNaoLigam(GameTestHelper h) {
        h.getLevel().setDayTime(0);
        for (int x = 0; x <= 2; x++) for (int z = 0; z <= 2; z++) h.setBlock(new BlockPos(x, 1, z), Blocks.WATER);
        h.setBlock(new BlockPos(1, 2, 1), maquina(TipoMaquina.MOINHO, 0));
        h.setBlock(new BlockPos(2, 2, 1), cabo(0));
        h.setBlock(new BlockPos(3, 2, 1), cabo(1));
        h.setBlock(new BlockPos(4, 2, 1), cabo(1));
        BlockPos acumulador = new BlockPos(5, 2, 1);
        h.setBlock(acumulador, maquina(TipoMaquina.ACUMULADOR, 0));
        h.runAfterDelay(40, () -> {
            h.assertTrue(be(h, acumulador).getEnergia().getEnergyStored() == 0, "cabos de tiers diferentes se ligaram");
            h.assertBlockProperty(new BlockPos(2, 2, 1), CaboBlock.LIGACOES.get(Direction.EAST), false);
            h.succeed();
        });
    }

    @GameTest(template = "vazio")
    public static void caboRespeitaLimiteDoTier(GameTestHelper h) {
        BlockPos origem = new BlockPos(3, 2, 4);
        BlockPos destino = new BlockPos(3, 2, 1);
        h.setBlock(new BlockPos(3, 2, 3), cabo(0));
        h.setBlock(new BlockPos(3, 2, 2), cabo(0));
        h.setBlock(origem, maquina(TipoMaquina.ACUMULADOR, 2));
        h.setBlock(destino, maquina(TipoMaquina.ACUMULADOR, 2));
        be(h, origem).getEnergia().definir(8_000_000);
        h.runAfterDelay(10, () -> {
            int chegou = be(h, destino).getEnergia().getEnergyStored();
            h.assertTrue(chegou > 0, "nada passou pelo cabo");
            h.assertTrue(chegou <= 12_000, "cabo de cobre passou mais que 1.000 FE/t: " + chegou);
            h.succeed();
        });
    }

    @GameTest(template = "vazio")
    public static void caboSubmersoLigaTurbina(GameTestHelper h) {
        h.getLevel().setDayTime(0);
        BlockPos turbina = new BlockPos(2, 2, 2);
        for (Direction d : new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST}) {
            h.setBlock(turbina.relative(d), Blocks.WATER);
        }
        BlockState molhado = cabo(1).defaultBlockState().setValue(CaboBlock.WATERLOGGED, true);
        h.setBlock(new BlockPos(3, 2, 2), molhado);
        h.setBlock(new BlockPos(4, 2, 2), molhado);
        h.setBlock(turbina, maquina(TipoMaquina.TURBINA, 0));
        BlockPos acumulador = new BlockPos(5, 2, 2);
        h.setBlock(acumulador, maquina(TipoMaquina.ACUMULADOR, 0));
        h.succeedWhen(() -> {
            h.assertTrue(be(h, turbina).valorTela(6) == 6, "cabo submerso deveria contar como agua");
            h.assertTrue(be(h, acumulador).getEnergia().getEnergyStored() > 0, "turbina nao mandou energia pelo cabo");
        });
    }

    // ------------------------------------------------------------------ guia
    @GameTest(template = "vazio")
    public static void guiaEntregueSoUmaVez(GameTestHelper h) {
        Player jogador = h.makeMockPlayer(GameType.SURVIVAL);
        h.assertTrue(GuiaInicial.darSeNecessario(jogador), "primeira entrada deveria dar o guia");
        h.assertFalse(GuiaInicial.darSeNecessario(jogador), "segunda entrada nao deveria dar outro guia");
        int livros = jogador.getInventory().countItem(ModItems.GUIA_DO_ESTUARIO.get());
        h.assertTrue(livros == 1, "jogador deveria ter 1 guia, tem " + livros);
        h.succeed();
    }

    @GameTest(template = "vazio")
    public static void receitasCarregadas(GameTestHelper h) {
        String[] ids = {"concreto_de_barragem", "comporta", "filtro_osmotico", "moinho_de_mare_avancado",
                "turbina_de_mare_reforcada", "membrana_osmotica_avancada", "acumulador_de_mare_avancado",
                "cabo_de_cobre", "cabo_reforcado", "cabo_avancado", "guia_do_estuario"};
        for (String id : ids) {
            h.assertTrue(h.getLevel().getRecipeManager().byKey(Estuario.id(id)).isPresent(), "receita faltando: " + id);
        }
        h.succeed();
    }
}
