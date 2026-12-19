# Kairos RPG

[English](README.md) | **Português**

Um RPG de turnos jogado no terminal, feito com Java puro.

Ele nasceu como um exercício do meu curso de programação, escrito em Portugol: três ações por dia, cinco atividades e pontos de experiência sorteados. O Kairos RPG expande essa ideia para um jogo de verdade, com dias contados dentro do jogo, eventos, inimigos, ouro, itens e um chefão final esperando no último dia.

Tudo roda no terminal, de propósito.

## Situação

Em desenvolvimento, desde dezembro de 2026. A maior parte do sistema de combate, com ataques, habilidades, itens, fuga, buffs, debuffs e condições como veneno e sono, está pronta, e as lutas podem ser jogadas numa arena de teste. Um novo jogo já corre dia a dia: você escolhe a classe, gasta três ações por dia na vila, no campo de treino, na taverna, na floresta e na guilda, luta com o que encontrar, ganha experiência, ouro e níveis e escolhe onde passar a noite. Sem gastar ações, dá para comprar e vender na loja da vila, que repõe o estoque todo dia, tomar poções entre as lutas e trocar de arma e de armadura. Alguns inimigos deixam armas, que vão para o inventário e podem ser vendidas. A masmorra ocupa o dia inteiro: são três lutas seguidas, com chance de um baú depois de cada uma, e então o chefe, a menos que você saia antes. Os boatos da vila e as investigações da guilda deixam anotações no inventário, que dão a entender o ponto fraco do chefe sem dizê-lo. A partida dura 15 dias: no último, você desce à masmorra com o que tiver, sem poder sair. Se o herói cair, a partida acaba, e vencer o chefe dá a vitória. Isso fecha a primeira etapa, uma base do jogo que já dá para jogar do começo ao fim, com os números balanceados por uma simulação de partidas inteiras.

## Como rodar

Requer o JDK 21 ou mais recente. Não é preciso instalar o Maven: o projeto vem com o Maven Wrapper, que baixa a versão certa na primeira vez que roda. Na raiz do projeto:

```bash
./mvnw package
java -jar target/kairos-rpg.jar
```

No Windows, troque `./mvnw` por `.\mvnw.cmd`. O `package` compila o jogo, roda os testes e gera o jar em `target`. Se o seu terminal mostrar caracteres estranhos no lugar das cores, rode o jogo com `--no-color` ou defina a variável de ambiente `NO_COLOR`.

## Testes

```bash
./mvnw test
```

Os testes usam o JUnit e cobrem as regras do combate (turnos, dano, acerto, habilidades, itens, fuga, buffs, debuffs, condições e o comportamento dos inimigos), as regras da partida (dias, atividades e seus eventos, experiência, níveis, noites, a loja, o inventário e a masmorra), o conteúdo do jogo (classes, equipamentos, itens, inimigos e a masmorra) e as telas. Nos testes, as rolagens de dados são fixas ou vêm de uma semente, então todo resultado se repete. O `package` também roda os testes e para se algum falhar.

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

Como a simulação, ela aceita `--seed`, e, como o jogo, `--no-color`.

## Estrutura do projeto

```
src/main/java/kairos
├── Main.java    ponto de montagem da aplicação
├── combat       ações, turnos e batalhas
├── content      classes, habilidades, itens, inimigos e masmorras, como dados
├── game         o herói, os dias, as atividades e os eventos, a loja, a masmorra e o Dice
├── i18n         Messages
├── sim          simulações de combate e de partidas e arena de teste
└── ui           Terminal, Style, os menus e as telas da partida, da loja, do inventário, de subida de nível, da masmorra e de combate
```

Os textos do jogo ficam em `src/main/resources`, e os testes, em `src/test/java`, nos mesmos pacotes do código que testam.

## Licença

[MIT](LICENSE)
