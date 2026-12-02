# ZTeam
Repository for CS.3354.R01 class project
Team members: Victoria Rossener Mesa
This project is a single-player adventure game developed in Java.

The player controls a party of four characters, explores a dungeon, and encounters groups of enemies. 
Battles use a turn-based system: the player chooses an action for each party member, and enemies perform their actions automatically during their turns.

The application is intended for players who enjoy party-based role-playing games. 
Project Phase 1 established the console interface, object-oriented character hierarchy, and main gameplay rules. 
Project Phase 2 adds a working Java Swing graphical interface that reuses and extends that back end through an MVC design.

Completed Phase 2 features include graphical exploration and combat screens, dungeon tiles and animated sprites, keyboard movement, roaming encounters, health/mana/defense displays, action and target controls, a battle log, two dungeon levels, and restart/exit dialogs.
The project's development phases are separate from the game's levels: Level 1 is the prison, and Level 2 is the Necromancer's chamber.

## Requirements
- JDK 26 or later.
- Java-compatible IDE.
- No external libraries are required.

### Player characters
Five playable character types are implemented. 
The default party contains Warrior, Archer, Mage, and Priest; 
the Lancer is available in the code but is not included in the default lineup.

- Warrior: uses a powerful melee special attack.
- Archer: performs a double shot.
- Lancer: uses a special attack that offsets part of the target's defense.
- Mage: spends mana to cast a damaging spell.
- Priest: spends mana to heal a living ally or themselves.

Characters have health, attack power, and defense. 
Characters that use mana also track their current and maximum mana.

The Phase 2 battle interface displays HP, MP, and DEF. 
Characters without mana display MP --. 
Defense is a fixed damage-reduction attribute; its gold bar does not represent a consumable shield. 
Defeated characters remain visible with a dimmed sprite and a KO indicator.

### Enemies
The project includes the following enemy types:
- Werebear
- Skeleton
- Skeleton Archer
- Orc
- Elite Orc
- Necromancer
  Skeleton Archer inherits from Skeleton, and Elite Orc inherits from Orc.

Ordinary encounters contain one to three randomly selected enemies from the five non-boss types.
Each group is generated when its dungeon level is loaded and remains associated with its moving encounter sprite.
The displayed sprite represents an actual member of that group.

The Necromancer appears as the boss in Level 2 and starts its battle alone. 
It can summon three skeletons with a successful special ability. 
Summoned enemies enter the turn order in the following round. 
The three-enemy limit applies to ordinary encounters; boss summons can exceed it.
The player must defeat the boss and all remaining summoned enemies to win.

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
- Each living character receives a turn.
- Party members act before enemies in each round.
- The player can attack, use a special ability, or pass.
- Enemy actions are selected automatically.
- Defeated characters are skipped.
- Battles finish when either side has no living characters.
- Invalid actions do not consume the player's turn.
- Successful abilities consume mana when applicable.
- The Phase 2 interface highlights the current character and selected target, updates character status, and records actions in a battle log.

### Map exploration
- The player moves through a tile-based dungeon rendered with the supplied tile asset.
- Walls and map boundaries block movement.
- Level 1 contains three connected rooms, including the starting cell, and two roaming encounters.
- Encounters move automatically within their assigned rooms. Combat starts when either the player or an encounter moves onto the other's tile.
- Encounter movement pauses during combat.
- Winning a battle removes that encounter from the map.
- Defeating both prison encounters unlocks progression through the lower exit to Level 2.
- Level 2 contains the stationary Necromancer boss encounter.
- Party health and mana carry over between encounters and dungeon levels.
- A new game creates a fresh party and resets the maps, encounters, health, and mana.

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

Close the game window to exit. 

### Map symbols

| Symbol | Meaning         |
|--------|-----------------|
| P      | Player position |
| .      | Walkable ground |
| #      | Wall            |
| M      | Enemy encounter |

## Battle controls

| Option        | Action                              |
|---------------|-------------------------------------|
| Action        | Select Attack or Special ability    |
| Target        | Select a valid target               |
| Confirm       | Perform the selected action         |
| Pass turn     | Skip the current character's action |
| Continue      | Leave a completed battle            |

For offensive actions, select a living enemy. The Priest's healing ability lists living party members, including the Priest. Enemy turns run automatically, and player action controls are disabled while enemies act.

After an ordinary victory, Continue returns to exploration. 
After final victory or party defeat, it opens the result dialog, where the player can choose New game or Exit.

## Demonstration instructions

Run `zteam.console.GuiApp`.

## Package organization

| Package                    | Responsibility                                                                                                              |
|----------------------------|-----------------------------------------------------------------------------------------------------------------------------|
| `zteam.characters`         | Shared `GameCharacter` attributes, character validation, damage, and healing behavior                                       |
| `zteam.characters.player`  | Playable Warrior, Archer, Lancer, Mage, and Priest classes and their special abilities                                      |
| `zteam.characters.enemies` | Enemy classes, specialized abilities, and Necromancer summoning                                                             |
| `zteam.game`               | `Party`, `Battle`, `Adventure`, and `AdventureFactory`: combat rules, encounter groups, and dungeon progression             |
| `zteam.world`              | `WorldMap`: terrain, player position, movement validation, and roaming encounter identifiers                                |
| `zteam.console`            | Project Phase 1 console startup, input, and output                                                                          |
| `zteam.gui`                | Project Phase 2 graphical application startup through `GuiApp`                                                              |
| `zteam.gui.assets`         | `ImageLoader` and `SpriteSheets`: classpath image loading and sprite-frame extraction                                       |
| `zteam.gui.view`           | `GameFrame`, `MapPanel`, `BossMapPanel`, and `BattlePanel`: Swing windows, map and battle rendering, controls, and dialogs  |
| `zteam.gui.controller`     | `ExplorationController` and `BattleController`: keyboard input, battle actions, timers, and screen transitions              |

## Known limitations and bugs
- The adventure currently contains two dungeon levels with predefined layouts and starting positions.
- The default party, character attributes, and turn order are fixed.
- Ordinary encounter groups are random, but their size is limited to three enemies.
- Each map encounter displays one representative sprite for its entire group.
- Defeated encounters do not respawn during the same adventure.
- Health and mana are not automatically restored after combat or when entering the boss level.
- There is no revival, resting, inventory, equipment, or leveling system.
- There is no save/load system; closing the application loses the current adventure.
- Character sprites currently use idle animations and the exploration player's walk animation; attack-specific combat animations are not implemented.