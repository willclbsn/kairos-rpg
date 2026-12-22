# Kairos RPG

[English](README.md) | **Português**

[![CI](https://github.com/willclbsn/kairos-rpg/actions/workflows/ci.yml/badge.svg)](https://github.com/willclbsn/kairos-rpg/actions/workflows/ci.yml)

Um RPG de turnos jogado no terminal, feito com Java puro. Ele nasceu como um exercício em Portugol do meu curso de programação, com três ações por dia e pontos de experiência sorteados, e está virando um jogo de verdade, com dias contados, eventos, inimigos, ouro, itens e um chefão final no último dia.

A primeira etapa dá para jogar do começo ao fim: são 15 dias, com três ações cada, para se preparar para a masmorra e o seu chefe. O [guia de classes](docs/classes.pt-BR.md) e o [bestiário](docs/bestiary.pt-BR.md) mostram o que já existe no jogo.

## Como jogar

Baixe o `kairos-rpg.jar` da [versão mais recente](https://github.com/willclbsn/kairos-rpg/releases/latest) e rode num terminal aberto na mesma pasta. É preciso ter o Java 21 ou mais recente.

```bash
java -jar kairos-rpg.jar
```

O jogo pergunta o idioma, português ou inglês, toda vez que abre, e não grava nada no seu computador. Se o terminal mostrar caracteres estranhos no lugar das cores, acrescente `--no-color` ou defina `NO_COLOR`.

## Compilar e testar

É preciso ter o JDK 21 ou mais recente. O Maven vem com o projeto, pelo Maven Wrapper (no Windows, use `.\mvnw.cmd`):

```bash
./mvnw package
java -jar target/kairos-rpg.jar
```

O `package` compila o jogo, roda os testes e gera o jar, e o `./mvnw test` roda só os testes. Eles usam o JUnit, com rolagens fixas ou com semente, então todo resultado se repete, e o GitHub Actions roda os testes a cada push na `main` e em cada pull request.

## Ferramentas de balanceamento

Os números da primeira etapa foram balanceados com três ferramentas que vêm no jar:

```bash
java -cp target/kairos-rpg.jar kairos.sim.Simulation --fights=1000 --seed=42
java -cp target/kairos-rpg.jar kairos.sim.RunSimulation --runs=2000 --seed=42
java -cp target/kairos-rpg.jar kairos.sim.Arena
```

A `Simulation` faz um jogador simulado enfrentar cada luta muitas vezes, inclusive a primeira masmorra inteira, e mostra a taxa de vitória. A `RunSimulation` joga milhares de partidas completas com jogadores atentos, afobados e descuidados. A `Arena` monta uma luta para você jogar na mão. As três aceitam `--seed` para repetir uma rodada.

## Estrutura do projeto

```
src/main/java/kairos
├── Main.java    ponto de montagem da aplicação
├── combat       ações, turnos e batalhas
├── content      classes, habilidades, itens, inimigos e masmorras, como dados
├── game         o herói, os dias, as atividades, os eventos, a loja e a masmorra
├── i18n         idiomas e textos
├── sim          simulações e arena de teste
└── ui           terminal, menus e telas
```

Os textos ficam em `src/main/resources`, os testes em `src/test/java` e os guias em `docs`.

## Licença

[MIT](LICENSE)
