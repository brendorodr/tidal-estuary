# 🌊 Tidal Estuary

**Harness the power of the tides.** Build water wheels along the shore, sink turbines into the sea, filter river water against salt water, and store it all in tidal accumulators. Every machine is animated, has its own screen, and comes in **three tiers**.

> Requires **GeckoLib 4.7+** · Minecraft **1.21.1** · **NeoForge**
> Uses **Forge Energy (FE)**: works with cables, batteries and machines from other mods.

---

## 🌙 The tide is alive

The sea rises and falls **twice per Minecraft day**.

- The **current is strongest** halfway through the rising and falling tide, and **almost stops** at high and low water (slack tide).
- The **moon matters**: full and new moons bring the strongest tides (100%), quarter moons the weakest (60%).
- Tidal machines don't work in dimensions without a day cycle (Nether, End).

Each machine's screen shows the current tide level, whether it's rising or falling, and **exactly why** a machine is stopped.

---

## ⚡ Generators

| Machine | Tier I | Tier II | Tier III | What it needs |
|---|---|---|---|---|
| **Tidal Mill** | 20 FE/t | 60 FE/t | 160 FE/t | Water under the wheel (3×3 area, at least 3 blocks) |
| **Tidal Turbine** | 40 FE/t | 120 FE/t | 320 FE/t | Submerged: water on at least 4 of its 6 sides |
| **Osmotic Membrane** | 12 FE/t | 36 FE/t | 96 FE/t | Water on 2 sides, a **river and an ocean (or beach)** within 16 blocks, and an Osmotic Filter |

Values are peak output. Mills and turbines follow the tidal current and the moon. The **Osmotic Membrane** produces a **constant** output, day and night, as long as it sits in a real estuary where fresh water meets the sea. Each **Osmotic Filter** lasts one hour of filtering.

---

## 🔋 Storage and control

**Tidal Accumulator**: stores energy in three tiers.

| | Tier I | Tier II | Tier III |
|---|---|---|---|
| Capacity | 500,000 FE | 2,000,000 FE | 8,000,000 FE |
| Transfer | 1,000 FE/t | 4,000 FE/t | 16,000 FE/t |

- Receives energy on every side and **outputs only through the front** (the yellow-and-black stripe).
- Slots to charge and discharge items, a fill gauge that rises with the charge, and a **comparator** signal.

**Sluice Gate**: open it and every turbine within 4 blocks gets a bonus of **up to ×2**.
- The bonus grows with the **Dam Concrete** around the gate (up to 24 blocks within 3 blocks of it).
- Control it from its screen or by **redstone**: ignore, open on signal, or close on signal.
- The panel slides up and the handwheel spins when it opens.

---

## 🔌 Cables

| Cable | Copper | Reinforced | Advanced |
|---|---|---|---|
| Transfer per network | 1,000 FE/t | 4,000 FE/t | 16,000 FE/t |

- Cables connect to cables **of the same tier** and to **any block with energy** (FE), including other mods.
- Energy is split evenly between all connected machines.
- Cables can be **placed underwater** (waterlogged), and a flooded cable still counts as water for turbines and mills, so you can wire a submerged turbine without draining the sea around it.

---

## 🛠️ Getting started

1. Craft **Dam Concrete** (gravel, sand and a water bucket) and a **Tidal Mill** (logs, planks and copper).
2. Place the mill on the shore with **water underneath** the wheel.
3. Run **Copper Cable** to a **Tidal Accumulator** and watch it charge as the tide flows.
4. Upgrade a machine by crafting it with iron and prismarine shards (**Tier II**), then diamonds and prismarine crystals (**Tier III**). Accumulators use gold and redstone blocks for Tier II.
5. Find a river mouth to set up an **Osmotic Membrane** for steady, tide-independent power.

All recipes show up in **JEI / EMI** if you have one of them installed.

---

## 🌍 Languages

English and Brazilian Portuguese (Português do Brasil).

## 📜 Source and license

