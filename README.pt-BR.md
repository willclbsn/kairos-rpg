# Kairos RPG

[English](README.md) | **Português**

Um RPG de turnos jogado no terminal, feito com Java puro.

Ele nasceu como um exercício do meu curso de programação, escrito em Portugol: três ações por dia, cinco atividades e pontos de experiência sorteados. O Kairos RPG expande essa ideia para um jogo de verdade, com dias contados dentro do jogo, eventos, inimigos, ouro, itens e um chefão final esperando no último dia.

Sem frameworks nem bibliotecas externas, de propósito.

## Situação

Em desenvolvimento, desde dezembro de 2026. O esqueleto do projeto e a maior parte do sistema de combate, com ataques, habilidades, itens e fuga, estão prontos, e as lutas já podem ser jogadas numa arena de teste. A primeira etapa, uma base jogável, está sendo construída.

## Como rodar

Requer o JDK 21 ou mais recente. Na raiz do projeto:

```bash
javac -d out $(find src -name "*.java")
java -cp out:src kairos.Main
```

No PowerShell do Windows:

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;src" kairos.Main
```

Os textos do jogo ficam em `src`, por isso a pasta entra no class path. Se o seu terminal mostrar caracteres estranhos no lugar das cores, rode o jogo com `--no-color` ou defina a variável de ambiente `NO_COLOR`.

## Simulação de combate

As regras do combate podem ser testadas sem jogar. Para cada classe, um jogador simulado, que usa habilidades e itens com uma estratégia simples, enfrenta centenas de vezes um conjunto de inimigos e mostra a taxa de vitória, a média de rodadas e, nas vitórias, a vida e a mana que sobram e os itens gastos. A simulação também percorre a primeira masmorra inteira, com três encontros e o chefe em sequência, levando vida, mana e itens de uma luta para a outra. É assim que os números são balanceados:

```bash
java -cp out:src kairos.sim.Simulation --fights=1000 --seed=42
```

No PowerShell do Windows, use `"out;src"` como class path. A mesma semente repete a mesma rodada de lutas; sem `--seed`, uma semente aleatória é escolhida e mostrada.

## Arena de teste

A arena roda uma luta avulsa no terminal, para testar o combate na mão. Você escolhe a classe, o nível, a faixa do equipamento, o inimigo e os itens que leva e luta turno a turno:

```bash
java -cp out:src kairos.sim.Arena
```

No PowerShell do Windows, use `"out;src"` como class path. Como a simulação, ela aceita `--seed`, e, como o jogo, `--no-color`.

## Estrutura do projeto

```
src/kairos
├── Main.java    ponto de montagem da aplicação
├── combat       ações, turnos e batalhas
├── content      classes, habilidades, itens, inimigos e masmorras, como dados
├── game         Dice
├── i18n         Messages e os arquivos de idioma
├── sim          simulação de combate e arena de teste
└── ui           Terminal, Style, os menus e a tela de combate
```

## Licença

[MIT](LICENSE)
