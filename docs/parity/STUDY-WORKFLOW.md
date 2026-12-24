# Workflow de estudo do Immersive Engineering canônico

Objetivo: saber, item por item, o que o canônico tem e em que estado isso está na nossa 1.7.10.
É repetível: quando o canônico lançar versão nova, rode de novo e compare os ledgers.

## Passos

1. **Fixar o canônico.** Clone `BluSunrize/ImmersiveEngineering` e anote branch, commit e versão em `docs/parity/README.md`.
2. **Inventariar.** `python3 tools/parity/canon_inventory.py <canônico> > docs/parity/canon-inventory.tsv`.
3. **Estudar por área, em paralelo.** Uma leitura por área da tabela abaixo; cada uma grava um ledger.
4. **Conferir cobertura.** `python3 tools/parity/check_ledger.py` falha se alguma linha do inventário não estiver em nenhum ledger.
5. **Consolidar.** Atualize `DESIGN.md` e `PLAN.md` a partir dos ledgers.

## Áreas

| Ledger | Linhas do inventário |
|---|---|
| `ledger/decoration.tsv` | `block` de construção/decoração/minério/armazenamento, `banner`, `worldgen` de minério |
| `ledger/multiblocks.tsv` | `multiblock`, `renderer`, `menu` de multiblocos, blocos formados |
| `ledger/devices.tsv` | `block` de dispositivos (metal, madeira, redstone, fios, canos), `conveyor`, `menu` de dispositivos, `fluid` |
| `ledger/equipment.tsv` | `item`, `bullet`, `shadercase`, `entity`, `effect`, `key`, `damage`, `mixin`, `menu` de itens |
| `ledger/data.tsv` | `recipe`, `config`, `loot`, `worldgen` de veios |
| `ledger/presentation.tsv` | `sound`, `manual`, `advancement`, `compat` |

## Formato do ledger

TSV sem cabeçalho, seis colunas: `kind`, `id`, `status`, `ours`, `size`, `note`.

- `id` aceita curinga (`recipe  sawmill/*`) quando todas as linhas têm o mesmo estado e a mesma razão.
- `status`: `PRESENT` (existe e os valores conferem com o canônico), `PARTIAL` (existe, mas difere; `note` diz em quê),
  `MISSING` (não existe), `ADAPT` (o conceito não existe na 1.7.10; `note` diz o equivalente mais fiel),
  `NA` (só existe por causa do motor moderno, sem efeito para o jogador).
- `ours`: arquivo, bloco:meta ou item:meta nosso; `-` se não existe.
- `size`: `S` (até ~150 linhas), `M` (até ~600), `L` (mais).
- `note`: curta e verificável, com valores e arquivo canônico quando houver diferença.

Só marque `PRESENT` depois de comparar os valores nos dois códigos. Nome igual não basta.
