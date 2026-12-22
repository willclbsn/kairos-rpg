# Bestiary

**English** | [Português](bestiary.pt-BR.md)

Every enemy in the first stage, from the Forest of the Hesperides to the depths of Geryon's Crypt: health, attributes, attacks, weaknesses and what each one leaves behind when it falls. To see what each class has to face them with, check the [class guide](classes.md).

## How to read the entries

- Attributes in the order STR/MAG/VIT/AGI/LCK. Enemies use no equipment: their attack comes from STR, or from MAG for spells, and their defense comes from VIT.
- Power shows how strong each blow is. For comparison, the hero's basic attack has power 10.
- Weak: damage × 1.5 and an extra action for whoever hit it. Resistant: damage × 0.5. Immune: no damage, and the turn ends.
- Pack: a group of 2 or 3, with the same chance. The pack shares a single turn and gets 10% more attack and accuracy for each living member beyond the first.
- Enemies use a skill in 30% of their actions, and bosses in 50%. Otherwise, or when the skill would have no effect, they attack.
- Buffs and debuffs move one level at a time and last 3 rounds. Each level of attack or defense is worth 25% of the damage, and each level of agility 10% of accuracy, evasion and escaping.
- Experience and gold are per enemy defeated. In the first stage, leather, herbs and ore turn into gold on the spot, at their sale value: 6, 4 and 10.
- Weapons left by enemies go to the inventory. In the first stage, no class equips daggers or spears, so they are for selling, at half price: 45 gold for the iron ones.

## Forest of the Hesperides

For levels 1 to 4. Each forest exploration takes 2 actions and draws two events, each with a 55% chance of an encounter, and the hunts of the Guild Mission also bring enemies from here. Who shows up: Wolf (35%), Boar (25%), Fungus (25%) or Bandit (15%).

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="img/wolf-dark.svg">
  <img src="img/wolf-light.svg" alt="Wolf" width="120">
</picture>

### Wolf

Fast and never alone. A pack of two or three wolves gets more dangerous with every living member.

| Health | Attributes | Affinities | Attacks | Reward |
|---|---|---|---|---|
| 18 | 5/1/3/7/3 | Weak: fire. | Attack (power 14). Comes in packs. | 12 XP and 5 gold; leather 30%. |

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="img/boar-dark.svg">
  <img src="img/boar-light.svg" alt="Boar" width="120">
</picture>

### Boar

Slow, but its Charge, at power 22, is the strongest blow in the forest.

| Health | Attributes | Affinities | Attacks | Reward |
|---|---|---|---|---|
| 32 | 7/1/6/3/2 | Weak: ice. | Attack (power 14). Charge: power 22 blow. | 18 XP and 8 gold; leather 40%. |

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="img/fungus-dark.svg">
  <img src="img/fungus-light.svg" alt="Fungus" width="120">
</picture>

### Fungus

Hits weakly, but poisons. Poison takes 10% of maximum health at the end of every round, for 3 rounds, and it can kill.

| Health | Attributes | Affinities | Attacks | Reward |
|---|---|---|---|---|
| 22 | 4/5/4/2/4 | Weak: fire. Immune to poison. | Attack (power 11). Spores: 40% chance of poison. | 14 XP and 4 gold; herb 35%. |

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="img/bandit-dark.svg">
  <img src="img/bandit-light.svg" alt="Bandit" width="120">
</picture>

### Bandit

Quick and sly: it lowers your agility and, if you run away, it takes 15 gold.

| Health | Attributes | Affinities | Attacks | Reward |
|---|---|---|---|---|
| 30 | 7/2/4/6/6 | Weak: lightning. | Attack (power 14). Trip: lowers your agility by one level. | 20 XP and 15 gold; Iron Dagger 5%. |

## Geryon's Crypt

Recommended level: 4. The dungeon takes the whole day and only opens at its start. There are three encounters and, after them, the boss. After each encounter won, there is a 30% chance of a chest: half the time it holds 20 to 40 gold; the other half, a Medium Health Potion, a Remedy or a Small Stone of a random element, which turns into gold if the bag already holds two of the same kind.

Between encounters, you can use the inventory or leave, which ends the day, and running away from an encounter does the same. On day 15, the last one, the game takes you straight here, with no way out. The encounters are with the Skeleton (40%), the Goblin (35%) or the Specter (25%).

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="img/skeleton-dark.svg">
  <img src="img/skeleton-light.svg" alt="Skeleton" width="120">
</picture>

### Skeleton

Takes a lot of punishment, hits hard and can't be put to sleep or poisoned.

| Health | Attributes | Affinities | Attacks | Reward |
|---|---|---|---|---|
| 45 | 11/1/8/4/2 | Weak: fire. Resists: ice. Immune to poison and sleep. | Attack (power 14). | 22 XP and 6 gold; ore 25%. |

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="img/goblin-dark.svg">
  <img src="img/goblin-light.svg" alt="Goblin" width="120">
</picture>

### Goblin

Comes in packs, like the wolves, but each goblin is tougher and hits harder.

| Health | Attributes | Affinities | Attacks | Reward |
|---|---|---|---|---|
| 30 | 8/2/5/6/5 | Weak: ice. | Attack (power 12). Comes in packs. | 14 XP and 7 gold; Iron Spear 5%. |

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="img/specter-dark.svg">
  <img src="img/specter-light.svg" alt="Specter" width="120">
</picture>

### Specter

Resists physical blows, attacks with ice and can put you to sleep. While asleep, you lose your actions until you take damage or 2 rounds go by, and every blow against you hits.

| Health | Attributes | Affinities | Attacks | Reward |
|---|---|---|---|---|
| 38 | 2/11/4/7/5 | Weak: fire, lightning. Resists: physical. | Attack (power 6). Chilling Touch: ice, power 16. Lullaby: 30% chance of sleep. | 24 XP and 5 gold. |

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="img/boss-dark.svg">
  <img src="img/boss-light.svg" alt="Orthros" width="120">
</picture>

### Orthros

The great challenge of the first stage. It acts twice per round, hits hard, lowers your attack and boosts its own defense. You can't run away from it, and beating it ends the game in victory.

| Health | Attributes | Affinities | Attacks | Reward |
|---|---|---|---|---|
| 160 | 13/6/4/5/5 | Weak: lightning. Immune to sleep. | Attack (power 24). Twin Growl: lowers your attack by one level. Vigil: raises its own defense by one level. Two actions per round. | 150 XP and 80 gold. |

The notes you gather from the village rumors and the guild investigations point to lightning.
