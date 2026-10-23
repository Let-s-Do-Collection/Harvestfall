# Harvestfall – Concept

A forgotten countryside. A buried secret.

Genre: Exploration, Environmental Storytelling, Dungeon, Boss Encounter

## 1. Vision

A sun-scorched agricultural region that looks abandoned. Pillagers have occupied it and run a hidden operation inside an abandoned mine, powered by repurposed industrial machinery. Damaged agricultural machines have turned aggressive. The player uncovers the story by exploring, not by being told.

Principles: environmental storytelling, exploration over exposition, Minecraft-first mechanics, atmosphere through detail, meaningful discoveries, and the contrast between a quiet, melancholic surface and a loud, chaotic mine.

Palette: dusty beige, faded yellow, dry ochre, weathered brown, muted olive, desaturated green, rusty red-brown. Bright enough to stay readable.

## 2. Biome

Abandoned wheat fields, harvested farmland, hay piles and bales, broken fences, weathered farmhouses and barns, windmills, scorched trees and stumps, dry grass, exposed stone, occasional abandoned machinery. Deteriorated, not lifeless.

Structures: farmhouses, barns, windmills, grain silos, storage sheds, wells and water infrastructure, locked cellars, Pillager camps, hidden underground entrances. Not every structure has enemies or loot.

## 3. Environmental Storytelling

Damaged fences, left-behind machinery, paper stacks and documents, locked cellar doors, cables leading to the mine, warning lights, rusty pipes between buildings, Pillager equipment and stolen supplies, signs of malfunctioning machines. The player should realise these are connected.

## 4. Clues

Goal: find three numerical codes that disable the energy field at the mine entrance.

Sources: mailboxes (letters, torn notes), books and documents (pages, technical notes, records, instruction fragments), Pillager drops (stolen documents).

About ten unique clue items. Codes need information combined from several sources. Not every clue is required, no progression behind rare drops, duplicates must not block progress, every clue makes sense in the world.

## 5. Mine Entrance & Energy Field

Components: transformer (focal point), cables, warning lights, energy field, mine entrance. No separate terminal block: the transformer handles code entry.

Flow: find entrance → collect clues → derive codes → enter codes at the transformer → field drops → mine is open.

## 6. Industrial Infrastructure

- Transformer: weathered, industrial, old but still running.
- Cables: placed like Redstone Dust, several colourful wires.
- Spotlight: atmospheric.
- Warning light: red light source, marks active machinery or danger.

Material language: weathered metal, muted colours, rust, dark mechanical details, occasional warning colours. Old, not universally destroyed.

## 7. Water Pipe System

Water pipes, pipe support, pipe clamp, water pump, water valve. One shared base metal palette, varied by rust and wear. Primarily atmospheric. Optional later: broken pipes, valves controlling flow, hand pump, repairing restores water elsewhere.

## 8. Cellars

Blocks: Cellar Bricks, Polished Cellar Bricks, Rubblestone (rubblestone wall reference), Locked Cellar Door. Cellar walls should discourage digging around the entrance. Some cellars open, some need a key (mailboxes, clue locations, Pillager drops, nearby structures). Locked cellars never block the main progression.

## 9. Windmills & Farm Structures

Windmill Sail (wooden back, fabric front, weathered and sun-bleached), Windmill Rotor (16 × 16 × 16). Supporting: silos, hay storage, barns, weather vanes, sheds, water pumps, fences.

## 10. Pillagers

Red masks, weathered clothing, improvised equipment, muted colours. Organised, but still Pillagers.

Variants: Ambushers (hide in hay), Archers / Rangers, Armoured melee fighters, Dogs.

Camps: bandit chests, stolen supplies, banners, weapon racks, improvised barricades.

## 11. Mine Dungeon

An active hideout instead of an abandoned mine. Repurposed machinery and power systems, aggressive damaged farm robots. Industrial, secretive, unexpectedly active, mechanically dangerous.

## 12. Boss: Obermotz