Open source under the **MIT License**: free to use in modpacks.
Source code and issue tracker: [github.com/brendorodr/tidal-estuary](https://github.com/brendorodr/tidal-estuary)

---

---

# 🌊 Tidal Estuary (Português)

**Use a força das marés.** Construa rodas d'água na costa, afunde turbinas no mar, filtre água de rio contra água salgada e guarde tudo em acumuladores. Toda máquina é animada, tem sua própria tela e vem em **três tiers**.

> Requer **GeckoLib 4.7+** · Minecraft **1.21.1** · **NeoForge**
> Usa **Forge Energy (FE)**: funciona com cabos, baterias e máquinas de outros mods.

## 🌙 A maré é viva

- O mar sobe e desce **duas vezes por dia** no jogo.
- A corrente é **mais forte** no meio da enchente e da vazante e **quase para** na maré cheia e na vazia (estofo).
- **Lua cheia e lua nova** dão as marés mais fortes (100%); quarto crescente e minguante, as mais fracas (60%).
- A tela de cada máquina mostra a maré e **o motivo** de ela estar parada.

## ⚡ Geradores

| Máquina | Tier I | Tier II | Tier III | Precisa de |
|---|---|---|---|---|
| **Moinho de Maré** | 20 FE/t | 60 FE/t | 160 FE/t | Água embaixo da roda (área 3×3, mínimo 3 blocos) |
| **Turbina de Maré** | 40 FE/t | 120 FE/t | 320 FE/t | Estar submersa: água em pelo menos 4 dos 6 lados |
| **Membrana Osmótica** | 12 FE/t | 36 FE/t | 96 FE/t | Água em 2 lados, **rio e oceano (ou praia)** a até 16 blocos e um Filtro Osmótico |

Os valores são o máximo. Moinho e turbina seguem a corrente da maré e a lua. A **Membrana Osmótica** gera de forma **constante**, dia e noite, desde que esteja num estuário de verdade, onde a água doce encontra o mar. Cada **Filtro Osmótico** dura uma hora de filtragem.

## 🔋 Armazenamento e controle

**Acumulador de Maré**: 500 mil / 2 milhões / 8 milhões de FE, transferindo 1.000 / 4.000 / 16.000 FE/t.
- Recebe por todos os lados e **envia só pela frente** (a faixa amarela e preta).
- Tem slots para carregar e descarregar itens, medidor de carga animado e sinal para **comparador**.

**Comporta**: aberta, dá às turbinas a até 4 blocos um bônus de **até ×2**.
- O bônus cresce com o **Concreto de Barragem** em volta (até 24 blocos, num raio de 3).
- Controle pela tela ou por **redstone**: ignorar, abrir com sinal ou fechar com sinal.

## 🔌 Cabos

- **Cobre, Reforçado e Avançado**: 1.000 / 4.000 / 16.000 FE/t por rede.
- Ligam em cabos **do mesmo tier** e em **qualquer bloco com energia (FE)**, de qualquer mod, dividindo a energia por igual.
- Podem ficar **debaixo d'água**, e o cabo alagado continua contando como água para turbinas e moinhos.

## 🛠️ Começando

1. Faça **Concreto de Barragem** (cascalho, areia e balde d'água) e um **Moinho de Maré** (troncos, tábuas e cobre).
2. Coloque o moinho na costa com **água embaixo** da roda.
3. Ligue um **Cabo de Cobre** até um **Acumulador de Maré** e veja carregar com a maré.
4. Para subir de tier, faça a máquina com ferro e fragmentos de prismarinho (**Tier II**), depois diamante e cristais de prismarinho (**Tier III**). O acumulador usa ouro e bloco de redstone no Tier II.
5. Procure a foz de um rio para montar uma **Membrana Osmótica** e ter energia constante.

## 📜 Código e licença

Código aberto sob a **licença MIT**: pode usar em modpacks.
Código e relato de problemas: [github.com/brendorodr/tidal-estuary](https://github.com/brendorodr/tidal-estuary)
