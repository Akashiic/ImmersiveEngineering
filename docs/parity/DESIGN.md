# Desenho: espelhar o IE 1.21.1 na 1.7.10

Canônico fixado: `BluSunrize/ImmersiveEngineering`, branch `1.21.1`, commit `75a27f03`, versão 12.4.3-pre.
Estado item a item: `ledger/*.tsv`. Placar: `python3 tools/parity/check_ledger.py`.

## Regra de fidelidade

O canônico decide valor, estrutura, comportamento, textura, som e texto. Só há diferença quando o Forge 1.7.10 não tem
o conceito (`ADAPT`); aí o ledger registra o equivalente mais fiel.

**Mundos existentes não limitam a fidelidade.** Decisão do Gabriel em 2026-12-22: "Fiel, sem compatibilidade". Não se
escreve migração, modo legado nem segunda tabela de estrutura; máquinas já montadas podem desmontar errado ou perder
conteúdo. Cada PR que causa isso avisa na descrição, para que o mundo seja copiado antes de atualizar.

## Camadas

```
 dados canônicos (JSON, OBJ, PNG, OGG, texto)  -- copiados por script, nunca reescritos à mão
        |
 mapa de nomes (tools/parity/id-map.tsv)       -- id canônico -> item:meta / oredict nosso
        |
 carregador de receitas   | manual | sons | conquistas
        |
 fundações: fila de processo, energia média, portas, redstone inversível, comparador, memória de estrutura
        |
 máquinas | dispositivos | redes (energia, redstone, dano) | ferramentas | mundo
        |
 fachada pública antiga (IEContent, ImmersiveNetHandler, *Recipe, TileEntity*)  -- assinaturas congeladas
        |
 ImmersivePetroleum, Arcane Engineering
```

## Decisões

| Tema | Decisão | Motivo |
|---|---|---|
| UniMixins | Usar, só para volume de som já tocando (earmuffs) e poses de braço e planador | O resto tem evento Forge ou access transformer |
| GTNHLib | Não depender por enquanto; reavaliar em cada fase | Nada no levantamento exige; o loader OBJ próprio já funciona com Angelica |
| ModularUI2 | Não usar | As telas canônicas são PNG de fundo + slots; `GuiContainer` reproduz pixel a pixel |
| GeckoLib | Não usar | O canônico anima OBJ e modelos humanoides por código, sem keyframes |
| Et Futurum | Integração opcional (minério de deepslate, raw ore, padrões de estandarte) | Está no pack, mas o IE tem de carregar sem ele |
| Receitas | Embarcar os JSON canônicos e lê-los no `postInit`; Java só para receitas especiais | São 1.267; registro manual diverge a cada versão |
| Registro | Acrescentar metas; blocos novos em famílias novas; GUI IDs novos a partir de 32 | Outros mods e receitas do pack apontam para as metas atuais, e mantê-las não custa fidelidade |
| Redes de fio | Portar a rede do canônico (`api/wires`) e apagar a antiga | Pontos de conexão, redes por tipo e curvas não cabem no `ImmersiveNetHandler`; o ImmersivePetroleum passa à API nova no PR dele |
| Multiblocos | Trocar a estrutura pela canônica, sem tabela antiga | Decisão acima |
| Extras só nossos | Saem quando atrapalham o canônico (o caixote aéreo e seu dispensador saíram na fase 6); os outros ficam atrás da opção "legacy extras" | O canônico não os tem |

## Fundações que faltam

1. **Fila de processo** genérica (na máquina e no mundo), extraída do `TileEntityAutoWorkbench`.
2. **Energia média** com overclock, como `AveragingEnergyStorage`.
3. **Portas declarativas** por multibloco: posição, lado e tipo, no lugar de números `pos` espalhados.
4. **Redstone inversível** e **comparador** padronizados para todas as máquinas.
5. **Memória de estrutura**: o que cada posição era antes de formar.
6. **Estruturas a partir do NBT canônico**, convertido por script.
7. **Categorias de fio e pontos de conexão**, com redes separadas de energia, redstone e dano.
8. **Dureza, resistência, som e ferramenta por meta** (`setResistance(R / 0.6)` para resultar no R canônico).

## Riscos

| Risco | Contenção |
|---|---|
| Quebrar o ImmersivePetroleum, que injeta mixins em `TileEntityRefinery`, `ContainerRefinery`, `ItemDrill` e `IEPotions` | Compilar o IP contra o IE novo a cada fase que toca essas classes |
| Faltar bloco ou item para uma receita | O carregador registra no log cada id sem mapa; o placar de receitas não sobe |
| Renderização com Angelica | Teste no cliente com Angelica antes de fechar cada fase visual |
| Licença do upstream | Não publicar JAR; arte e texto canônicos ficam só no fork |
