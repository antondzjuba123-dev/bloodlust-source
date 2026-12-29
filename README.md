# Bloodlust Client

**Download:** [bloodlustclient.com](https://bloodlustclient.com), the website of the Bloodlust Client. [Install guide](https://bloodlustclient.com/install) and [is it safe?](https://bloodlustclient.com/is-it-safe)

A client-side utility mod for **Minecraft Java Edition 1.21.11** on **Fabric**, with 195 modules and a dark menu whose accent colour you can change.

Bloodlust runs wherever you play: singleplayer, LAN worlds (your own or someone else's), servers and Realms.

## Install

You need Minecraft Java Edition and Fabric Loader 0.18.0 or newer for 1.21.11, which the Windows installer adds for you. You don't need to install Fabric API.

On Windows, the easiest way is to close the Minecraft Launcher and open `Bloodlust-Installer-1.8.0.exe`. It finds Minecraft, adds Fabric and a launcher profile called **Bloodlust 1.21.11** if you don't have Fabric yet, puts the mod in place and removes older versions of it. To install it by hand instead, also on a Mac or on Linux:

1. If you don't have a Fabric profile for 1.21.11, get the installer from [fabricmc.net/use](https://fabricmc.net/use/installer/), pick 1.21.11 and click Install.
2. Press `Win + R`, type `%appdata%\.minecraft\mods` and press Enter. Create the `mods` folder if it isn't there. On a Mac it is `~/Library/Application Support/minecraft/mods`, on Linux `~/.minecraft/mods`.
3. Copy `bloodlust-1.21.11-1.8.0.jar` into it.
4. Start the Fabric 1.21.11 profile in the Minecraft Launcher and open a singleplayer world.
5. Press **Right Shift**.

To update, close Minecraft and replace the old Bloodlust JAR with the new one. Your settings stay. To remove the mod, delete the JAR.

## Servers and LAN worlds

Every module runs everywhere. A few things are decided by whoever runs the world rather than by your game: how far you can reach, how fast you mine and whether a fall hurts.

- In singleplayer, and in a LAN world you open yourself, your game runs the world, so Reach, Fast Break and No Fall work fully.
- In someone else's LAN world, they work fully if the host has Bloodlust 1.3.0 or newer too. Your game tells the host's game your settings, and it accepts them. Guests without Bloodlust can join as usual.
- On other servers and Realms, the server applies its own limits, so Reach, Fast Break and No Fall may do less there, or nothing.

Many servers don't allow mods like this and may kick or ban players who use them.

## Modules

Bloodlust has 195 modules in six categories. Everything starts switched off except Zoom, which does nothing until you hold its key, the Watermark and Supporter Cosmetics. The search also knows the names other clients use, so typing `ESP` or `AutoSoup` finds the right module.

Most of the 68 modules added in 1.7.0 have only been checked to start and run, not that each one does its job. The five panels and timers added in 1.8.0 have tests of their own: Combo Counter, Reach Display, Item Counter, Stopwatch and TNT Timer.

### Combat

| Module | What it does | Settings |
|---|---|---|
| Kill Aura | Attacks a target in reach whenever your attack is fully charged | Range (1 to 6 blocks), targets at once (1 to 6), nearest or lowest health first, target groups, follow Auto Target, line of sight, spare named mobs |
| Trigger Bot | Attacks what your crosshair is on, as soon as your attack is charged | Target groups, spare named mobs |
| Auto Target | Finds the nearest target, outlines it and shows its name, distance and health | Detection range (4 to 48 blocks), which target comes first, target groups, outline, panel, line of sight, spare named mobs |
| Bow Aim | Aims for you while you draw a bow or hold a trident back, also at targets that move. Letting go is up to you | Range (10 to 80 blocks), how far from your crosshair, target groups, line of sight, spare named mobs |
| Auto Weapon | Switches to the best weapon in your hotbar when you, Kill Aura or Trigger Bot attack | None |
| Auto Armor | Puts on the best armour you carry | Keep elytra and masks on, take off before it breaks |
| Auto Totem | Keeps a totem of undying in your off hand and puts in the next one after it is used | Replace other items |
| Anti Knockback | Hits don't push you around | Sideways and upward push to keep (0 to 100%), explosions and wind charges |
| Aim Assist | Pulls the view towards a target near the crosshair. You can still look wherever you want | Range (2 to 12 blocks), how far from your crosshair, strength, only while attacking, target groups |
| Auto Clicker | Keeps clicking at a steady pace while you hold a mouse button. Holding it on a block still mines | Speed (1 to 20 clicks/s), which buttons, wait for a full charge |
| Target Strafe | Walks in circles around Auto Target's target. Turns around at walls and edges | Distance (1 to 6 blocks), start within (2 to 16 blocks), only while walking forward |
| Fast Bow | Lets go of the bow at the right moment, for as long as you hold the button | Power to shoot at (20 to 100%) |
| Criticals | Makes Kill Aura and Trigger Bot jump and hit on the way down, which deals half as much damage again | None |
| Hit Select | Holds back hits that would be wasted | Wait while they are still hurt, your own clicks too, don't swing at nothing |
| Combo Assist | Lets go of the forward key for a moment after every hit, so the next one pushes the target away again | How long (1 to 6 ticks) |
| Hit Boxes | Lets the crosshair miss a mob by a little | Extra size (0.1 to 1 block) |
| Auto Shield | Raises your shield while something dangerous is close, and lowers it to let you attack | Distance (2 to 12 blocks), against arrows |
| Shield Breaker | Takes out an axe when the target hides behind a shield | None |
| Auto Heal | Uses something that heals from your hotbar when your health gets low | Health to heal at, what to use, time between uses |
| Auto Crystal | Puts end crystals next to a target and sets them off, unless that would hurt you too much | Range (4 to 16 blocks), least damage to them, most damage to you, delay, place crystals, take them from the hotbar |
| Crystal Optimizer | Takes a crystal away the moment you hit it, so that you can place the next one without waiting for the server | None |
| Auto Pearl | Throws an ender pearl away from danger when your health gets low, then puts your view back | Health to throw at (1 to 19), only if a threat is near, threat distance (3 to 16 blocks), time between throws (1 to 30 s) |
| Auto Pot | Throws splash potions at your feet: healing when you are hurt, speed and strength before a fight | Which potions, health to heal at, buffs only when a threat is near, time between throws |
| Auto Web | Places a cobweb on Auto Target's target to slow them down | Range (1 to 6 blocks), time between webs, only while they stand on the ground |
| Mace Assist | Takes out your mace while you fall onto a target, then goes back to the item you held | Fall at least (1.5 to 30 blocks), range (2 to 12 blocks), switch back, target groups, line of sight, spare named mobs |
| Totem Pop Counter | Counts and announces every totem a nearby player uses | Range (8 to 128 blocks), tell me in the chat, show each player's count, start again when they die |
| Auto Trap | Boxes in Auto Target's target with blocks from your hotbar | Range (1 to 6 blocks), use any full block, time between rounds, blocks at once (1 to 6), close the top |
| Auto Offhand | Puts a totem in your off hand when you are low, falling from a height or gliding, and your choice the rest of the time | Totem at health, totem when falling from (3 to 50 blocks), what to hold: shield, end crystal or golden apple |
| Bow Spam | Lets go at the power you choose and draws again at once | Power to shoot at (20 to 100%), only while holding the button |
| Spear Assist | Takes out a spear and jabs a target in range, then goes back | Range (1.5 to 6 blocks), switch back, only while sprinting, target groups, line of sight, spare named mobs |

### Movement

| Module | What it does | Settings |
|---|---|---|
| Fly | Flight with the movement keys. Jump rises, sneak sinks, sprint is 1.5 times faster | Flight speed, climb speed, smoothness, safe landing |
| Speed | Faster walking and sprinting, with eased starts and stops | Multiplier (1x to 5x) |
| Auto Sprint | Sprints whenever you walk forward | None |
| Auto Walk | Keeps walking forward. Holding the back key stops it | Jump and swim up |
| Bunny Hop | Jumps again as soon as you land while you move. Sneak to stop | Only while sprinting |
| Parkour | Jumps at the last moment before you walk off an edge | Only while sprinting |
| High Jump | Jumps several blocks high. Sneak for a normal jump | Height (1.5 to 10 blocks) |
| Air Jump | Jump again in mid-air | Jumps in the air (1 to 10), no limit |
| Step | Walk up blocks without jumping. Sneak for the normal height | Height (1 to 3 blocks) |
| Spider | Climb any wall by walking into it. Sneak to hold on | Climb speed |
| Elytra Boost | Speeds up an elytra without fireworks. Forward pushes you where you look, back slows you down | Speed (10 to 60 blocks/s) |
| No Fall | No damage from falling | None |
| Safe Walk | Stops you at edges without slowing you down. Jump to go over | None |
| No Slow | Keeps your speed where the game would slow you down | While using items, cobwebs and bushes, soul sand and honey |
| Inventory Move | Walk, jump and sprint while your inventory or a chest is open | None |
| Phase | Flies through blocks. Only works in your own worlds, because the server checks walls itself. Switches Fly on | None |
| Timer | Runs your side of the game faster or slower. Mobs and the world keep their own pace | Game speed (0.1x to 5x) |
| Strafe | Lets you steer in the air as well as on the ground | Speed to keep (2 to 12 blocks/s) |
| Long Jump | Gives every jump a push in the direction you are moving. Sneak for a normal jump | Push (1.2x to 5x) |
| Glide | Lets you sink slowly instead of falling. Sneak to drop | Sink speed |
| Fast Ladder | Climbs ladders, vines and scaffolding faster | Climb speed (3 to 16 blocks/s) |
| Fast Swim | Swims at the speed you choose and can jump out of the water like a dolphin | Swim speed (3 to 25 blocks/s), in lava too, leaping out |
| Boat Fly | Flies the boat you row. It follows your view, jump rises and sprint sinks | Speed, climb speed |
| Fast Stop | Stops you the moment you let go of the keys, also on ice | In the air too |
| No Push | Keeps you where you are when something other than a hit would move you | Players, flowing water, blocks |
| Auto Jump | Jumps up blocks that are too high to step on | Only while sprinting, not while sneaking |
| Fast Fall | Falls faster once you are over a drop, so you land sooner. It doesn't soften the landing | Fall speed (15 to 80 blocks/s), start after falling (1 to 30 blocks) |
| No Jump Delay | Removes the short wait between jumps, so holding jump hops again the moment you land | None |
| Elytra Swap | Swaps your chestplate and elytra, then switches itself off | Swap back after landing |
| Auto Firework | Fires a firework rocket when you glide and get slow | Fire below (5 to 40 blocks/s), wait between rockets (0.5 to 10 s), take rockets from the hotbar |
| Elytra Takeoff | Opens the elytra by itself when you jump, and can jump for you | Jump for me while sprinting, fire a rocket as you take off |
| Mount Speed | Speeds up the horse, donkey, camel, pig or strider you ride | Speed (1x to 4x), only while moving |
| Ice Speed | Keeps your speed and direction on ice and slime instead of sliding | Speed to keep (2 to 12 blocks/s) |
| Safe Clutch | Places a water bucket just before a hard landing, then picks it up again | Minimum fall (4 to 40 blocks), pick the water up again |

### Player

| Module | What it does | Settings |
|---|---|---|
| Jesus | Walk on water. Sneak to sink | Rise to the surface |
| Auto Eat | Eats the best food in your hotbar when you get hungry, then goes back to the item you held | Food level to eat at, save golden apples, skip risky food |
| Reach | Use blocks and hit mobs from further away | Block reach (4.5 to 12 blocks), mob reach (3 to 8 blocks) |
| Auto Refill | Tops up small stacks in your hotbar from your inventory | Stack size to refill at, replace broken tools |
| Inventory Sorter | Tidies your inventory when you open it. The hotbar stays as it is | Sort chests too |
| Auto Drop | Throws junk from your inventory behind you | Which of 5 groups of junk, keep one stack of each |
| Auto Fish | Reels in when something bites and casts again. You make the first cast | Cast again, wait before casting, stop before the rod breaks |
| Chest Looter | Takes everything out of a chest, barrel or shulker box you open | Wait between items, close when empty, skip named chests |
| Auto Leave | Leaves the world or server when your health gets low | Health to leave at, stay while holding a totem |
| Auto Respawn | Skips the death screen | Wait (0 to 5 s) |
| Anti AFK | Does something now and then while you are away from the keyboard | Idle time, jump, look around, swing |
| Hazard Guard | Makes dangerous blocks solid for you, so that you bump into them instead of walking in. Sneak to go through | What to keep out of: cactus, fire, lava, water |
| Anti Hunger | Makes you hungry more slowly. Only works in your own worlds | Hunger that is left (0 to 90%) |
| No Rotate | Keeps looking the same way when the server moves you | None |
| Auto Craft | Keeps crafting one thing from your recipe book while a crafting table or your inventory is open | What to craft, as many as possible, delay |
| Auto Mend | Puts damaged gear with Mending into your off hand, one after the other | None |
| Auto XP | Throws bottles of enchanting at your feet until your Mending armour is repaired | How worn it has to be, delay |
| Fast Inventory | Hold Shift and the left button and sweep over items to move all of them | None |
| Auto Replace | Puts a new stack in your hand when the one you were using runs out, or the tool you were using breaks | Replace used-up stacks, replace broken tools |
| Auto Trade | Buys the trades you ask for when you open a villager or wandering trader | What to buy, ready-made groups, trades per visit (1 to 100), wait between trades, close when done |
| Auto Shear | Shears sheep that have wool, using shears from your hotbar | Range (1 to 6 blocks), wait between sheep, spare named sheep |
| Auto Breed | Feeds adult animals around you with food from your hotbar so that they breed | Range (1 to 6 blocks), wait between animals, which animals, stop when this many are near (2 to 40), spare named animals |
| Auto Bonemeal | Grows crops and saplings with bone meal | Range (1 to 6 blocks), wait between uses, crops, saplings |
| Shulker Unload | Empties the shulker box you hold: places it next to you, opens it, takes everything, breaks it and picks it up | Only while sneaking, wait between items, pick the box up again |
| Durability Saver | Swaps a tool out of your hand before it breaks | Swap when down to (1 to 50 uses), put it away if there is no spare |
| Auto Sneak | Keeps sneaking for you | Only while moving, not while flying |
| Hotbar Cycle | The mouse wheel and number keys only use the hotbar slots you pick | Slots 1 to 9 |
| Auto Sleep | Gets into a free bed within reach at night or in a storm | Range (1 to 5 blocks), only at night or in a storm, stop once you are up |

### World

| Module | What it does | Settings |
|---|---|---|
| X-Ray | Shows ores behind other blocks. Press **X** | *Only ores* hides everything else. *Normal world* leaves the game as it is and outlines just the ores you pick, each in its own colour. Both can show any of 16 groups, from diamond to lava. Range of the outlines (16 to 96 blocks) |
| Storage Finder | Draws boxes around chests and similar blocks, also behind walls | Kinds of storage, range (16 to 128 blocks) |
| Player Finder | Shows who the closest player is and how far away, with an arrow that points at them | Draw a line, outline through walls, use the locator bar, skip teammates |
| Light Levels | Marks the ground where hostile mobs can spawn: red at any time, yellow only at night | Range (8 to 24 blocks), mark night spots |
| Waypoints | Shows saved places with a beam, a name and the distance | Show within (100 to 10,000 blocks), beams, mark where you die |
| Scaffold | Places blocks under your feet as you walk. Hold jump to build a tower | Build ahead (0 to 4 blocks) |
| Vein Miner | Mine one ore or log, and it mines the rest of the vein or trunk you can reach. Sneak to mine just one | Ores, tree trunks, most blocks at once (8 to 256) |
| Auto Tool | Takes out the best hotbar tool for the block you mine | Switch back after, spare worn-out tools |
| Fast Break | Mines blocks faster | Mining speed (1x to 10x), no pause between blocks |
| Fast Place | Places blocks faster while you hold the button | Wait between blocks (50 to 150 ms), only with blocks in hand |
| Auto Farm | Harvests ripe crops around you and plants them again | Range (1 to 6 blocks), plant again |
| Nuker | Mines everything around you, closest first, at your normal speed | Range (1 to 6 blocks), keep the ground, spare chests and machines, only some blocks |
| Auto Mine | Keeps mining whatever the crosshair is on. Together with Auto Walk it digs a tunnel | Stop in front of lava |
| Liquid Place | Lets you place blocks right on water and lava | None |
| Build Assist | Carries on with a row after you place its first block. Sneak to place a single one | Row length (2 to 16 blocks) |
| Auto Build | Builds a wall, floor, pillar, steps or shelter where you look, out of blocks in your hotbar | Shape, width, height or length |
| Surround | Puts obsidian or something just as tough on all four sides of your feet | Use any full block, switch off when you jump |
| Eagle | Sneaks while you lean over an edge, so you can build a bridge without falling off | Only with blocks in hand, only while walking back |
| Block Overlay | Colours the block under the crosshair | Fill, line |
| Hole Finder | Marks holes where no explosion can reach you: green for bedrock, yellow with obsidian | Range (4 to 20 blocks) |
| Block ESP | Outlines the blocks you pick through walls, a colour for each | Block names, ready-made groups, range (16 to 96 blocks), most shown (100 to 2,000) |
| Spawner Finder | Marks mob spawners through walls, and names the mob when the game tells us which one | Range (16 to 128 blocks), show mob names, trial spawners, vaults |
| Chunk Borders | Draws chunk edges around you | Show 16-block layers, range (1 to 4 chunks), height (16 to 128 blocks) |
| Slime Chunks | Marks chunks where slimes spawn. Only works in singleplayer, in the Overworld | Range (1 to 8 chunks), height (8 to 64 blocks) |
| Auto Torch | Puts torches from your hotbar on dark, solid ground within reach | Place below light level (0 to 7), range (2 to 5 blocks), space between torches, wait, skip sunlit places |
| Air Place | Places a block in thin air where you look while you hold the use button | Distance (1 to 6 blocks) |
| Ghost Hand | Lets you open chests and use blocks through mobs that stand in front of them | Only chests and similar, still hit mobs while attacking |
| Fast Use | Shortens the wait between uses of throwables, potions, experience bottles and glass bottles | Wait between uses (50 to 150 ms), which items |
| Bed Finder | Marks beds and respawn anchors through walls | Beds, respawn anchors, range (16 to 96 blocks) |
| Tunnel Marker | Draws a guide for a straight tunnel in the direction you face, with rings every 4 blocks | Length (4 to 64), width (1 to 5), height (1 to 5), show through walls |

### Visuals

| Module | What it does | Settings |
|---|---|---|
| Info HUD | Shows position, direction, speed, time, FPS, ping and the modules that are on | Each line can be switched off, Nether position, biome |
| Gear HUD | Shows your armour and held items with the uses they have left | Armour, held items, warn before it breaks |
| Effect Timers | Writes the time left and the level on the game's effect icons | Show the level |
| Keystrokes | Shows the movement keys and mouse buttons you press | Mouse buttons, clicks per second, jump key |
| Radar | A round map of the mobs around you. Up is where you look | Which groups, range |
| Fullbright | Lets you see in the dark | Brightness |
| Sky Time | Holds the sky at one time of day, only on your screen | Morning, noon, sunset or midnight |
| Zoom | Hold **C** to look closer. The mouse wheel changes how close | Zoom (1.5x to 10x), smooth, mouse wheel |
| Clear View | Hides things that cover your view | Rain and snow, fog, fire, pumpkin and powder snow overlays, shaking when hurt, blindness, nausea, particles, totem effect, boss bars, scoreboard |
| Name Tags | Shows names, health and distance, also behind walls | Which groups, range, health, distance, gear of players |
| Mob Outlines | Outlines mobs, also behind walls | Which groups, range, dropped items |
| Tracers | Draws lines from the middle of the screen to mobs around you | Which groups, range |
| Trajectories | Shows where an arrow, pearl, potion or other thrown item will land | None |
| Trail | Draws a line where you have been, so you find your way back | Length (50 to 2000 blocks), show through walls |
| Freecam | Flies the camera around while you stand still. Sprint doubles the speed | Camera speed, stop when hurt |
| Skeletons | Draws simple bones through walls, for players and for mobs that are built like them | Line width, which groups, range |
| Crosshair | Replaces the game's crosshair with your own | Length, gap, width, dot, outline, colours, attack charge |
| Damage Numbers | Shows the damage somebody takes as a number above them | Range, healing too |
| Hit Particles | Adds particles to every hit. Only you see them | Which ones, amount |
| Session Stats | A panel with your time, kills, deaths and distance since you switched it on | None |
| Performance Monitor | A panel with FPS, frame times and memory | Memory, number of mobs and items |
| Module Profiler | A panel with the modules that take the most time | Length of the list |
| Watermark | A small sign in the top left corner | Text, version, FPS, time of day |
| Custom Sky | Paints the Overworld's sky in other colours | Colours, stars by day |
| Custom Weather | Chooses the weather you see. The real one carries on | Clear, rain or snow, strength |
| Shaders | Changes the colours of the whole picture. These are filters, not shader packs | One of 8 looks |
| Motion Blur | Mixes a part of the last picture into the next one | Strength |
| Cape | Gives you a cape that only you can see | One of 4 designs |
| China Hat | Puts a see-through cone on your head. Only you see it | On friends too, fill |
| Supporter Cosmetics | Shows the capes, crowns, halos and horns of our Patreon supporters. Everybody with Bloodlust sees them | Your cape, on your head, show on others |
| Pearl Notifier | Warns when someone else throws an ender pearl near you and marks where it lands | Range (8 to 100 blocks), only if it lands near you, mark where it lands, sound |
| Item ESP | Outlines dropped items through walls. Valuable ones glow gold | Range (8 to 128 blocks), only valuable items |
| Compass HUD | A bar at the top with N, E, S and W, your heading in degrees and your waypoints | Width (150 to 600), show waypoints, show degrees |
| Low Health Warning | Reddens the screen edges with a beating glow and plays a heartbeat while your health is low | Warn below (1 to 10 hearts), heartbeat sound, pulse |
| Durability Alert | Warns once, with a sound and a message, when a held tool or worn armour is almost broken | Warn below (1 to 50%), armour, held items, sound, message on screen |
| FOV Changer | Sets your field of view separately for walking, sprinting, flying and using an item. Zoom still works on top | Walking (30 to 130), sprinting, flying, using an item, smooth |
| View Model | Moves, resizes and tilts your hands and held items | For each hand: right, up and away (-100 to 100), size (0.2x to 2.5x), tilt (-90 to 90) |
| Swing Animation | Makes your own swing slower or faster, with an optional old block-hit pose | Swing speed (0.3x to 3x), ignore haste and fatigue, block-hit while swinging |
| No Bob | Stops the camera bobbing while you walk and the hand lagging when you turn | Stop view bobbing, stop hand sway |
| Entity Counter | A panel with how many of each mob and item are around you | Range (8 to 128 blocks), show the top (1 to 15), group by kind |
| Speedometer | A small graph of your speed over the last seconds | Time shown (5 to 60 s), blocks per second or kilometres per hour |
| Moon and Day Counter | A panel with the day number, the moon phase and the time to the next phase | Show phase name, show time until next phase |
| Name Protect | Replaces your own name on your screen with text you choose, for recordings and streams. Only you see the change | Show as (up to 32 characters) |
| Auto Screenshot | Takes a screenshot when you die, beat somebody or pick up a diamond, and shows a message | Each of the three, wait (0 to 3 s) |
| Combo Counter | A panel with how many hits you landed in a row without being hit | When a combo ends (1 to 10 s) |
| Reach Display | A panel with the distance of your last hit, the average and the longest | None |
| Item Counter | A panel with how many of the important items you carry | Which of 8 kinds, what you hold, leave out what you have none of |
| Stopwatch | A panel with a clock that starts when you switch it on | Count down instead, minutes (1 to 60) |
| TNT Timer | Writes above lit TNT how long it takes until it explodes | Range (8 to 64 blocks), show through walls |

### Online

| Module | What it does | Settings |
|---|---|---|
| Auto Reconnect | Joins the server again after the connection was lost. Leaving on your own doesn't count | Wait (1 to 60 s), number of tries |
| Server Switcher | Opens your server list while you play | None |
| Server Info | A panel with facts about the server | Address, software, players, speed in TPS, ping |
| Lag Detector | Says so on screen when the server stops answering or can't keep up | When to warn |
| Tick Sync | Makes automatic attacks wait for a slow server | None |
| Fast Chat | Sends a message or command you wrote beforehand, with one key | The message |
| Chat Suffix | Adds something before and after your chat messages | Both texts |
| Auto GG | Says good game when a round ends | Message, wait, words that end a round |
| Kill Message | Writes a message after you beat another player | Message |
| Auto Queue | Sends the command for the next round when one ends | Command, wait, words that end a round |
| Auto Accept | Answers teleport requests and party invitations from the friends on your People page, and from nobody else | Both commands |
| Plugin Finder | Lists the server's plugins after you join, if the server doesn't hide them | None |
| Packet Logger | Writes what your game and the server send each other to `logs/bloodlust-packets.txt` | Directions, contents, only some names |
| Packet Inspector | A panel with the packets that go back and forth the most | Length of the list |
| Event Log | A panel with what just happened to you | Length of the list, write to the game log too |
| Chat Timestamps | Shows the time of every chat message. Display only | 24-hour clock, show seconds |
| Chat Highlight | Marks your name and chosen words in the chat, and plays a sound | Words, include your name, colour, sound |
| Anti Spam | Merges repeated messages into one line, like "message (x3)" | Messages to compare (1 to 20) |
| Message Logger | Saves the chat to `logs/bloodlust-chat.txt`, with the server and the time | Messages from the server, one file per server |
| Join Alerts | Tells you in the chat who joins or leaves, read from the player list | Joins, leaves, only friends, sound |
| Auto Reply | Answers private messages while you are away | Answer, one answer per player every (1 to 120 min), away after (10 to 600 s), what private messages look like, how to send the answer |
| Auto Welcome | Greets players who join with a message you wrote | Message with `{name}`, wait, only friends, same player again after, at most per minute |
| Visual Range | Warns when a player comes into or leaves view, with the distance and what they wear | Comes into view, goes out of view, skip friends, skip teammates, sound, chat, pop-up |
| Command Aliases | Your own short commands that stand for longer ones | Aliases, written as `gm=/gamemode creative\|home=/home; /sethome` |

Good to know:

- Target groups are Hostile, Neutral, Passive and Players. Only Hostile is on at first, and Name Tags also shows players. Endermen and zombified piglins are Neutral until they attack.
- Tamed pets are never attacked.
- Kill Aura waits while a menu is open and while you eat, drink, block or draw a bow.
- With *Only ores*, X-Ray changes how the game builds the world on screen, so the picture takes a moment to change. It works with the game's own renderer. Mods that replace it, such as Sodium, have not been tested and probably keep *Only ores* from working.
- With *Normal world*, X-Ray outlines the 1,000 closest blocks at most, so that your frame rate stays up.
- X-Ray shows what the server sent you. Servers that hide ores send fake ones or plain stone.
- Fly's *Safe landing* also covers you if you switch Fly off in mid-air, until you touch the ground.
- High Jump, Air Jump and Spider don't protect you on the way down. Switch on No Fall as well.
- With Jesus on, a fall of more than 3 blocks splashes through the surface, so water still breaks your fall.
- Auto Eat, Auto Tool, Auto Weapon and Scaffold only use what is in your hotbar. Auto Eat can also use your off hand. Auto Armor, Auto Refill and Auto Totem look through your whole inventory.
- Auto Armor never puts on armour with Curse of Binding.
- *Skip risky food* leaves out food with bad effects, such as rotten flesh, and chorus fruit, which teleports you.
- Player Finder only knows what the server tells your game. Players close enough to be loaded are exact. Further away it uses the game's locator bar: a distance with `~` is accurate to about a chunk, and `Far` means that only the direction is known (from 332 blocks on). Servers can switch the locator bar off, and players who sneak don't show up on it.
- Chest Looter never touches ender chests.
- Vein Miner works at your normal mining speed. It leaves logs alone if no natural leaves touch them, so it doesn't take houses apart.
- Auto Farm handles wheat, carrots, potatoes, beetroot and nether wart.
- Auto Drop never throws away items from your hotbar, or items with a name.
- Inventory Sorter doesn't touch bundles, or chests with a name of their own.
- Auto Leave switches itself off when it takes you out, so that you can come back in.
- Elytra Boost, Air Jump and Spider move you in ways that a server may notice and undo.
- Auto Respawn does nothing in hardcore worlds.
- Kill Aura has its own range. Reach changes only what you click yourself.
- Freecam ends by itself when you leave the world, die or change dimension. With *Stop when hurt* on, it also ends when you take damage.
- Friends on the People page are never attacked, and targets on it are attacked first.

## Controls

| Action | Control |
|---|---|
| Open or close the menu | Right Shift |
| Switch Fly on or off | V |
| Switch Freecam on or off | B |
| Switch X-Ray on or off | X |
| Zoom | Hold C, and turn the mouse wheel to change how close |
| Switch a module on or off | Left-click it |
| Open a module's settings | Click its gear, or right-click it |
| Go back from a module's settings | Click the arrow, or press Escape |
| Move a panel | Drag its header |
| Roll a panel up or down | Click its header without moving it, or right-click it |
| Give a module a key | Open its settings, click **Set key**, then press the key |
| Remove a key | Right-click the key, or click it and press Backspace |
| Mark a favourite | Point at it and click the star |
| Reset a slider | Right-click it |
| Search | Just type while the menu is open |

The menu is a window with every module as a tile. The sidebar on the left narrows them down to one category: Combat, Movement, Player, World, Visuals or Online. Drag the top of the window to move it and its bottom right corner to resize it.

If you like floating panels better, click the first button at the bottom of the sidebar. There is one panel for each category, which you can drag around and roll up. **Reset panels** puts them back. The menu remembers which of the two you used last. You can also choose on the Appearance page.

The sidebar has seven more pages:

- **Favourites** has the modules you gave a star.
- **Active** lists everything that is switched on, with a button to switch it all off.
- **People** is your list of friends and targets.
- **Waypoints** saves the place you are standing at. Type a name and press Enter. Each world and server has its own list.
- **Profiles** saves everything under a name, loads it again, and copies it as text for somebody else. An account can have a profile of its own that loads by itself.
- **Keys** shows every key that is in use, and warns if two modules share one.
- **Appearance** changes the accent colours (five sets, or your own), size, font, notifications and sounds. **Move the panels on screen** lets you drag every panel to another place.

## Commands and scripts

Type these in the chat. They start with a dot and are not sent to the server. You can choose another character, or switch them off, on the Appearance page.

| Command | What it does |
|---|---|
| `.help` | Lists all commands |
| `.toggle kill aura` | Switches a module. Add `on` or `off` to be exact |
| `.set speed multiplier 2` | Changes a setting. Leave out the value to see it, or the setting to see all of them |
| `.bind fly r` | Puts a module on a key. `none` removes it |
| `.list`, `.panic` | Shows what is on, switches everything off |
| `.friend Name`, `.target Name` | Adds somebody to the People page or takes them off |
| `.waypoint Home` | Saves the place where you are |
| `.profile Name`, `.profile save Name` | Loads or saves a profile |
| `.menu`, `.hud`, `.server` | Opens the menu, the screen for moving panels, or your server list |
| `.scripts`, `.run name`, `.stop` | Opens the folder with your scripts, starts one, stops it |
| `.say .text` | Sends a message that starts with a dot |

A script is a text file in `config/bloodlust-scripts` with one command on each line, without the dot. `wait 2` waits for two seconds, a line that starts with `/` goes to the server, and a line that starts with `#` is a comment. After each line it sends, a script waits for a second. To start one with a key, write `.run name` in Fast Chat's message and give Fast Chat a key.

## Settings files

Modules and appearance are saved to `config/bloodlust.json` in your Minecraft folder when you close the menu or use a module's key. Waypoints are saved to `config/bloodlust-waypoints.json` and people to `config/bloodlust-people.json` right away. Profiles are in the folder `config/bloodlust-profiles`. Settings outside the allowed range are limited, and wrong ones are ignored. If you used the mod when it was called Duskline, your old settings are copied to the new file names the first time Bloodlust starts. The old files stay where they are. If a file can't be read at all, it is renamed to end in `.broken` and Bloodlust starts with a fresh one.

## Supporters

The heart at the bottom of the menu's sidebar, or in the top bar if you use the floating panels, opens our page at [patreon.com/bloodlustclient](https://www.patreon.com/bloodlustclient).

The people who get the Patreon cape and cosmetics are listed by their Minecraft names in [bloodlustclient.com/capes.txt](https://bloodlustclient.com/capes.txt). The game loads that list every time it starts, so new names don't need a new version. It only asks for the file and sends nothing about you or your game, though like every website, ours sees the internet address the request comes from. If the website can't be reached, the list inside the mod counts (`src/main/resources/assets/bloodlust/supporters.txt`).

Somebody who changes their Minecraft name has to be changed in the list too.

## Build from source

You need JDK 21. From the project folder, in PowerShell:

```powershell
$env:JAVA_HOME = "C:\path\to\jdk-21"
.\gradlew.bat build
```

The JAR ends up in `build\libs`. The one ending in `-sources` is the source code, not the mod.

If this folder has a portable JDK in `.tools\jdk-21`, you can use `$env:JAVA_HOME = "$PWD\.tools\jdk-21"`.

### Windows installer

After building the mod, run `powershell -ExecutionPolicy Bypass -File installer\build.ps1`. It packs the JAR into `dist\Bloodlust-Installer-<version>.exe`, with the compiler that comes with Windows.

When Fabric is missing, the installer does the same as Fabric's own installer: it adds `installer\fabric-loader-<version>.json` to the versions and a profile to the launcher's list. The list from before stays next to it, with the ending `.before-bloodlust`. That JSON file is Fabric's own description of the version. The build fetches it from Fabric when it isn't there yet, for example after changing `loader_version`.

### In-game tests

```powershell
.\gradlew.bat runClientGameTest
```

This opens a real game window, tries most of the modules and the menu, and checks the results. Most of the modules added in 1.6.0 and 1.7.0, the *Normal world* view of X-Ray, commands and the new pages have no tests of their own yet. It also opens a world to LAN, joins a local dedicated server as the guest of a host with Bloodlust, and checks that every module runs on a server. Screenshots are saved in `build\run\clientGameTest\screenshots`. The tests use all of Fabric API. The mod itself only needs three small parts of it, the resource loader, networking and their base module, and all are bundled in the JAR.

With the environment variable `BLOODLUST_PHOTOS` set, `PhotoShoot` also takes the pictures for the website, in a normal world. Add it to the list in `src/gametest/resources/fabric.mod.json` first.

## Code layout

```
src/main/java/dev/bloodlust
  Bloodlust            entry point, called by the mixins
  module/             the modules, grouped by category, and ModuleManager
  command/            chat commands and scripts
  setting/            setting types: number, switch, one of several, any of several, text
  config/             loading and saving
  lan/                what a LAN host has to know about guests' modules
  waypoint/           what a waypoint is
  gui/                the menu: screen, components, and drawing code in gui/render
  hud/                everything drawn on screen while you play: panels, name tags, waypoints, notifications
  mixin/              small hooks into the game, with no logic of their own
src/gametest          the in-game tests
tools                 scripts that rebuild the fonts, the icon and the capes
```

To add a module, extend `Module`, add its settings in the constructor, and list it in `ModuleManager`. The menu and the settings file pick it up from there.

## Licences

Bloodlust is under the MIT licence (see `LICENSE`). It includes parts of the [Inter](https://github.com/rsms/inter) font (SIL Open Font License 1.1) and [Lucide](https://lucide.dev) icons (ISC). Their licences are in `src/main/resources/assets/bloodlust/licenses`. The JAR also bundles the resource loader, networking and base modules from [Fabric API](https://github.com/FabricMC/fabric) (Apache License 2.0).
