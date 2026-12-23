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

## Fase 2, em detalhe

- [x] Metais, minérios brutos, pós, chapas, componentes eletrônicos, moldes, fios, fertilizante, baldes e fluidos novos.
- [x] `canon/names.json` liga cada nome canônico ao nosso; as receitas são lidas dos arquivos canônicos (`tools/parity/import_recipes.py`).
- [x] Receita canônica carregada substitui a antiga de mesmo resultado. Receita sem conteúdo correspondente fica de fora e aparece no log.
- [x] Ingrediente que só existe em versões novas usa o Et Futurum; sem ele, usa o substituto de `stand_ins` (corrente vira barras de ferro, por exemplo).

## Fase 3, em detalhe

- [x] Cubos, pilares, vidros, minérios (também os de ardósia), blocos brutos, lajes, escadas, muros e andaimes canônicos.
- [x] Modelos canônicos assados por `tools/parity/bake_models.py` e desenhados por `BlockRenderCanon`.
- [x] Passarelas, janelas, portas, alçapões, cercas e portões, postes, suportes de parede, escadas de mão, lanternas, placas de aviso, letreiros, concreto projetado, serragem, cortina de tiras, arame farpado, almofada, barril de pólvora e cânhamo em vaso.
- [x] Vistos e usados no jogo com o pacote de teste; servidor dedicado sobe; ImmersivePetroleum compila.
- Limites da 1.7.10: texto só de um lado do letreiro; aldeões e zumbis só reconhecem a porta de madeira do jogo.
- Fica para depois: choque do arame farpado ligado à rede (fase 6), estandartes (fase 8), arte do balão (fase 7), tela de edição do letreiro com a nossa textura (fase 10).

## Fase 4, em detalhe

- [x] Base única para multiblocos em `common/blocks/multiblocks/machine`: estrutura lida dos arquivos canônicos, formas, portas de itens, fluidos e energia, processos, interface, comparador e redstone.
- [x] Triturador, fornos de pedra, Prensa de Metal, Engarrafadora, Bancada automática, Montadora, Prensa de óleo, Fermentador, Refinaria, Gerador a diesel, Forno a arco, Escavadeira e roda, Tanque, Silo e Para-raios.
- [x] Páginas do NEI com a disposição do JEI canônico; receitas de reciclagem calculadas dos itens.
- Limites da 1.7.10: sem estados de bloco, a orientação fica no metadado e o resto no bloco mestre.
- Fica para depois: ajuste do ImmersivePetroleum (depois das fases que ainda mudam a API), computadores (fase 10), figuras do manual com direção (fase 10).

## Fase 5, em detalhe

Feita: Misturador, Serraria, Estante de caixotes e Observador de Ressonância, sobre a base de máquinas da fase 4.

- Poções são um fluido só (`immersiveengineering_potion`), com o dano do frasco no NBT. As receitas do Misturador vêm de todas as fervuras do 1.7.10.
- A Estante guarda o conteúdo dos caixotes num inventário único enquanto eles estão nela, e o devolve ao item na retirada.
- O Observador usa tickets do `ForgeChunkManager`. No lugar do sensor de sculk calibrado, a estrutura pede um detector de luz do dia.
- Fica para depois: caixote reforçado (fase 7), lâminas na motosserra e na railgun (fase 8), páginas do manual (fase 10).

## Fase 6, em detalhe

Feita: rede de fios do canônico em `api/wires`, com pontos de conexão, redes locais e globais, perda pelo melhor caminho, queima, dano e fio cortado por blocos.

- [x] Conectores, relés, transformadores, disjuntores, medidor, lanterna elétrica e holofote como blocos próprios em `common/blocks/connectors`.
- [x] Fio de redstone com 16 canais: conector, sonda, conector agrupado, célula de estado, temporizador, quadro e sirene, com as telas do canônico.
- [x] Isoladores de passagem, Torre de Rádio e tirolesa.
- O caixote aéreo e seu dispensador, que só existiam aqui, saíram.
- Limites da 1.7.10: sem mixins, o choque é testado na atualização da criatura e o corte do fio num ouvinte do mundo.
- Fica para depois: arame farpado e eletroímã (fase 7), upgrades da tirolesa e roupa de Faraday (fase 8), páginas do manual (fase 10).

## Fase 7, em detalhe

Feita: a logística do canônico como blocos próprios em `common/blocks/devices`, cada um com o nome, o modelo e a tela do canônico.

- [x] Capacitores, dínamo, gerador termoelétrico, aquecedor, pré-aquecedor, estação de carga, barris, caixotes, carrinhos, bancadas, mesa de circuitos, unidade lógica, interface de máquina, separadores, estante de projetos, caixa de ferramentas e escotilha.
- [x] Esteiras com tipos e coberturas, calhas, eletroímã, bobina de Tesla, torretas, canos, bomba, válvula e colocador de fluido.
- [x] Moinhos de vento e de água, estufa e balão.
- [x] Veios de minério do canônico (adiantados da fase 9), broca de amostra, amostra e `/ie mineral`.
- [x] Os blocos antigos `metalDevice`, `metalDevice2` e `woodenDevice` saíram.
- Fica para a fase 8: shaders do balão e dos carrinhos, telas de configuração da bancada, roupa de Faraday e o que pede mixin (guardar o item do cursor na caixa de ferramentas, projéteis da vanilla no balão, marcas em mapas emoldurados).
- Fica para a fase 9: veios em chunks já gerados. Até lá, um mundo antigo só ganha veios em chunks novos ou por `/ie mineral put`.

