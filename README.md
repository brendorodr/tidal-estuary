<img src="arte/icone_512.png" alt="Tidal Estuary" width="160" align="right">

# Tidal Estuary

Mod de **energia das marés** para Minecraft **1.21.1** (NeoForge + GeckoLib 4).
Moinhos, turbinas, membranas osmóticas, acumuladores, comportas e cabos — em três tiers.

*A tidal-power mod for Minecraft 1.21.1 (NeoForge + GeckoLib). Tidal mills, turbines, osmotic membranes,
accumulators, sluice gates and cables, in three tiers. Game text available in English and Brazilian Portuguese.*

## Como funciona

A maré sobe e desce **duas vezes por dia** no jogo. A corrente é forte no meio da enchente/vazante e quase
para no estofo (maré cheia ou vazia). **Lua cheia e lua nova** dão marés mais fortes.
Toda a energia é **FE (Forge Energy)**, compatível com cabos e máquinas de outros mods.

| Bloco | Tier I / II / III | Precisa de |
|---|---|---|
| Moinho de Maré | 20 / 60 / 160 FE/t | Água embaixo da roda (3×3) |
| Turbina de Maré | 40 / 120 / 320 FE/t | Estar submersa (água em 4+ lados) |
| Membrana Osmótica | 12 / 36 / 96 FE/t (constante) | Água ao lado, **rio e oceano** a até 16 blocos e um Filtro Osmótico |
| Acumulador de Maré | 500 mil / 2 M / 8 M FE | Recebe pelos lados, envia pela frente |
| Comporta | — | Aberta, multiplica as turbinas próximas (até ×2 com Concreto de Barragem) |
| Cabos (cobre / reforçado / avançado) | 1.000 / 4.000 / 16.000 FE/t | Ligam só no mesmo tier; funcionam debaixo d'água |

Cada máquina tem sua própria tela com energia, produção, maré e o motivo de estar parada.

## Compilar

Precisa do **JDK 21**.

```bash
./gradlew build            # gera build/libs/tidal-estuary-<versao>.jar
./gradlew runClient        # abre o jogo com o mod
./gradlew runGameTestServer  # roda os testes automaticos (GameTest)
```

## Estrutura

- `src/main/java/com/estuario/` — código (máquinas, energia, cabos, telas, testes)
- `ferramentas/gerar_assets.py` — gera **modelos GeckoLib, animações, texturas por tier, receitas, loot e traduções**.
  Edite aqui e rode `python ferramentas/gerar_assets.py` (precisa de Pillow).
- `blockbench/` — modelos para visualizar no Blockbench (fonte da verdade é o script acima)

O id interno do mod é `estuario`.

## Licença

[MIT](LICENSE) — livre para usar, modificar e redistribuir, mantendo o aviso de copyright.
