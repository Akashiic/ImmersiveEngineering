# Paridade com o Immersive Engineering canônico

| Arquivo | Para quê |
|---|---|
| [STUDY-WORKFLOW.md](STUDY-WORKFLOW.md) | Como estudar o canônico e gerar o ledger |
| [DESIGN.md](DESIGN.md) | Decisões técnicas |
| [PLAN.md](PLAN.md) | Fases e estado |
| [IMPLEMENT-WORKFLOW.md](IMPLEMENT-WORKFLOW.md) | Passo a passo de cada família |
| `canon-inventory.tsv` | Tudo que o canônico registra |
| `ledger/*.tsv` | Estado de cada item |

Canônico: `BluSunrize/ImmersiveEngineering`, branch `1.21.1`, commit `75a27f03e4243544243567e8d5c38d336f4f10f4` (12.4.3-pre).
Os documentos de `docs/engineering` e `docs/backport-1.7.10` são o histórico anterior a esta linha.

Preparar o ambiente: `tools/fetch-libs.sh`, depois `./gradlew build` com JDK 8, 17 e 21 instalados.