## Fase 8, em detalhe

Feita: ferramentas, armas, armaduras, munições e shaders do canônico.

- [x] Martelo e alicate são itens próprios (`hammer`, `wirecutter`); outros mods devem perguntar por `Utils.isHammer`. Voltímetro, chave de fenda, ferramentas e armaduras de aço, roupa de Faraday.
- [x] Revólver com peças de atributos, todas as balas, tubo de recarga; furadeira 3×3, serra elétrica que derruba árvores, lança-químicos e railgun.
- [x] Mochila de energia com antena, planador, escudo, abafador, kit de manutenção, tubo fluorescente, luvas magnéticas e lobo com armadura.
- [x] 56 shaders em camadas (`api/shader`), com cores que pulsam, limites na textura, efeitos e raridade Obra-prima. Vestem ferramentas, escudo, balão, carrinhos, estandartes e a mochila.
- [x] Estandartes: vêm do Et Futurum. Um shader troca o bloco pelo nosso; os 9 moldes entram na receita dele. Sem o Et Futurum, essa parte fica fora do jogo.
- UniMixins agora é obrigatório: poses dos braços, encantamentos em ferramentas, sons abafados e planador (`mixins.ImmersiveEngineering.json`).
- Os shaders antigos do Botania (Spectral) e do Avaritia (Cosmic) saíram, porque o canônico não os tem.
- Fica para depois: projéteis da vanilla no balão, marcas em mapas emoldurados e guardar o item do cursor na caixa de ferramentas (fase 10); peças e sacolas em baús e vilas (fase 9); recompensas em sacolas das conquistas e lista de shaders no manual (fase 10).

## Fase 9, em detalhe

Feita: minérios, vilas, engenheiros e illagers do canônico.

- [x] Minérios com as quantidades e alturas canônicas, e o minério de níquel profundo.
- [x] As 25 casas do canônico nas vilas, com as cinco profissões de engenheiro: níveis, estoque, experiência, roupas e bancada de trabalho.
- [x] Fusilier, Commando e Bulwark, com armas, poses e saque próprios. O cerco é nosso (`EngineerRaid`), porque o da vanilla 1.7.10 nunca acontece.
- [x] Sons modernos pelo Et Futurum (`ModernSound`); sem ele tocam os equivalentes da 1.7.10.
- [x] As receitas de bancada antigas saíram: tudo vem dos arquivos canônicos. O projeto de eletrodos também saiu, porque o canônico os faz na Bottling Machine.
- A 1.7.10 só gera vilas em planícies, desertos e savanas. As casas de neve e taiga aparecem se outro mod gerar vilas nesses biomas.
- Presentes de herói da vila não existem na 1.7.10. Um cerco em andamento não continua depois de recarregar o mundo.

## Fase 10, em detalhe

Feita: manual, conquistas, configuração e integrações do canônico.

- [x] Manual: a biblioteca do canônico foi portada para `blusunrize/lib/manual`, e as entradas vêm dos arquivos dele por `tools/parity/gen_manual.py`. Outros mods acrescentam entradas com `assets/<mod>/manual/autoload.json`.
- [x] As 57 conquistas em três páginas, com recompensas em sacolas de shader e avisos de página desbloqueada (`IEAchievements`).
- [x] Opções de energia e tempo por máquina, texto na tela, nomes do OreDictionary nas dicas avançadas e tamanho da interface do manual.
- [x] ComputerCraft e OpenComputers com os aparelhos e métodos canônicos (`compat/computers`), Waila com ícone, tanques e inventário, e NEI com todas as categorias, áreas clicáveis e filtros por arrastar.
- [x] Dicas com a imagem do tambor ou do conteúdo, guardar item na caixa de ferramentas com o clique direito, muros que ligam em janelas, água que não escorre pelo lado da roda e balão que estoura com qualquer projétil.
- [x] O cortador de pedra do Et Futurum ganhou uso, porque o concreto cinzelado e as chapas de concreto só saem dele. Sem o Et Futurum, essas peças têm receita de bancada.
- A moldura "goal" das conquistas aparece como a normal: a 1.7.10 só tem duas.
- Erros do canônico que não copiamos: energia e tempo trocados em algumas opções, `setPowerMode` da bobina de Tesla invertido e números de slot que não existem no Misturador e na Refinaria.

## Fase 11, em detalhe

Feita: o JAR final foi usado no TEOF-7.3 inteiro (294 mods ativos) e num servidor dedicado com um jogador conectado.

- [x] No TEOF-7.3: o jogo abre, o mundo é criado e as 23 estruturas montam. O Immersive Petroleum precisa ser trocado junto (`Akashiic/ImmersivePetroleum#6`).
- [x] No servidor dedicado: estruturas, telas, balas, railgun, lança-químicos, furadeira, motosserra, escudo, torretas, bobina de Tesla, choque dos fios, mochila de energia, tirolesa e planador.
- [x] Defeitos achados nesses testes e corrigidos: chamadas que só existem no cliente, a queda no menu quando outro mod cria categorias de som, IDs de poção já usados por outro mod, a poção perdida no lança-químicos e o custo da Montadora vazia com milhares de receitas.
- [x] Desempenho no pacote: 500 esteiras, 500 canos, 100 estufas, 300 conectores, 50 moinhos e 50 estações de carga juntos somam cerca de 5 ms por tick.
- Um servidor carrega classes e métodos que o ambiente de desenvolvimento não distingue: antes de lançar, teste num servidor dedicado de verdade com um cliente conectado.
