Tidal Estuary adds tidal power to Minecraft. Build water wheels on the shore, sink turbines into the sea, and set up an osmotic membrane where a river meets the ocean. Every machine comes in three tiers and runs on Forge Energy (FE), so it works with cables and machines from other mods.

**Requires [GeckoLib](https://modrinth.com/mod/geckolib).** Minecraft 1.21.1, NeoForge.

New players get the **Estuary Guide**, an in-game book (English or Portuguese) that walks through every machine and its recipe.

## How the tide works

The sea rises and falls twice every Minecraft day. Mills and turbines follow the current, which is strongest halfway between high and low tide and almost stops when the tide turns. Full and new moons bring the strongest tides, quarter moons the weakest. There are no tides in the Nether or the End.

## Generators

| | Tier I | Tier II | Tier III |
|---|---|---|---|
| Tidal Mill | 20 FE/t | 60 FE/t | 160 FE/t |
| Tidal Turbine | 40 FE/t | 120 FE/t | 320 FE/t |
| Osmotic Membrane | 12 FE/t | 36 FE/t | 96 FE/t |

The **Tidal Mill** needs water under its wheel (at least 3 blocks in the 3×3 area below it).

The **Tidal Turbine** has to be underwater, with water on at least 4 of its 6 sides.

The **Osmotic Membrane** ignores the tide and runs day and night, but only in a real estuary: it needs water next to it and both a river and an ocean (or beach) within 16 blocks. It uses Osmotic Filters, and each one lasts an hour.

## Storage and control

The **Tidal Accumulator** holds 500k, 2M or 8M FE depending on the tier, and moves 1,000, 4,000 or 16,000 FE/t. It takes power from every side and only sends it out the front, the side with the yellow and black stripe. It has slots to charge and drain items and gives a comparator signal.

The **Sluice Gate** boosts every turbine within 4 blocks while it's open, up to double their output. The more Dam Concrete you build around it (up to 24 blocks), the bigger the boost. You can open it from its screen or wire it to redstone.

## Cables

Copper, Reinforced and Advanced cables carry 1,000, 4,000 and 16,000 FE/t per network. They only connect to cables of the same tier, plus any block that uses FE. They can be placed underwater, and a flooded cable still counts as water for turbines and mills.

## Getting started

1. Craft a Tidal Mill (logs, planks and copper) and place it on the shore with water under the wheel.
2. Run copper cable to a Tidal Accumulator and watch it charge as the tide moves.
3. Upgrade machines with iron and prismarine shards for Tier II, then diamonds and prismarine crystals for Tier III. Accumulators use gold and redstone blocks for Tier II.
4. Look for a river mouth to set up an Osmotic Membrane for steady power.

## Source and license

MIT licensed, so feel free to use it in modpacks. Source code and bug reports: [github.com/brendorodr/tidal-estuary](https://github.com/brendorodr/tidal-estuary)

Also available in Brazilian Portuguese.

---

## Em português

O Tidal Estuary traz energia das marés para o Minecraft. Construa rodas d'água na costa, afunde turbinas no mar e monte uma membrana osmótica onde o rio encontra o oceano. Todas as máquinas têm três tiers e usam Forge Energy (FE), então funcionam com cabos e máquinas de outros mods.

O mar sobe e desce duas vezes por dia no jogo. Moinhos e turbinas seguem a corrente, que é mais forte no meio da maré e quase para quando ela vira. Lua cheia e lua nova dão as marés mais fortes.

- **Moinho de Maré:** precisa de água embaixo da roda.
- **Turbina de Maré:** precisa estar submersa, com água em pelo menos 4 lados.
- **Membrana Osmótica:** gera o tempo todo, mas só perto de um rio e de um oceano, e gasta Filtros Osmóticos.
- **Acumulador de Maré:** guarda a energia e envia só pela frente.
- **Comporta:** aberta, aumenta a geração das turbinas próximas (até o dobro com Concreto de Barragem em volta).
- **Cabos:** de cobre, reforçado e avançado, e funcionam debaixo d'água.

Requer GeckoLib. Licença MIT.
