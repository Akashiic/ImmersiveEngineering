# Workflow de implementação

Executado uma vez por família (uma máquina, um grupo de dispositivos, um conjunto de blocos). Quem retoma o trabalho
começa pelo passo 1 da próxima linha não resolvida da fase atual em `PLAN.md`.

1. **Escolher.** `python3 tools/parity/check_ledger.py --missing` e pegar uma família da fase atual cujas dependências estão prontas.
2. **Ler o canônico.** Classe, dados gerados e assets da família, no commit fixado. Anotar as constantes que serão espelhadas.
3. **Conferir o legado.** Classes públicas e metas que ImmersivePetroleum, Arcane Engineering e receitas do pack usam. Elas não mudam. Mundos antigos não entram na conta (ver `DESIGN.md`).
4. **Trazer os dados por script.** OBJ, PNG, OGG, JSON e texto vêm do checkout canônico por `tools/parity/`, nunca redigitados.
5. **Implementar** sobre as fundações do `DESIGN.md`. Lógica repetida em duas máquinas vira fundação.
6. **Verificar**, nesta ordem, parando no primeiro erro:
   - `./gradlew build`;
   - teste de lógica da família;
   - servidor dedicado com o JAR reobfuscado (o ambiente de desenvolvimento esconde erro de nome SRG);
   - cliente com captura de tela, comparada com o canônico, quando houver algo visível;
   - ImmersivePetroleum compilando contra o JAR novo, quando uma classe que ele usa mudou.
7. **Atualizar o ledger.** Só vira `PRESENT` o que foi comparado valor a valor. O placar entra na descrição do PR.
8. **Entregar.** Um commit por família, PR por fase. O JAR de teste vai para o Gabriel, não para um release público.

## Paralelismo

Famílias da mesma fase podem ir em paralelo quando não tocam os mesmos arquivos centrais (`IEContent`, `ClientProxy`,
`CommonProxy`, `Lib`, `en_US.lang`). Quem integra resolve esses arquivos; as famílias entregam o trecho a inserir.
