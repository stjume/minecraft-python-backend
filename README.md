# Minecraft Python Backend

A simple minecraft plugin for sending commands to a server.

`The plugin was developed with spigot version 1.21.5` [download](https://getbukkit.org/download/spigot).

You can download all released versions of this plugin (incl. built `.jar`) in our [releases](https://github.com/stjume/minecraft-python-backend/releases).

We maintain a compatible [python frontend library](https://github.com/stjume/minecraft-python) available in english and german.

(You need to ensure that major and minor tag of plugin and library release must match! e.g. both must be `v1.1.x`)


## Creating the Server
Note.: We describe the process for Windows, because it's the platform we use.
The linked instructions also cover MacOS and Linux.

Follow these [instructions](https://www.spigotmc.org/wiki/spigot-installation/#windows).
Basically.:
- Create an arbitrary folder
  - Create a new file (`.txt` is the simplest)
  - Put the three lines below (`java -X ...`) in it.
  - Rename the file to `start.bat` (accept the window's warning, we want the file to be executable).
  - Put the downloaded server-jar in the folder, next to the bat
  - Create a new folder inside your current folder, name it `plugins`
  - Put the plugin-jar, you downloaded or built in it
  - You can now start the server by double clicking the `start.bat`
  
 ```
 @echo off
java -Xms#G -Xmx#G -XX:+UseG1GC -jar spigot-1.21.5.jar nogui
pause
```
(You may need to exchange the version number of the `spigot.jar` in the pasted text with the version downloaded. 
Make sure that the downloaded version matches the version we state at the beginning of this readme).

## Usage

- This is a plugin intended to be used with a spigot server, just put the jar into the plugin folder.
- Then you can connect to the plugin via tcp on port `25595`.
- Send each command as a message over tcp, the message has to end with a newline.
- Each command is a commandname followed by a number of arguments. For explanation of the argument types see: [Arguments](#argument-types)

### Building from Source

This project can be built using maven.
There are two build targets, one per supported Minecraft generation.

For Minecraft 1.21.x (default), just run the mvn command in the directory and it will build `target/stminecraft-*-mc1.21.jar`:

```bash
mvn clean package
```

For Minecraft 26.x, select the `mc26` profile, which builds `target/stminecraft-*-mc26.jar`:

```bash
mvn clean package -Pmc26
```
_Note_: Version 26.x is experimental only.

The 1.21.x target needs a Java 21 JDK, the 26.x target needs a Java 25 JDK.

## Protocol Glossary

### General Notes

- The symbols around arguments: `<>` `??` `!!` indicate the type of the argument. [Type](#argument-types)
- A detailed explanation of each command can be found further down [Details](#protocol-details).
- Commands that act on a single player take a player argument `<player:Player>`, which identifies the player either by index or by name. See [Player Arguments](#player-arguments).
- We use the symbol `𝇉` as the seperator between arguments
- We use the symbol `𝇊` as the second-level seperator inside a single argument (e.g. in `name𝇊Player1`)

#### Dimensions

- Currently the following dimensions are available
  - `world`: the normal overworld
  - `world_nether`: The Nether
  - `world_the_end`: The End

### Player

- `getPlayer𝇉<player:Player>` gets information about a player. [Details](#command-getplayer)
- `getPlayerByName𝇉<name:String>` gets information about a player by name [Details](#command-getplayerbyname)
- `getAllPlayers` gets the names of all online players [Details](#command-getallplayers)
- `setPlayerPos𝇉<player:Player>𝇉<x:int>𝇉<y:int>𝇉<z:int>𝇉<dimension>𝇉?rotation:int?` Set the player position [Details](#command-setplayerpos)
- `setPlayerStat𝇉<type:string>𝇉<player:Player>𝇉<value:double>` Set a player stat [Details](#command-setplayerstat)
- `setPlayerVelocity𝇉<type:String>𝇉<player:Player>𝇉<value:double>𝇉?x:double?𝇉?y:double?𝇉?z:double?𝇉!add!` Give a player an impulse [Details](#command-setplayervelocity)
- `showTitle𝇉<player:Player|int>𝇉<title:String>𝇉<subtitle:String>𝇉<fadeIn:int>𝇉<stay:int>𝇉<fadeOut:int>` Show a Title to players [Details](#command-showtitle)

#### Inventory

- `addInv𝇉<player:Player>𝇉<materialId:String>𝇉<amount:int>𝇉?name:String?𝇉?slot:int?𝇉!unbreakable!` Add an Item to the Inventory [Details](#command-addinv)
- `getInv𝇉<player:Player>` Returns the inventory of a player [Details](#command-getinv)

## Block

- `setBlock𝇉<x:int>𝇉<y:int>𝇉<z:int>𝇉<dimension:String>𝇉<blockid:String>` Set a block at a location [Deailts](#command-setblock)
- `getBlock𝇉<x:int>𝇉<y:int>𝇉<z:int𝇉<dimension:String>` gets information about a block [Details](#command-getblock)

## Chat

- `postChat𝇉<message:string>` posts a message to chat [Details](#command-postchat)
- `chatCommand𝇉<command:String>` Runs chat command in console [Details](#command-chatcommand)
- `pollChat` [Details](#command-pollchat)

### Entity

- `spawnEntity𝇉<x:int>𝇉<y:int>𝇉<z:int>𝇉<dimension:String𝇉<entityid:String>` [Details](#command-spawnentity)
- `editEntity𝇉<target:String>𝇉?name:String?𝇉?position:x;y;z;dimension?𝇉?ai:boolean?` [Details](#command-editentity)
- `getEntity𝇉<target:String>` [Details](#command-getentity)

### Boss Bar

- `spawnBossBar𝇉<name>𝇉<text>` [Details](#command-spawnbossbar)
- `editBossBar𝇉<command:string>𝇉<name:string𝇉?text:string?𝇉?color:string?𝇉?value:float?` [Details](#command-editbossbar)
- `deleteBossBar𝇉<name:string>` [Details](#command-deletebossbar)

### Misc

- `batch ;|;<command:String>;|;<command:String>` Runs all commands in a batch, the `;|;` acts as the seperator. Please make sure there are no spaces around the seperator except before the first one. [Details](#command-batch)

## Argument Types

### Positional Arguments

Positional arguments are always the first arguments in argument list. They are marked as `<arg>`. They only consist of the value.

### Optional Arguments

Optional arguments are arguments that are strictly necessary but offer additional options.
They always have the form `<argument>:<value>` where `<argument>` is the name of the argument defined by the command and `<value>` is the value.
Optional arguments are marked as `?arg?`

Important usage guides for optional arguments are:

- There **must not** be a space anywhere in this configuration. If the value needs to contain a space please replace it with the sequence `|&s&|`, this will be interpreted as a space
- They must come **after** any positional arguments

### Flags

Flags are arguments that toggle an effect, the send command just needs to containe the name of the flag. They are marked by `!flag!`.

- They too must come **after** any positional arguments

### Player Arguments

Commands that act on a player take a positional player argument, marked as `<player:Player>`. It identifies an online player in one of the following forms:

| Form | Example | Meaning |
|---|---|---|
| `<index>` | `0` | The online player with this index |
| `index𝇊<index>` | `index𝇊0` | The same as above, written explicitly |
| `name𝇊<name>` | `name𝇊Player1` | The online player with exactly this name (case sensitive) |

- Note that `𝇊` is the second-level seperator, **not** the argument seperator `𝇉`.
- The index is based on the order in which the players joined. It changes when players disconnect and rejoin, so use the `name𝇊` form to address a specific player reliably.
- If no online player matches (index out of range, unknown name, or an unknown prefix other than `index` / `name`), the command is rejected as invalid and the server sends **no response**, even for commands that normally return something, such as `getPlayer` or `getInv`.

### General notes

- Optional arguments and flags can be in an arbitrary order

## Protocol Details

- In each example the first line is the command you sent, the second line is a possible return. An empty return indicates that the server send nothing back.

### Command: getPlayer

- `getPlayer𝇉<player:Player>` gets information about a player

#### Args

- `player` the online player, by index or name (see [Player Arguments](#player-arguments))

#### Returns

- `<index:int> <name:String> <x:int> <y:int> <z:int> <dimension:String> <rotation:int> <looking_at_block:String> <sneak:boolean> <max_health:double> <health:double> <food_level:double> <saturation: double> <xp_level:int> <xp_progress:double>`
  - `<index>` the index of the player
  - `<name>` the name of the player
  - `<x>, <y>, <z>` `<dimension>` The tile position of the player (see [dimensions](#dimensions))
  - `<world>` The current world of the player
  - `<rotation>` The minecraft rotation of the player.
  - `<looking_at_block>` The block type the player is looking at
  - `<sneak>` depending of wether or not the player is sneaking `true` or `false`
  - `<max_healt>` the max health the player can have
  - `<health>` the current health of the player usually between 0 and 20
  - `<food_level>` the current food level of the player always between 0 and 20
  - `<saturation>` The players saturation level
  - `<xp_level>` The level number of the player
  - `<xp_progress>` The current progress of the player along the progress bar, will be between 0 and 1
  - `<held_item>` The currently held item as `<index>:<item-type>;<item-display-name>:<amount>`

#### Notes

- If the player is not looking at anything the `looking_at_block` will be AIR
- The rotation will be between -180 and 180
- The returned `<index>` is the player's current index, also when the player was addressed by name
- If no player matches, nothing is returned (see [Player Arguments](#player-arguments))

#### Example

```bash
getPlayer𝇉0
0𝇉Player1𝇉-6.046𝇉64.000𝇉-5.352𝇉world𝇉101𝇉GRASS_BLOCK𝇉false𝇉10.000𝇉10.000𝇉20.000𝇉5.000𝇉0.000𝇉0.000𝇉1:WHEAT_SEEDS;:1
```

```bash
getPlayer𝇉name𝇊Player1
0𝇉Player1𝇉-6.046𝇉64.000𝇉-5.352𝇉world𝇉101𝇉GRASS_BLOCK𝇉false𝇉10.000𝇉10.000𝇉20.000𝇉5.000𝇉0.000𝇉0.000𝇉1:WHEAT_SEEDS;:1
```

### Command: GetPlayerByName

- `getPlayerByName𝇉<name:String>` gets information about a player by name

#### Args

- `name` the name of the player

#### Returns 

- If the player does **not** exist: "error player_not_found"
- If the player exists see [GetPlayer](#command-getplayer)


#### Example

```bash
getPlayerByName𝇉Player1
error player_not_found
```

### Command: getAllPlayers

- `getAllPlayers` gets all Players names ordered by their index

#### Returns

- All player names ordered by index seperated by the seperator.

#### Example

```bash
getAllPlayers
Player1𝇉Player2𝇉Player3
```

### Command: setPlayerStat

- `setPlayerStat𝇉<type:string>𝇉<player:Player>𝇉<value:double>`

#### Args

- `type` one of `MAX_HEALTH`, `HEALTH`, `FOOD_LEVEL`, `SATURATION`, `XP_LEVEL`, `XP_PROGRESS`
- `player` the online player, by index or name (see [Player Arguments](#player-arguments))
- `value`: the value the respective stat should be set to

### Example

```bash
setPlayerStat𝇉MAX_HEALTH𝇉0𝇉10

```

```bash
setPlayerStat𝇉HEALTH𝇉name𝇊Player1𝇉20

```

### Command: setPlayerVelocity

- `setPlayerVelocity𝇉<type:String>𝇉<player:Player>𝇉<value:double>𝇉?x:double?𝇉?y:double?𝇉?z:double?𝇉!add!`

#### Args

- `type` one of `UP`, `DOWN`, `BACK`,`LOOKING`, `VECTOR`
  - `UP` is an impulse straight up
  - `Down` is an impulse straight down
  - `BACK` is an impulse away from the players looking direction
  - `LOOKING` is an impulse in the direction the player is looking
- `player` the online player, by index or name (see [Player Arguments](#player-arguments))
- `value` the strength of the impulse. The stength of a normal player jump is 0.5
- `x,y,z` the position in case the `type=VECTOR`
- `add` this flags controls whether the velocity is set or added, if the flag is set the new velocity is added onto the current velocity

#### Example

```bash
setPlayerVelocity𝇉UP𝇉0𝇉1

```

### Command: showTitle

- `showTitle𝇉<player:Player|int>𝇉<title:String>𝇉<subtitle:String>𝇉<fadeIn:int>𝇉<stay:int>𝇉<fadeOut:int>`

#### Args

- `player` the online player, by index or name (see [Player Arguments](#player-arguments)). Alternatively a negative number (e.g. `-1`), in which case the title is shown to all players
- `title` The title to show
- `subtitle` The subtitle to show
- `fadeIn` The time it takes for the title to fade in, in ticks
- `stay` The time it takes for the title to stay, in ticks
- `fadeOut` The time it takes for the title to fade out, in ticks

#### Example

```bash
showTitle𝇉-1𝇉Das ist ein Title𝇉Mit einem subtitle𝇉200𝇉200𝇉200

```

```bash
showTitle𝇉name𝇊Player1𝇉Hallo𝇉Nur fuer dich𝇉20𝇉60𝇉20

```

### Command: addInv

- `addInv𝇉<player:Player>𝇉<materialId:String>𝇉<amount:int>𝇉?name:String?𝇉?slot:int?𝇉!unbreakable!`

#### Args

- `<player>` the online player, by index or name (see [Player Arguments](#player-arguments))
- `<materialId>` the material
- `<amount>` The amount that should be added
- `?name?` the custom name of the stack in the inventory
- `?slot?` The slot in which the item should be added
- `!unbreakable!` Controls wether or not the item is unbreakable or not

#### Example

```bash
addInv𝇉0𝇉wooden_pickaxe𝇉1𝇉unbreakable𝇉name:Adrians Pickaxe𝇉slot:2

```

### Command: getInv

- `getInv𝇉<player:Player>` Returns the inventory of a player

#### Args

- `<player>` the online player to query, by index or name (see [Player Arguments](#player-arguments))

#### Returns

A series of items of the following structure: `<index:int>:<materialname:String>;<displayname:String>:<amount:int>`, these are separated by spaces. Notably only inventory slots with content will be sent everything else can be assumed to be empty.

If no player matches, nothing is returned (see [Player Arguments](#player-arguments)).

#### Example

```bash
getInv𝇉0
0:LILY_OF_THE_VALLEY:1 4:STONE_PRESSURE_PLATE:1 7:SCULK_SHRIEKER:1 11:REDSTONE:13 25:DISPENSER:1 29:TARGET:1
```

### Command: setPlayerPos

- `setPlayerPos𝇉<player:Player>𝇉<x:int>𝇉<y:int>𝇉<z:int>𝇉<dimension:String>𝇉?rotation:int?`

#### Args

- `player` the online player, by index or name (see [Player Arguments](#player-arguments))
- `<x:>, <y>, <z> <dimension>` the new position of the player (see [dimensions](#dimensions))
- `?rotation?` optionaly the direction the player should be looking in

### Command: setBlock

- `setBlock𝇉<x:int>𝇉<y:int>𝇉<z:int>𝇉<dimension:String>𝇉<blockid:String>` Set a block at a location

#### Args

- `<x> <y> <z>` position of the block
- `<dimension>` see [dimensions](#dimensions)
- `<blockid>` the block id as a string i.e. "stone"

#### Example

```bash
setBlock𝇉10𝇉10𝇉10𝇉stone

```

### Command: getBlock

- `getBlock𝇉<x:int>𝇉<y:int>𝇉<z:int>𝇉<dimension:String>` gets information about a block

#### Args

- `<x> <y> <z>:int int int` position of the block
- `<dimension>` see [dimensions](#dimensions)

#### Example

```bash
getBlock𝇉10𝇉10𝇉10
DEEPSLATE
```

### Command: postChat

- `postChat𝇉<message:string>` posts a message to chat

#### Args

- `<message>` is the message which should be posted, everything after the `postChat` is interpreted as the message

#### Example

```bash
postChat𝇉Hello World my name is Adrian

```

### Command: chatCommand

- `chatCommand𝇉<command:String>` Runs chat command in console

#### Args

- `<command>` is the command, everything after the `chatCommand` is interpreted as the command. It should not contain the /

#### Example

```bash
chatCommand𝇉say Hello from plugin!

```

### Command: pollChat

- `pollChat`

#### Return

- A list of blocks of `<playername>:|<year>|<month>|<day>|<hour>|<minute>|<second> :<playerIndex>:<message>` seperated by `𝇉`

#### Example

```bash
pollChat
Player1:2025|12|21|17|49|27:0:This is a message:2025|12|21|17|49|29:1:Message 2
```

### Command: spawnEntity

- `spawnEntity𝇉<x:int>𝇉<y:int>𝇉<z:int>𝇉<dimension:String>𝇉<entityid:String>` Spawns an entity

#### Args

- `<x> <y> <z>` position
- `<dimension>` see [dimensions](#dimensions) 
- `<entityid>` a string with entity id full list can be cound here: [Entities](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/entity/EntityType.html)

#### Returns

- the uuid with which the entity can be identified

#### Example

```bash
spawnEntity𝇉10𝇉10𝇉10𝇉Zombie`
ff568527-7c0c-4536-aed2-ef77429d61b8
```

### Command: editEntity

- `editEntity𝇉<target:String>𝇉?name:String?𝇉?position:x;y;z;dimension?𝇉?ai:boolean?` Edits a existing entity which was previously spawned by the `spawnEntity` command

#### Args

- `target` is the uuid returned by `spawnEntity`
- `name` if is set the entites custom name is changed
- `position`if  is set the entities position will be set to the given x,y,z coordinates as well as the [dimension](#dimensions) ,
- `ai` sets the ai of the entity, if its turned off the entity will not move.

#### Example

```bash
editEntity𝇉ff568527-7c0c-4536-aed2-ef77429d61b8𝇉name:Zomb𝇉position:10;10;200𝇉ai:false

```

### Command: getEntity

- `getEntity𝇉<target:String>`

#### Args

- `<target>` needs to be the entity id returned by spawn Entity

#### Returns

- `<target:String>𝇉<name:string>𝇉<x:int>𝇉<y:int>𝇉<z:int>𝇉<dimension:String>𝇉<health:double>`

- `<dimensions>` see [dimensions](#dimensions)

#### Example

```bash
getEntity𝇉ff568527-7c0c-4536-aed2-ef77429d61b8
ff568527-7c0c-4536-aed2-ef77429d61b8𝇉Zomb𝇉10𝇉10𝇉200𝇉5
```

### Command: spawnBossBar

- `spawnBossBar𝇉<name>𝇉<text>`

#### Args

- `<name>: the name which can later be used to change the boss bar`
- `<text>`: the text which is above the boss bar.(Currenlty a single word)

#### Example

```bash
spawnBossBar𝇉myuniquename𝇉Text

```

### Command: editBossBar

- `editBossBar𝇉<command:string𝇉<name:string>𝇉?text:string?𝇉?color:string?𝇉?value:float?`

#### Args

- `<command> Which edit command should be executed, possible values are`
  - `text : Edit the text which is display, the ?text? argument needs to be set`
  - `color: Edit the color of the bossBar ?color? argument needs to be set`
  - `value: Edit the value of the bossbar ?value? argument needs to be set`
  - `style: Edit the style of the bossbar ?style? argument need to bet set`

#### Example

```bash
editBossBar𝇉text𝇉myuniquename𝇉text:Hello

```

### Command: deleteBossBar

- `deleteBossBar𝇉<name:string>` deletes the boss bar

#### Args

- `<name>` the name of the boss bar

#### Example

```bash
deleteBossBar𝇉myuniquename

```

### Command: deleteAllBossBars

- `deleteAllBossBars` deletes all boss bars created.

### Command: batch

!!This command is currently not supported!!

- `batch ;|;<command:String>;|;<command:String>` Runs all commands in a batch, the `;|;` acts as the seperator. Please make sure there are no spaces around the seperator except before the first one.

#### Args

- The commands to be batched. Each command can be a normal command, **spaces do not need to be replaced**.

#### Notes

- Make special note of the space before the first `;|;` this is important because otherwise the `batch` command can not be recognized
- a seperator at the end is not necessary but does not affect the outcome, the seperator after the `batch` command is necessary
- If you batch multiple commands which receive input the output comes line-by-line in the order of the commands in the batching command

#### Examples

- This example gives the player wooden pickaxe and post the message "Hello World this is a message" to the chat

```bash
batch ;|;addInv 0 wooden_pickaxe 1 unbreakable;|;postChat Hello World this is message`

```
