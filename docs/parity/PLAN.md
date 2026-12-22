# Plano de trabalho

Cada fase é um ou mais PRs contra `1.7.10-backport`, com o placar do ledger antes e depois.

| Fase | Entrega | Depende de |
|---|---|---|
| 0 | Linhas unificadas, build reproduzível, ledger, erros do nosso código corrigidos | - |
| 1 | Valores canônicos que não mudam estrutura: perdas de fio, danos, tempos, tanques, resistências | 0 |
| 2 | Materiais, moldes, fios, baldes e fluidos novos; mapa de nomes; carregador de receitas JSON | 1 |
| 3 | Blocos de construção e decoração, minérios e texturas canônicas | 2 |
| 4 | Fundações de máquina e as 20 máquinas existentes no padrão canônico | 2 |
| 5 | Mixer, Sawmill, Shelf, Resonanz Observer | 3, 4 |
| 6 | Fios: categorias, isolados, relés, redstone e bundled, dano, razor wire, Feedthrough, Radio Tower | 4 |
| 7 | Esteiras, calhas, logística, eletroímã, Tesla, torretas, mesas | 4, 6 |
| 8 | Ferramentas: buzzsaw, powerpack, escudo, planador, Faraday, upgrades, shaders, munições | 2 |
| 9 | Mundo: veios modernos e survey tools, vilas, engenheiros, illagers | 2, 8 |
| 10 | Manual, conquistas, idiomas, NEI, Waila, ComputerCraft; sons restantes | 3 a 9 |
| 11 | Auditoria final contra o ledger, desempenho e teste no TEOF-7.3 | todas |

Sons e texturas de uma máquina entram na fase da máquina; a fase 10 cobre o que é transversal.

## Fase 0, em detalhe

- [x] Unir bancada automática R3, Alloy Kiln, Mixer M1/M2, rede C2S e Cloche multiplayer.
- [x] Build limpo a partir de um clone novo (`tools/fetch-libs.sh` + `gradlew build`), sem jars locais que não estão em Maven.
- [x] Corrigir (compila; falta exercitar cada um em jogo, na fase da máquina): aquecedor (`sockets` vazio), bomba presa ao primeiro fluido, energia do holofote e da broca de amostra que não persiste, upgrade de velocidade da broca sem efeito, saída de cânhamo da Cloche, capacitor apagado por explosão, caches de rede sem dimensão, um som por tipo de máquina.
- [x] Reciclagem do Arc Furnace: uma receita com OreDict vazio derrubava a thread e perdia parte das receitas (confirmado em jogo).
- [x] JAR reobfuscado abre num cliente 1.7.10 com mods do TEOF-7.3 (IP, Arcane Engineering, Thaumcraft, NEI, Angelica, Et Futurum) e cria um mundo.
- [x] ImmersivePetroleum compila contra o JAR sem mudança no código dele.
- [x] Servidor dedicado 1.7.10 sobe com o JAR reobfuscado (32 mods; sem Et Futurum, que cai no servidor vanilla por usar um commons-lang3 mais novo).

## Fase 1, em detalhe

- [x] Perda nos fios .0125/.003/.0008, composta ao longo do caminho e sem depender da vazão.
- [x] Danos e voo das balas e do railgun; projéteis contam para Projectile Protection; prata 1,5x contra mortos-vivos.
- [x] Tanques e buffers de refinaria, squeezer, fermenter, bottling, gerador a diesel e assembler; vazão de barris, tanque e bomba.
- [x] Tempo da broca de amostra, depleção da escavadeira, carga da charging station, durabilidade das brocas, poção sticky.
- [x] Dureza e resistência por meta nos blocos de pedra, armazenamento e lajes.
- [x] Configs antigas são refeitas uma vez para os valores que mudaram (versão .73).
- Ciclos presos à animação (metal press, bottling) e custos por receita ficam na fase 4.
