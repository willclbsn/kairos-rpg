# Kairos RPG

[English](README.md) | **Português**

Um RPG de turnos jogado no terminal, feito com Java puro.

Ele nasceu como um exercício do meu curso de programação, escrito em Portugol: três ações por dia, cinco atividades e pontos de experiência sorteados. O Kairos RPG expande essa ideia para um jogo de verdade, com dias contados dentro do jogo, eventos, inimigos, ouro, itens e um chefão final esperando no último dia.

Sem frameworks nem bibliotecas externas, de propósito.

## Situação

Em desenvolvimento, desde dezembro de 2026. O esqueleto do projeto e o núcleo do sistema de combate estão prontos, e a primeira etapa, uma base jogável, está sendo construída.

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

As regras do combate podem ser testadas sem jogar. A simulação roda centenas de lutas entre cada classe e um conjunto de inimigos e mostra a taxa de vitória, a média de rodadas e a vida que sobra, e é assim que os números são balanceados:

```bash
java -cp out:src kairos.sim.Simulation --fights=1000 --seed=42
```

No PowerShell do Windows, use `"out;src"` como class path. A mesma semente repete a mesma rodada de lutas; sem `--seed`, uma semente aleatória é escolhida e mostrada.

## Estrutura do projeto

```
src/kairos
├── Main.java    ponto de montagem da aplicação
├── combat       ataques, turnos e batalhas
├── content      classes, equipamentos e inimigos, como dados
├── game         Dice
├── i18n         Messages e os arquivos de idioma
├── sim          simulação de combate
└── ui           Terminal, Style e os menus
```

## Licença

[MIT](LICENSE)
