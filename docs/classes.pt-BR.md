# Guia de classes

[English](classes.md) | **Português**

Na primeira etapa, a escolha é entre duas classes. O Guerreiro aguenta pancada e luta com técnicas pagas em TP. O Mago é frágil, mas derruba os inimigos acertando as fraquezas com magias de elemento. O Assassino e o Bruxo aparecem no menu como em breve e chegam numa próxima etapa. Aqui estão os números de cada classe e o que cada habilidade faz; as fraquezas de cada inimigo estão no [bestiário](bestiary.pt-BR.md).

## O básico

Os dois começam com a arma Ruim do seu tipo, a Armadura Ruim, 50 de ouro e duas Poções de Vida Pequenas.

| Atributo | Para que serve |
|---|---|
| Força (FOR) | Dano físico. |
| Magia (MAG) | Dano mágico e mana máxima. |
| Vitalidade (VIT) | Defesa e vida máxima. |
| Agilidade (AGI) | Iniciativa, acerto, esquiva e fuga. |
| Sorte (SOR) | Chance de crítico e de aplicar ou resistir a condições. |

A vida máxima é 20 + 10 × nível + 5 × VIT, e a mana máxima, 8 + 2 × nível + 4 × MAG. O XP para passar ao próximo nível é 30 + 20 × o nível atual: 50 para chegar ao nível 2, 70 para o 3, 90 para o 4 e 110 para o 5. Cada nível dá 3 pontos de atributo, que você distribui à mão ou aplica no modelo da classe. Numa partida de 15 dias, o normal é chegar ao nível 5, às vezes ao 6.

No combate, acertar a fraqueza de um inimigo multiplica o dano por 1,5 e dá uma ação extra no turno. O crítico, que só sai em golpes físicos, faz o mesmo. O ataque básico tem poder 10, e cada nível de buff ou de debuff de ataque ou de defesa muda o dano em 25%, por 3 rodadas.

<br>
<picture>
  <source media="(prefers-color-scheme: dark)" srcset="img/warrior-dark.svg">
  <img src="img/warrior-light.svg" alt="Guerreiro" width="120">
</picture>

## Guerreiro

Físico, resistente e de dano médio, com técnicas defensivas. Pelo modelo da classe, ganha 20 de vida e 2 de defesa a cada nível.

As técnicas gastam pontos de técnica (TP). O TP começa zerado em cada luta, sobe 15 a cada ataque básico e 10 a cada golpe recebido, até 100, e zera quando a luta acaba.

| Nível | FOR | VIT | Vida |
|---|---|---|---|
| 1 | 6 | 8 | 70 |
| 2 | 7 | 10 | 90 |
| 3 | 8 | 12 | 110 |
| 4 | 9 | 14 | 130 |
| 5 | 10 | 16 | 150 |
| 6 | 11 | 18 | 170 |
| 7 | 12 | 20 | 190 |
| 8 | 13 | 22 | 210 |

Valores com o modelo da classe, que dá +1 de FOR e +2 de VIT por nível. MAG 2, AGI 4 e SOR 4 não mudam.

### Habilidades

| Nível | Habilidade | Efeito | Custo |
|---|---|---|---|
| 1 | Habilidade 1 | Golpe com a espada, poder 25. | 40 TP |
| 1 | Habilidade 2 | Reduz pela metade o dano recebido até o próximo turno. | 30 TP |
| 3 | Habilidade 3 | Aumenta o próprio ataque em dois níveis. | 30 TP |
| 5 | Habilidade 4 | Até o próximo turno, revida cada golpe físico recebido com um golpe de poder 20, que não gera TP. | 40 TP |
| 8 | Habilidade 5 | Golpe em todos os inimigos, poder 12. | 60 TP |

<br>
<picture>
  <source media="(prefers-color-scheme: dark)" srcset="img/mage-dark.svg">
  <img src="img/mage-light.svg" alt="Mago" width="120">
</picture>

## Mago

Dano elemental e magias em área; explora fraquezas. Pelo modelo da classe, ganha 15 de vida e 1 de defesa a cada nível.

As magias gastam mana, que começa cheia e só volta descansando, dormindo ou com poções. O acampamento devolve só 10% dela.

| Nível | MAG | VIT | Vida | Mana |
|---|---|---|---|---|
| 1 | 9 | 4 | 50 | 46 |
| 2 | 11 | 5 | 65 | 56 |
| 3 | 13 | 6 | 80 | 66 |
| 4 | 15 | 7 | 95 | 76 |
| 5 | 17 | 8 | 110 | 86 |
| 6 | 19 | 9 | 125 | 96 |
| 7 | 21 | 10 | 140 | 106 |
| 8 | 23 | 11 | 155 | 116 |

Valores com o modelo da classe, que dá +2 de MAG e +1 de VIT por nível. FOR 2, AGI 5 e SOR 4 não mudam.

### Habilidades

| Nível | Habilidade | Efeito | Custo |
|---|---|---|---|
| 1 | Habilidade 1 | Fogo em um alvo, poder 14. | 4 mana |
| 1 | Habilidade 2 | Gelo em um alvo, poder 14. | 4 mana |
| 2 | Habilidade 3 | Raio em um alvo, poder 14. | 4 mana |
| 2 | Habilidade 4 | Vento em um alvo, poder 14. | 4 mana |
| 3 | Habilidade 5 | Multiplica por 2,5 o dano da próxima magia de dano. Não acumula. | 6 mana |
| 4 | Habilidade 6 | Fogo em todos os inimigos, poder 10. | 10 mana |
| 4 | Habilidade 7 | Gelo em todos os inimigos, poder 10. | 10 mana |
| 5 | Habilidade 8 | Aumenta a própria defesa em dois níveis. | 8 mana |
| 7 | Habilidade 9 | Raio em todos os inimigos, poder 10. | 10 mana |
| 7 | Habilidade 10 | Vento em todos os inimigos, poder 10. | 10 mana |

## Equipamento

| Faixa | Espada (Guerreiro) | Cajado (Mago) | Armadura | Preço da arma | Preço da armadura |
|---|---|---|---|---|---|
| Ruim | +3 de ataque | +1 de magia | +2 de defesa | 30 | 20 |
| Média | +6 de ataque | +3 de magia | +5 de defesa | 90 | 80 |
| Boa | +10 de ataque | +6 de magia | +9 de defesa | 220 | 200 |

A loja da vila vende as três faixas, mas a Boa só a partir do nível 5. Todo cajado também soma 1 ao ataque físico. Na primeira etapa, cada classe só equipa a arma do seu tipo, e as armas que os inimigos deixam servem para vender, pela metade do preço.
