# Kairos RPG

[English](README.md) | **Português**

[![CI](https://github.com/willclbsn/kairos-rpg/actions/workflows/ci.yml/badge.svg)](https://github.com/willclbsn/kairos-rpg/actions/workflows/ci.yml)

Um RPG de turnos jogado no terminal, feito com Java puro.

Ele nasceu como um exercício do meu curso de programação, escrito em Portugol: três ações por dia, cinco atividades e pontos de experiência sorteados. O Kairos RPG expande essa ideia para um jogo de verdade, com dias contados dentro do jogo, eventos, inimigos, ouro, itens e um chefão final esperando no último dia.

Tudo roda no terminal, de propósito.

## Situação

Em desenvolvimento, desde dezembro de 2026. A primeira etapa está pronta e dá para jogar do começo ao fim: em 15 dias, com três ações por dia, você treina, explora a floresta e cumpre missões para encarar a masmorra e o seu chefe. O [guia de classes](docs/classes.pt-BR.md) e o [bestiário](docs/bestiary.pt-BR.md) mostram o que já existe no jogo.

## Como rodar

Para só jogar, baixe o `kairos-rpg.jar` da [versão mais recente](https://github.com/willclbsn/kairos-rpg/releases/latest) e, num terminal aberto na pasta onde você o salvou, rode `java -jar kairos-rpg.jar`. É preciso ter o Java 21 ou mais recente, e o JRE basta.

Para compilar você mesmo, é preciso ter o JDK 21 ou mais recente. Não é preciso instalar o Maven: o projeto vem com o Maven Wrapper, que baixa a versão certa na primeira vez que roda. Na raiz do projeto:

```bash
./mvnw package
java -jar target/kairos-rpg.jar
```

No Windows, troque `./mvnw` por `.\mvnw.cmd`. O `package` compila o jogo, roda os testes e gera o jar em `target`. Se o seu terminal mostrar caracteres estranhos no lugar das cores, rode o jogo com `--no-color` ou defina a variável de ambiente `NO_COLOR`.

Toda vez que abre, o jogo pede para escolher entre português e inglês. O idioma do sistema vem primeiro na lista, ou o inglês, se o sistema estiver em outro idioma, e a escolha não é salva, então o jogo não grava nada no seu computador.

## Testes

```bash
./mvnw test
```

Os testes usam o JUnit e cobrem as regras do combate (turnos, dano, acerto, habilidades, itens, fuga, buffs, debuffs, condições e o comportamento dos inimigos), as regras da partida (dias, atividades e seus eventos, experiência, níveis, noites, a loja, o inventário e a masmorra), o conteúdo do jogo (classes, equipamentos, itens, inimigos e a masmorra), os textos nos dois idiomas e as telas. Nos testes, as rolagens de dados são fixas ou vêm de uma semente, então todo resultado se repete. O `package` também roda os testes e para se algum falhar. No GitHub, um workflow roda os testes a cada push na `main` e em cada pull request, e outro gera o jar e prepara uma release quando uma tag de versão é enviada.

## Simulação de combate

As regras do combate podem ser testadas sem jogar. Para cada classe, um jogador simulado, que usa habilidades e itens com uma estratégia simples, enfrenta centenas de vezes um conjunto de inimigos e mostra a taxa de vitória, a média de rodadas e, nas vitórias, a vida e a mana que sobram e os itens gastos. A simulação também percorre a primeira masmorra inteira, com três encontros e o chefe em sequência, levando vida, mana e itens de uma luta para a outra. Ela serve para balancear cada luta:

```bash
java -cp target/kairos-rpg.jar kairos.sim.Simulation --fights=1000 --seed=42
```

A mesma semente repete a mesma rodada de lutas; sem `--seed`, uma semente aleatória é escolhida e mostrada.

## Simulação de partidas

A simulação de partidas joga milhares de partidas inteiras de 15 dias, com as regras reais do jogo, e mostra quando o herói fica pronto e como vai a primeira masmorra. Ela compara três tipos de jogador, cada um esperando chegar a um nível antes de entrar na masmorra:

- atento: descansa quando a vida cai abaixo da metade, dorme na taverna quando está ferido, compra equipamento, poções e, no caso do Guerreiro, pedras do elemento a que o chefe é fraco, e luta como o jogador simulado da simulação de combate;
- afobado: toma os mesmos cuidados fora das lutas, mas nelas só usa o ataque ou a habilidade mais forte;
- descuidado: luta como o afobado, nunca descansa, não compra poções e dorme sempre no acampamento.

Para cada classe e tipo de jogador, ela mostra o dia em que o herói chega aos níveis que espera, as mortes antes da masmorra, a primeira visita à masmorra e como as partidas terminam. Foi assim que os números da primeira etapa foram balanceados:

```bash
java -cp target/kairos-rpg.jar kairos.sim.RunSimulation --runs=2000 --seed=42
```

Como na simulação de combate, sem `--seed` ela escolhe e mostra uma semente aleatória.

## Arena de teste

A arena roda uma luta avulsa no terminal, para testar o combate na mão. Você escolhe a classe, o nível, a faixa do equipamento, o inimigo e os itens que leva e luta turno a turno:

```bash
java -cp target/kairos-rpg.jar kairos.sim.Arena
```

Como a simulação, ela aceita `--seed`, e, como o jogo, `--no-color`. As simulações e a arena também usam o idioma do sistema, sem opção de troca.

## Estrutura do projeto

```
src/main/java/kairos
├── Main.java    ponto de montagem da aplicação
├── combat       ações, turnos e batalhas
├── content      classes, habilidades, itens, inimigos e masmorras, como dados
├── game         o herói, os dias, as atividades e os eventos, a loja, a masmorra e o Dice
├── i18n         Language e Messages
├── sim          simulações de combate e de partidas e arena de teste
└── ui           Terminal, Style, os menus e as telas da partida, da loja, do inventário, de subida de nível, da masmorra e de combate
```

Os textos do jogo, em português e inglês, ficam em `src/main/resources`, e os testes, em `src/test/java`, nos mesmos pacotes do código que testam. Os guias ficam em `docs`.

## Licença

[MIT](LICENSE)