Obermotz, a dancing Pillager boss, in a party-like underground arena with a black-and-white tiled floor. Summons dancing Pillagers, supported by machinery and drones. Movement-based like Heigan the Unclean: changing danger zones, positioning, hazards, summons. Rewards awareness over damage. Two stages: the Dancefloor, then the Threshing Colossus. See "Obermotz Boss Fight" below.

## 13. Music & Sound

Track 1 "Harvestfall": melancholic, rustic, quiet, subtle unease. Track 2 "The Mine": rhythmic, bass-heavy, intensifies deeper in. Ambient: wind, machinery, electrical hum, water in pipes, windmills.

## 14. Block List (Textures)

| Group | Block | Notes |
|---|---|---|
| Buildings | Huge Bell | `huge_bell.bbmodel`, golden |
| Buildings | Rubblestone | `rubblestone_wall.jpg` |
| Buildings | Cellar Bricks | `cellar_bricks.jpg` |
| Buildings | Polished Cellar Bricks | polished variant |
| Energy | Transformer | `transformer.bbmodel` |
| Energy | Spotlight | `spotlight.bbmodel` |
| Energy | Warning Light | `warning_light.bbmodel`, red light |
| Energy | Water Pump | `water_pump.bbmodel` |
| Energy | Pipe Support | `pipe_support.bbmodel` |
| Energy | Pipe Clamp | `pipe_clamp.bbmodel` |
| Energy | Metal Block | rusty |
| Energy | Cable | Redstone-Dust-like, coloured wires |
| Energy | Rusty Metal Grate | |
| Water | Water Pipes | dark metal, rust patches, not fully orange |
| Water | Water Valve | dark handwheel |
| Windmill | Windmill Sail | `windmill_sail.bbmodel` |
| Windmill | Windmill Rotor | 16 × 16 × 16 |
| Decoration | Paper Stack 1–3 | `paper_stack_0..2.bbmodel`, visually distinct |

Existing wooden block set is reused.

## 15. Art Direction

Wood weathered and faded, stone dusty, metal rusty and dark, fabric sun-bleached, paper aged but readable. Follow the `.bbmodel` shapes, not every surface rusty, keep contrast, keep machinery and water system consistent.

## 16. Core Loop

Explore → investigate → collect clues → find the mine → disable the field → enter → explore the facility → fight Obermotz. Cellars and side structures are optional.

## 17. Status

Established: everything in sections 1–16.

Open: code entry interaction, clue distribution, dungeon layout, boss phases, role of drones, functional water system, final structure selection, optional rewards.

---

# Implementation Status (2026-10-22)

| Area | Exists | Missing |
|---|---|---|
| Biome & surface | biome, surface builder, road layer, parched dirt / path / farmland, spent farmland, coarse parched dirt | – |
| Vegetation | mesquite wood set, buffalo / grama grass, sunthorn blossom, hay pile, scorched foliage / mesquite trunk placers | tree stumps, hay bales (vanilla?) |
| Stone | caliche set (cobbled, bricks, mossy, cracked, chiseled, polished), parched plaster | Rubblestone, Cellar Bricks, Polished Cellar Bricks |
| Clues | mailbox (block entity + renderer) | clue items, letters, Pillager drops, keys |
| Cellars | – | Locked Cellar Door, keys, cellar wall |
| Industry | – | Transformer, Cable, Spotlight, Warning Light, Metal Block, Rusty Metal Grate, Energy Field |
| Water | – | Pipes, Support, Clamp, Pump, Valve |
| Windmill | – | Sail, Rotor |
| Decoration | window pane, battered banner | Huge Bell, Paper Stacks |
| Pillagers | battered armor set, attack-animation AI base | red-masked variants, dogs, camps |
| Structures | – | all (farmhouse, barn, windmill, silo, camp, cellar, mine) |
| Mine / Boss | – | everything |
| Sound | sound registry | both tracks, ambient |

Note: "Dried" was renamed to "Parched" and "Dustwatch" to "Battered" in the working tree.

---

# Proposals for Open Points

## Code Entry at the Transformer

