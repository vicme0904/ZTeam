# ZTeam
Repository for CS.3354.R01 class project
Team members: Victoria Rossener Mesa

This project is a single-player adventure game developed in Java.

The player controls a party of four characters, explores a map, and encounters groups of enemies. Battles use a turn-based system: the player chooses an action for each party member, and enemies perform their actions automatically during their turns.

The application is intended for players who enjoy party-based role-playing games. Phase 1 provides a console interface and focuses on object-oriented design and the main gameplay rules.

## Requirements

- JDK 26 or later.
- Java-compatible IDE.
- No external libraries are required.

### Player characters

The party contains five character types:

- Warrior: uses a powerful melee special attack
- Archer: performs a double shot
- Lancer: uses a special attack that offsets part of the target's defense
- Mage: spends mana to cast a damaging spell
- Priest: spends mana to heal a living ally or themselves

Characters have health, attack power, and defense. Characters that use mana also track their current and maximum mana.

### Enemies

The project includes the following enemy types:

- Werebear
- Skeleton
- Skeleton Archer
- Orc
- Elite Orc
- Necromancer

Skeleton Archer inherits from Skeleton, and Elite Orc inherits from Orc.
The Necromancer can summon three skeletons with its special ability. Summoned enemies enter the turn order in the following round.
The current map encounters use Skeleton, Orc, and Necromancer enemies.

### Turn-based combat

- Each living character receives a turn.
- Party members act before enemies in each round.
- The player can attack, use a special ability, or pass.
- Enemy actions are selected automatically.
- Defeated characters are skipped.
- Battles finish when either side has no living characters.
- Invalid actions do not consume the player's turn.
- Successful abilities consume mana when applicable.

### Map exploration

- The player can move through a tile-based map.
- Walls and map boundaries block movement.
- Monster markers trigger battles.
- Winning a battle removes that encounter from the map.
- Party health and mana carry over between encounters.
- The player can inspect party status during exploration.

### Input validation

The application checks invalid commands, menu selections, targets, and character attributes.

It also handles unavailable actions, such as using a spell without enough mana or attempting to heal a defeated character.

## Exploration controls

| Command | Action               |
|---------|----------------------|
| W       | Move up              |
| A       | Move left            |
| S       | Move down            |
| D       | Move right           |
| P       | Display party status |
| H       | Display help         |
| Q       | Exit the adventure   |

Press Enter after each command.

### Map symbols

| Symbol | Meaning         |
|--------|-----------------|
| P      | Player position |
| .      | Walkable ground |
| #      | Wall            |
| M      | Enemy encounter |

## Battle controls

| Option | Action                |
|--------|-----------------------|
| 1      | Normal attack         |
| 2      | Special ability       |
| 3      | Pass the current turn |
| 4      | Display battle status |
| 0      | Exit the adventure    |

When an action requires a target, select a character from the numbered target list. Enter `0` in that list to cancel the selection.

Exiting through the main battle menu closes the adventure. It does not provide a flee mechanic.

## Demonstration instructions

Run `zteam.console.GameApp`.

## Package organization

| Package                    | Responsibility                                 |
|----------------------------|------------------------------------------------|
| `zteam.characters`         | Shared character attributes and behavior       |
| `zteam.characters.player`  | Playable character classes                     |
| `zteam.characters.enemies` | Enemy classes and their abilities              |
| `zteam.game`               | Party, battle, and adventure rules             |
| `zteam.world`              | Map data, movement, and encounter tiles        |
| `zteam.console`            | Console input, output, and application startup |

Gameplay rules are separated from console interaction so they can be reused with a graphical interface.

## Known limitations and bugs

- The application currently uses a console interface.
- Movement requires pressing Enter after each command.
- The map, starting party, and encounter groups are predefined.
- Turn order is fixed, with party members acting before enemies.
- Enemy markers do not move or respawn.
- Health and mana are not automatically restored after battles.
- Defeated characters cannot be revived.
- There is no save/load system.
- Graphical assets and animations are not integrated.