Right-clicking opens a small screen with three dials (0–9 each, scrolled), one row per code. A correct row locks in and switches on one of the three warning lights on the transformer. All three green → field drops for this world (saved data), short power-down sound and particles.

- Three codes × three digits keep it feasible to deduce, not to brute-force. A wrong row costs nothing but triggers an alarm sound and spawns nearby Pillagers on a cooldown, so guessing has a price.
- Progress per row is saved, so the player can come back with only one code solved.
- Codes are generated per world from the seed, so guides cannot spoil them. Clue texts are templates with the digits filled in.

## Clue Distribution

Each code has three clue types, two of them are enough:

| Code | Theme | Clue A | Clue B | Clue C |
|---|---|---|---|---|
| 1 – Mains | the farmer's letters | letter in a farmhouse mailbox: "the first two digits are my wedding year…" | photo / note with the year | torn note in a barn |
| 2 – Pump House | the water system | technical note: "pressure setting = valve number" | number stamped on a visible valve | Pillager drop: stolen maintenance log |
| 3 – Mine | the Pillagers | Pillager order with a partly torn code | second half in a camp chest | Obermotz's notebook page in a locked cellar |

That's nine clues plus a contextual letter ("the power company sealed the mine") explaining the field, so ten in total. Pillager drops have a high chance (25%) and are guaranteed from camp captains. A clue already held never drops again.

## Obermotz Boss Fight

Two floors stacked on top of each other. Heavy techno plays for nearby players the whole fight and stops when it ends or everyone leaves.

### Stage 1: The Dancefloor

- 9×9 floor of Dancefloor blocks, Obermotz stands on the middle one and never moves. He only dances.
- Dancefloor block states: `neutral`, `green`, `red`. Obermotz drives them, no block entity per tile.
- At the start he calls two guards. He calls two new guards after every dance round.
- **Dance round** at 75%, 50%, 25% and 0% health:
  - 80 tiles, of which 20 / 15 / 10 / 5 turn green, the rest red. One more green tile per extra player.
  - Tiles blink for 1–2 seconds on the beat before they fire.
  - Red tiles blast hot steam: high damage and launch the player upwards. Never an instant kill, short invulnerability after a hit.
  - Each round fires 3 times with a new layout each time, so you have to find a green tile 3 times.
  - Obermotz takes no damage during a round.
- After the round at 0% he smashes the dancefloor and everyone falls one floor down.

### Stage 2: The Threshing Colossus

A steam golem built from Harvester parts. Obermotz climbs into the cockpit and stays visible. The golem has its own health bar.

- **Heat gauge**: every attack heats it up. When full, it stops for 4–5 seconds, vents steam and opens the boiler hatch on its back. Only then does it take full damage, the front armor barely takes any.
- **Steam valves** on the arena walls: hitting one blasts the golem into overheating straight away.
- **Attacks** land on the beat of the (heavier, muffled) music:

| Attack | Warning | Counter |
|---|---|---|
| Stomp: shockwave ring along the floor | lifts its leg, steam hisses | jump |
| Flail: wide arm swing | twists its torso back | step out, do not block |
| Suction: pulls you into the threshing drum | rotors spin up, particles flow inwards | run against the pull |

- **Armor plates** fall off at 66% and 33%. It gets faster but overheats more often. The plates lie around as cover for a while.
- **Arena**: machine room with pipes, boilers and gears, plus rubble from the dancefloor above.
- **Finale**: at 0% the golem collapses and Obermotz tumbles out of the cockpit. Low health, he can no longer dance and tries to run away.

### Rewards

- Music Disc with the boss track
- Obermotz's banner
- A book with the story of Harvestfall

## Implementation Order

1. Building blocks: Rubblestone, Cellar Bricks, Metal Block, Grate, Paper Stacks, Huge Bell
2. Water system and windmill (model blocks, purely decorative)
3. Cable, Warning Light, Spotlight (redstone-like logic)
4. Clue items + mailbox loot
5. Transformer + Energy Field + code screen
6. Surface structures (farmhouse, barn, windmill, camp, cellar)
7. Pillager variants
8. Mine + Obermotz
