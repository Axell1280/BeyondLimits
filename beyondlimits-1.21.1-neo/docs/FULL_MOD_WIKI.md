# Beyond Limits — Full Mod Wiki

> **Mod ID:** `createbeyondlimits`
> **Version:** 2.0.0
> **Minecraft:** 1.21.1 | **NeoForge:** 21.1.230 | **Create:** 6.0.10-280
> **Author:** Axell_2D | **License:** MIT

---

## Table of Contents

1. [Overview](#overview)
2. [Installation & Dependencies](#installation--dependencies)
3. [Creative Tab](#creative-tab)
4. [Blocks](#blocks)
   - [Kinetic Blocks](#kinetic-blocks)
     - [Mechanical Aroma Disperser](#mechanical-aroma-disperser)
     - [Fluid Sprinkler](#fluid-sprinkler)
     - [Mechanical Rotary Joint](#mechanical-rotary-joint)
     - [Mechanical Rotary Union](#mechanical-rotary-union)
   - [Dystheism Blocks](#dystheism-blocks)
     - [Anchor](#anchor)
     - [Intensified Anchor](#intensified-anchor)
     - [Empty Fragrance Casing](#empty-fragrance-casing)
     - [Fragrance of Cinder](#fragrance-of-cinder)
     - [Fragrance of Malice](#fragrance-of-malice)
     - [Fragrance of Bastion](#fragrance-of-bastion)
   - [Nature Blocks](#nature-blocks)
     - [Phosphate Ore](#phosphate-ore)
     - [Deepslate Phosphate Ore](#deepslate-phosphate-ore)
     - [Domesticated Sunflower](#domesticated-sunflower)
   - [Food Blocks](#food-blocks)
     - [Cheese Block](#cheese-block)
     - [Blue Cheese Block](#blue-cheese-block)
     - [Parmesan Cheese Block](#parmesan-cheese-block)
   - [Thermal System (WIP)](#thermal-system-wip)
     - [Thermal Pipe](#thermal-pipe-wip)
     - [Thermal Siphon Drain](#thermal-siphon-drain-wip)
     - [Thermal Outflow](#thermal-outflow-wip)
     - [Thermal Conductor](#thermal-conductor-wip)
5. [Items](#items)
   - [Ingredients](#ingredients)
   - [Totems](#totems)
   - [Food Items](#food-items)
   - [Nature Items](#nature-items)
   - [Block Items](#block-items)
6. [Mechanics](#mechanics)
   - [Soul Link System](#soul-link-system)
   - [Anchor Ritual](#anchor-ritual)
   - [Natural Breeding](#natural-breeding)
   - [Thermal System (WIP)](#thermal-system-mechanics-wip)
7. [Recipes](#recipes)
8. [World Generation](#world-generation)
9. [Advancements](#advancements)
10. [Sounds](#sounds)
11. [Configuration](#configuration)
12. [Commands](#commands)
13. [Technical Details](#technical-details)

---

## Overview

Beyond Limits is an addon for the **Create** mod that adds new mechanical, mystical, and agricultural systems. It expands Create's kinetic network with new machines, introduces a soul-binding fragrance system in the Nether, adds food (cheese), custom totems, and a thermal heating core system (WIP).

**Core Systems:**
- **Kinetic** — Aroma Disperser, Sprinkler, Rotary Joint/Union, Thermal Pipes (WIP)
- **Dystheism** — Anchor ritual, Fragrances, Soul Linking, Intensified Anchor
- **Nature** — Phosphate ore, Domesticated Sunflower
- **Cheese** — Three types of cheese blocks and slices
- **Totems** — Custom effect totems (Speed, Regen, Strength)
- **Ingredients** — Crafting components for Create-style assembly chains

---

## Installation & Dependencies

### Required
| Dependency | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.230 |
| Create | 6.0.10-280 |
| Ponder | 1.0.82 |
| Flywheel | 1.0.6 |
| Registrate | MC1.21-1.3.0+67 |

### Optional / Embedded
| Dependency | Version | Notes |
|---|---|---|
| Fancy Tab Sections | 0.1.2-neoforge | JarJar'd (bundled) |
| JEI | 19.27.0.340 | Compile-only (optional) |
| GeckoLib | 4.8.4 | In libs/ folder |
| Sable | 1.2.2 | In libs/ folder |
| Create Aeronautics | 1.2.1 | In libs/ folder |

### Build
```bash
./gradlew build
```
Java 21 toolchain required.

---

## Creative Tab

The mod registers a single creative tab: **Beyond Limits** (`creativetab.beyond_limits_tab`), subdivided into sections using Fancy Tab Sections:

| Section | Icon | Contents |
|---|---|---|
| Kinetics | `kinetic` | Aroma Disperser, Sprinkler, Rotary Joint, Rotary Union, Thermal components |
| Dystheism | `dystheism` | Fragrances, Intensified Anchor, Empty Fragrance, Anchor |
| Nature | `nature` | Sunflower Seeds, Kernal, Phosphate Ores, Raw Phosphate, Superphosphate |
| Cheesy | `cheese` | Cheese slices (3 types), Cheese blocks (3 types) |
| Sub-Totems | `totem` | Speed, Regen, Strength totems |
| Ingredient | `ingredient` | Galvanized Iron, Nether Star Fragments, Pressure Core, Elytra Piece, Wing, Sheeted items |

Items are also injected into vanilla tabs: Natural Blocks (ores), Ingredients (materials), Food & Drinks (cheese), Tools & Utilities (totems).

---

## Blocks

### Kinetic Blocks

#### Mechanical Aroma Disperser
- **Registry:** `aroma_disperser`
- **Block Class:** `AromaDisperserBlock` extends `HorizontalKineticBlock`
- **Block Entity:** `AromaDisperserBlockEntity` extends `KineticBlockEntity`
- **Properties:** Strength 1.5/2, requires correct tool, light 10, no occlusion, metal sound
- **Rotation Axis:** Y (vertical)
- **Shaft Connection:** Bottom face only
- **Stress Impact:** 4.0 SU

**Behavior:**
- A kinetic machine that spreads potion effects to nearby living entities in range.
- Has 2 internal item slots (left/right). Insert potions via right-click with a PotionItem.
- Right-click empty-hand to retrieve stored potions.
- Dispersal range scales with RPM: `8 + round(RPM / 16)`, capped at 128 blocks.
- At 0 RPM, range is 0 (inactive).
- Effects applied last 5 seconds (100 ticks) per cycle, every 20 ticks (1 second).
- Applies all potion effects from stored potions to all `LivingEntity` instances within range.
- Goggle tooltip shows current range.

**Ponder Scenes:** `aroma_disperser` — Demonstrates setup, potion insertion, RPM-based range.

---

#### Fluid Sprinkler
- **Registry:** `sprinkler`
- **Block Class:** `SprinklerBlock` extends `KineticBlock`
- **Block Entity:** `SprinklerBlockEntity` extends `KineticBlockEntity`, implements `IHaveGoggleInformation`
- **Properties:** Strength 1.5/2, requires correct tool, light 4, no occlusion, metal sound
- **Rotation Axis:** Y (vertical)
- **Shaft Connection:** Bottom face only
- **Render:** `ENTITYBLOCK_ANIMATED` (custom renderer)
- **Fluid Tank:** 1000 mB internal (via Create's `SmartFluidTankBehaviour`, extraction forbidden)

**Behavior:**
- Works with 3 fluid types, each with different effects:
  - **Water** — Irrigation mode: hydrates farmland within radius.
  - **Lava** — Transmutation mode: 2% chance to convert farmland to tuff or granite.
  - **Create Honey** — Accelerated Growth mode: 30% chance per cycle to grow crops.
- Sprinkling radius scales with RPM: `floor(RPM / 8)`, minimum 1 block.
- Fluid cost: 25 mB per sprinkling cycle.
- Cycle interval: `max(5, floor(80 / RPM))` ticks — faster RPM = more frequent cycles.
- Requires a **Mechanical Rotary Joint** or **Mechanical Rotary Union** directly below for fluid + kinetic input.
- Detects connection to rotary block below and triggers `SPRINKLER_CONNECTED` advancement.
- Particle effects: splash (water), lava, falling honey based on fluid type.
- Goggle tooltip shows: fluid type, amount/capacity, mode, working area radius.

**Advancement Triggers:**
- `SPRINKLER_CONNECTED` — When placed above a rotary block
- `SPRINKLER_HYDRATION` — When hydrating farmland with water
- `SPRINKLER_TRANSFORMATION` — When transmuting farmland with lava
- `SPRINKLER_ACCELERATION` — When accelerating crop growth with honey

---

#### Mechanical Rotary Joint
- **Registry:** `rotary_joint`
- **Block Class:** `MechanicalRotaryJointBlock` extends `KineticBlock`, implements `IBE`, `ICogWheel`, `IAxisPipe`
- **Block Entity:** `MechanicalRotaryJointBlockEntity` extends `KineticBlockEntity`
- **Properties:** Strength 1/1.5, requires correct tool, no occlusion, wood sound
- **Rotation Axis:** Y (vertical)
- **Shaft Connection:** Top face only
- **Redstone Output:** Yes (signal strength = `min(15, floor(|speed| / 17) + 1)`)

**Behavior:**
- A specialized junction that simultaneously delivers **kinetic energy** and **fluids** to the block above (typically a Sprinkler).
- **Kinetic Input:** Receives rotational power via **cogwheels** attached to its sides.
- **Fluid Routing:** Pumps fluids vertically. Flow direction depends on rotation:
  - Positive speed (clockwise) → pumps **upward**
  - Negative speed (counter-clockwise) → pumps **downward**
- Fluid pressure: `min(16, |speed| / 16)`.
- Implements `IAxisPipe` for Create's fluid pipe network integration.
- Custom `FluidTransportBehaviour` limits flow to Y-axis only.
- Speed direction changes trigger `FluidPropagator.propagateChangedPipe`.
- Shift+Hover tooltip shows summary and usage info.

---

#### Mechanical Rotary Union
- **Registry:** `rotary_union`
- **Block Class:** `MechanicalRotaryUnionBlock` extends `DirectionalKineticBlock`, implements `IBE`, `IAxisPipe`
- **Block Entity:** `MechanicalRotaryUnionBlockEntity` extends `KineticBlockEntity`
- **Properties:** Strength 1/1.5, requires correct tool, no occlusion, wood sound, horizontal facing (N/S/E/W)
- **Rotation Axis:** Y (vertical)
- **Shaft Connection:** Top, bottom, and perpendicular sides based on facing
- **Wrench Behavior:** Only cycles horizontally (prevents UP/DOWN states)

**Behavior:**
- A mechanical union block that routes both kinetic energy and fluids into the block above.
- **Kinetic Input:** Receives rotational power via **shafts** connected to its bottom or sides.
- **Fluid Routing:** Routes fluids between its facing direction and UP.
  - Positive speed → pumps from facing side → UP
  - Negative speed → pumps from UP → facing side
- Custom `FluidTransportBehaviour` limits flow to facing + UP directions.
- Shift+Hover tooltip shows summary and usage info.

**Shaft connections by facing:**
| Facing | Side Connections |
|---|---|
| NORTH | EAST + WEST |
| EAST | SOUTH + NORTH |
| SOUTH | WEST + EAST |
| WEST | NORTH + SOUTH |
| All | UP + DOWN |

---

### Dystheism Blocks

#### Anchor
- **Registry:** `anchor`
- **Block Class:** `AnchorBlock` extends `BaseEntityBlock`
- **Block Entity:** `AnchorBlockEntity`
- **Properties:** Strength 1.5/3, requires correct tool, no occlusion, anvil sound, map color gray
- **VoxelShape:** 2x0x2 to 14x12x14

**Behavior:**
- Used to initiate the **Anchor Ritual** (transforms into Intensified Anchor).
- Right-click to attempt starting the ritual.
- Requires specific setup (see [Anchor Ritual](#anchor-ritual) section).
- Triggers `RITUAL_STARTED` advancement on successful start.

---

#### Intensified Anchor
- **Registry:** `intensified_anchor`
- **Block Class:** `IntensifiedAnchorBlock` extends `BaseEntityBlock`
- **Block Entity:** `IntensifiedAnchorBlockEntity`
- **Properties:** Strength 1000/12, no occlusion, dynamic shape, netherite sound, light 15, map color purple
- **VoxelShape:** 0x0x0 to 14x21x14

**Behavior:**
- The result of a successful Anchor Ritual.
- **Soul Binding:** Right-click to bind your soul. Only one anchor per player.
- **Soul Bound State:** Once bound:
  - Block becomes **unbreakable** (destroy progress = 0)
  - Explosion resistance becomes **3,600,000** (effectively indestructible)
  - Wrench interaction is locked
  - Attempting to bind elsewhere deals 6 damage (magic)
- **On Placement:** Auto-binds if placed in the Nether by the player.
- **Effects (when bound):**
  - Resistance II (passive)
  - Regeneration II (passive)
  - Lava navigation (swimming in lava with reduced drag)
  - Ghast passivity (ghasts won't target you)
  - Wither immunity
  - Clear lava fog (near plane 4, far plane 24)
- **Removal:** Breaking the anchor removes the soul link.

---

#### Empty Fragrance Casing
- **Registry:** `fragrance`
- **Block Class:** `FragranceBlock` extends `Block`
- **Properties:** Strength 1.5/3, requires correct tool, no occlusion, anvil sound, skylight propagation
- **VoxelShape:** 2x0x2 to 14x10x14

**Behavior:**
- A crafting component and ritual ingredient.
- Used in the Anchor Ritual (2 empty casings + 2 different fragrances in corners).
- Non-functional decorative block on its own.

---

#### Fragrance of Cinder
- **Registry:** `fragrance_cinder`
- **Block Class:** `CinderFragranceBlock` extends `BaseEntityBlock`
- **Block Entity:** `CinderFragranceBlockEntity`
- **Properties:** Strength 3/6, requires correct tool, no occlusion, netherite sound, light 8, nether map color
- **VoxelShape:** 2x0x2 to 14x10x14
- **Soul Link Type:** `"cinder"`

**Behavior:**
- Must be placed in the **Nether**. Placing in Overworld destroys the block.
- **On Placement:** Binds the player's soul to this fragrance type.
- **Soul Link Effects:** Fire Resistance + Haste (applied continuously while linked).
- **Conflict:** If already bound to another fragrance, right-click deals 2 damage as warning.
- **Release:** Break the fragrance block to unbind.
- **Ritual Use:** Can be used as a corner ingredient in the Anchor Ritual.

---

#### Fragrance of Malice
- **Registry:** `fragrance_malice`
- **Block Class:** `MaliceFragranceBlock` extends `BaseEntityBlock`
- **Block Entity:** `MaliceFragranceBlockEntity`
- **Properties:** Strength 3/6, requires correct tool, no occlusion, netherite sound, light 8, nether map color
- **VoxelShape:** 2x0x2 to 14x10x14
- **Soul Link Type:** `"malice"`

**Behavior:**
- Must be placed in the **Nether**.
- **On Placement:** Binds player's soul.
- **Soul Link Effects:** Strength II + Health Boost II.
- Same conflict/release mechanics as other fragrances.

---

#### Fragrance of Bastion
- **Registry:** `fragrance_bastion`
- **Block Class:** `BastionFragranceBlock` extends `BaseEntityBlock`
- **Block Entity:** `BastionFragranceBlockEntity`
- **Properties:** Strength 3/6, requires correct tool, no occlusion, netherite sound, light 8, nether map color
- **VoxelShape:** 2x0x2 to 14x10x14
- **Soul Link Type:** `"bastion"`

**Behavior:**
- Must be placed in the **Nether**.
- **On Placement:** Binds player's soul.
- **Soul Link Effects:** Speed II + Luck.
- **Special:** Piglins won't target you; Piglin Brute damage reduced by 50%.
- Same conflict/release mechanics as other fragrances.

---

### Nature Blocks

#### Phosphate Ore
- **Registry:** `phosphate_ore`
- **Block Class:** `DropExperienceBlock` (vanilla)
- **Properties:** Strength 2.0, requires correct tool, stone sound, drops 2-4 XP

**World Gen:** Spawns in overworld at standard stone layer. Configured in `ore_phosphate.json`.

---

#### Deepslate Phosphate Ore
- **Registry:** `deepslate_phosphate_ore`
- **Block Class:** `DropExperienceBlock` (vanilla)
- **Properties:** Strength 3.0, requires correct tool, deepslate sound, drops 4-8 XP

**World Gen:** Spawns in deepslate layer. Configured in `ore_deepslate_phosphate.json`.

---

#### Domesticated Sunflower
- **Registry:** `domestic_sunflower`
- **Block Class:** `DomesticatedSunflowerBlock` extends `CropBlock`
- **Properties:** Crop-like (strength 0), no occlusion, crop sound
- **Max Age:** 3 (4 growth stages: 0-3)
- **Age Property:** `AGE_3`

**Behavior:**
- A plantable crop grown from Sunflower Seeds.
- **Placement:** Can only be placed on Coarse Dirt or Farmland.
- **Survival Requirements:**
  - Must have open sky above (canSeeSky)
  - Air block directly above
  - Sky light level >= 9 at the block above
- Drops Sunflower Kernal when harvested.
- Seed drop: Sunflower Seeds.

---

### Food Blocks

#### Cheese Block
- **Registry:** `cheese_block`
- **Block Class:** `CheeseBlock` extends `CakeBlock`
- **CheeseType:** `NORMAL`
- **Food Properties:** 2 nutrition, 0.1 saturation modifier (per bite)
- **Bite Stages:** 7 (0-6 bites, then breaks)

**Effects when eaten:**
- Saturation I for 10 seconds

---

#### Blue Cheese Block
- **Registry:** `blue_cheese_block`
- **CheeseType:** `BLUE`
- **Food Properties:** Same as cheese but different effects

**Effects when eaten:**
- Saturation I for 10 seconds

---

#### Parmesan Cheese Block
- **Registry:** `parmesan_cheese_block`
- **CheeseType:** `PARMESAN`
- **Food Properties:** Higher nutrition

**Effects when eaten:**
- Saturation II for 10 seconds
- Resistance II for 10 seconds

---

### Thermal System (WIP)

> **WARNING:** The thermal system is currently **Work In Progress**. All thermal blocks, block entities, recipes, and mechanics described below are subject to change, may be incomplete, and should not be considered final.

#### Thermal Pipe (WIP)
- **Registry:** `thermal_pipe`
- **Block Class:** `ThermalPipeBlock` extends `PipeBlock`, implements `SimpleWaterloggedBlock`, `IWrenchableWithBracket`, `EncasableBlock`, `TransformableBlock`, `IBE<ThermalPipeBlockEntity>`
- **Block Entity:** `ThermalPipeBlockEntity` extends `SmartBlockEntity`
- **Properties:** Copper block properties, no occlusion
- **Default Light:** 0
- **Blast Resistance:** Copper (6.0)
- **Internal Buffer:** 1000 mB FluidTank

**Blockstate Properties:**
- `north`, `east`, `south`, `west`, `up`, `down` (boolean connections)
- `waterlogged` (boolean)

**Behavior:**
- A fluid transport pipe for the thermal system. Extends Create's `PipeBlock` base.
- **Connections:** Auto-connects to adjacent thermal pipes, drain output, outflow input, and conductor perpendicular sides.
- **Waterloggable:** Can be waterlogged.
- **Bracket Support:** Compatible with Create's bracket system.
- **Encasing:** Draws a casing model at 3+ way junctions (T-pipes, 4-ways).
- **Rotation:** Supports Create's `FluidPipeBlockRotation` for contraptions.
- **Render:** Custom baked model (`ThermalPipeBakedModel`) with multipart variants for rim, connector, and connection models.
- **Model Data:** Exposes rim, rim-connector, connection, and casing data for the baked model.

**Connection Rules:**
| Neighbor | Connects When |
|---|---|
| Thermal Pipe | Always |
| Siphon Drain | When `dir == drainFacing` (back output port) |
| Thermal Outflow | When `dir == outflowFacing` (back input port) |
| Thermal Conductor | Perpendicular to conductor facing (N/S facing → E/W connections, E/W facing → N/S connections) |

**Visual Rendering:**
- **Rim:** Drawn on open ends connecting to non-pipe blocks or incompatible blocks.
- **Rim Connector:** Drawn on open ends behind a rim (for visual continuity).
- **Connection:** Drawn on straight pipe segments between two connected pipes.
- **Casing:** Drawn on 3+ way junctions.

---

#### Thermal Siphon Drain (WIP)
- **Registry:** `thermal_siphon_drain`
- **Block Class:** `ThermalSiphonDrainBlock` extends `DirectionalBlock`, implements `EntityBlock`, `IWrenchable`
- **Block Entity:** `ThermalSiphonDrainBlockEntity` extends `BlockEntity`, implements `IHaveGoggleInformation`
- **Properties:** Copper block properties, no occlusion
- **Default Facing:** UP (forced on placement — never faces DOWN)
- **Default Light:** 3
- **Blast Resistance:** Iron (6.0)
- **Ticker:** Server-side only

**Blockstate Properties:**
- `facing` (direction)

**Behavior:**
- The **extractor** of the thermal system. Pulls lava from source blocks or fluid handlers.
- **Placement:** Always faces UP (if clicked face is DOWN, forces UP).
- **Source Detection:**
  - First checks for a `IFluidHandler` capability at the source position (facing side).
  - Falls back to world source block detection (source fluid blocks).
  - Counts connected sources via BFS (max 8 sources).
- **Base Flow Calculation (from pool size):**
  | Pool Size | Base Flow |
  |---|---|
  | 1 | 25% |
  | 2 | 50% |
  | 4 | 100% |
  | 5-7 | 150% |
  | 8+ | 200% |
- **Fluid Transfer:** Drains 1000 mB per outflow target per tick.
- **Closed Loop Detection:** If an outflow's destination points back to the source, fluid is created directly (infinite loop simulation).
- **Client Sync:** Sends block updates on status or flow changes.

**Flow Accumulation (Delta-Propagation BFS):**
- Traverses from the drain's back side through pipes, conductors, and to outflows.
- Tracks total accumulated flow per position.
- When a position's flow increases (e.g., from a merging branch), only the NEW delta propagates forward.
- Correctly handles: parallel splits, parallel merges, series chains, and hybrid topologies.
- Max traversal: 256 steps.

**Conductor Interaction:**
- Pushes effective (post-degradation) flow to each conductor in the network.
- Each conductor receives: fluid type + effective flow percentage.
- Ghost conductors (previously in network, no longer) are reset to empty/0.

**Goggle Tooltip:**
```
    Thermal Siphon Drain
      Status: Active / Inactive
      Reason: [No Source / Dead End / Target Tank Full] (if inactive)
      Source Capacity: X%
```

---

#### Thermal Outflow (WIP)
- **Registry:** `thermal_outflow`
- **Block Class:** `ThermalOutflowBlock` extends `DirectionalBlock`, implements `EntityBlock`, `IWrenchable`
- **Block Entity:** `ThermalOutflowBlockEntity` extends `BlockEntity`, implements `IHaveGoggleInformation`
- **Properties:** Copper block properties, no occlusion
- **Default Facing:** DOWN (forced on placement — never faces UP)
- **Default Light:** 8
- **Blast Resistance:** Iron (6.0)
- **Internal Buffer:** 1000 mB FluidTank
- **Ticker:** Server-side only

**Blockstate Properties:**
- `facing` (direction)

**Behavior:**
- The **diffuser** of the thermal system. Distributes heat to adjacent blocks.
- **Placement:** Always faces DOWN (if clicked face is UP, forces DOWN).
- **Fluid Ejection:**
  1. First tries to push fluid into a `IFluidHandler` at the destination (facing side).
  2. Falls back to world dumping (places source block in air/liquid space) if buffer has >= 1000 mB.
- **Active Timer:** Keeps HUD visible for 25 ticks (1.25 seconds) after each ejection.
- **Client Sync:** Sends block updates on activity changes.

**Goggle Tooltip:**
```
    Thermal Outflow
      Stored: [Fluid Name] (X mB)
      -- or --
      Buffer: Empty
```

---

#### Thermal Conductor (WIP)
- **Registry:** `thermal_conductor`
- **Block Class:** `ThermalConductorBlock` extends `HorizontalDirectionalBlock`, implements `EntityBlock`
- **Block Entity:** `ThermalConductorBlockEntity` extends `BlockEntity`, implements `IHaveGoggleInformation`
- **Properties:** Copper block properties, no occlusion
- **Default Facing:** Player's horizontal opposite
- **Default Light:** 0 (scales with phase)
- **Blast Resistance:** Reinforced (12.0)
- **Ticker:** Server-side only

**Blockstate Properties:**
- `facing` (horizontal direction)
- `phase` (enum: `idle`, `heat_1`, `heat_2`, `heat_3`, `superheat`)
- `blaze` (Create's `BlazeBurnerBlock.HeatLevel`: `none`, `smouldering`, `kindled`, `seething`)

**Phase System:**
| Phase | Fluid | Flow % | Heat Level | Light |
|---|---|---|---|---|
| IDLE | Any | 0 | NONE | 0 |
| HEAT_1 | Lava only | ≤50% | SMOULDERING | 3 |
| HEAT_2 | Lava only | ≤100% | KINDLED | 8 |
| HEAT_3 | Lava only | ≤150% | KINDLED | 12 |
| SUPERHEAT | Lava only | >150% | SEETHING | 15 |

**Temperature Targets:**
| Phase | Target Temp |
|---|---|
| IDLE | 25°C |
| HEAT_1 | 50°C |
| HEAT_2 | 100°C |
| HEAT_3 | 150°C |
| SUPERHEAT | 350°C |

Temperature transitions smoothly (10% lerp per tick).

**Behavior:**
- Receives fluid type and effective flow percentage from the Siphon Drain.
- Phase is evaluated automatically from fluid + flow via `ConductorPhaseStateMachine`.
- **Basin Heating:** The `blaze` blockstate property allows Create basins above to detect heat (via `BlazeBurnerBlock.getHeatLevelOf(state)`).
- **Entity Contact Damage:** Deals 2.0 damage (in fire) at HEAT_2, HEAT_3, and SUPERHEAT phases.
- **Environmental Melting:** At temp > 100°C, melts ice/snow/snow blocks in 5 directions.
- **Stall Explosion:** If lava is present but flow is 0 for 100 ticks → 3x3 explosion + fire grid.
- **NBT Saves:** Temperature, flow, overheat ticks, fluid type (via `BuiltInRegistries.FLUID.getKey()`).

**Goggle Tooltip (via ConductorGogglesProvider):**
```
    Thermal Conductor
      Temp: X°C
      Flow: X%
      Fluid: Lava / Water / None
```

**Series Degradation:**
- Conductor #1 (first in chain): No penalty
- Conductor #2: 1x penalty
- Conductor #3: 2x penalty
- etc. (cumulative from baseFlow, not compounded)
- Low flow (≤50%): -10% per extra conductor
- High/Superheated (>50%): -15% per extra conductor
- Max depth: 10

---

## Items

### Ingredients

| Item | Registry | Stack Size | Rarity | Special |
|---|---|---|---|---|
| Nether Star Fragment | `nether_star_fragment` | 16 | EPIC | Usable item (right-click for buffs, 5 durability) |
| Drained Nether Star Fragment | `drained_nether_star_fragment` | 16 | RARE | Result of using Nether Star Fragment |
| Unstable Quartz | `unstable_quartz` | 1 | RARE | — |
| Incomplete Forged Netherite | `incomplete_forged_netherite` | 1 | — | Fire resistant |
| Pressurized Core | `pressure_core` | 8 | RARE | Grants Speed I but deals 1 heart/sec; fire resistant |
| Incomplete Copper Ingot | `incomplete_copper_piece` | 16 | UNCOMMON | — |
| Galvanized Iron Alloy | `galvanized_iron_alloy` | 1 | UNCOMMON | — |
| Galvanized Iron Sheet | `galvanized_iron_sheet` | 1 | UNCOMMON | — |
| Fabricated Elytra Wing | `fabricated_elytra_piece` | 1 | RARE | — |
| Wing | `wing` | 64 | COMMON | Grants Slow Falling III while held in main hand |
| Fragrance Plate | `sheeted_base` | 1 | — | Crafting component |
| Fragrance Pillar | `sheeted_pillar` | 1 | — | Crafting component |
| Raw Phosphate | `raw_phosphate` | 64 | — | — |
| Superphosphate | `superphosphate` | 64 | — | Acts as bone meal (50% double-application chance) |
| Beyond Limits (Debug) | `beyond_limits` | 1 | — | Debug item |

**Nether Star Fragment Right-Click:**
- Regeneration II (20 seconds)
- Resistance I (5 minutes)
- Fire Resistance (5 minutes)
- Absorption IV (2 minutes)
- Plays `epic_consume` sound
- 5 second cooldown
- Breaks after 5 uses → becomes Drained Nether Star Fragment

**Pressurized Core (inventory tick):**
- Grants Speed I while held in main hand
- Deals 2.0 damage (custom `pressure_core` damage type) every second

**Wing (inventory tick):**
- Grants Slow Falling III while held in main hand

---

### Totems

| Item | Registry | Effect | Particle Color |
|---|---|---|---|
| Totem of Speed | `totem_speed` | Speed II (20s) | Blue (0.3, 0.7, 1.0) |
| Totem of Regeneration | `totem_regen` | Regeneration II (10s) | Pink (1.0, 0.3, 0.8) |
| Totem of Strength | `totem_strength` | Strength II (20s) | Red (1.0, 0.2, 0.2) |

**Properties:** Stack size 1, RARE rarity, fire resistant, enchanted glint

**Behavior:**
- When held in main hand and the player dies, the totem **prevents death**:
  - Sets health to 1
  - Clears all effects
  - Applies the totem's effect
  - Plays totem use sound
  - Spawns colored particle explosion (75 dust + end rod + soul fire flame + enchant particles)
  - Sends `TotemActivatePacket` to client for additional rendering
  - Consumes the item (shrinks by 1)
- Also shows particle effects when dropped as an item entity.

---

### Food Items

| Item | Registry | Nutrition | Saturation | Special Effect |
|---|---|---|---|---|
| Cheese Slice | `cheese_slice` | 6 | 0.6 | Saturation I (10s) |
| Blue Cheese Slice | `blue_cheese_slice` | 8 | 0.6 | Saturation I (10s) |
| Parmesan Slice | `parmesan_slice` | 10 | 0.6 | Saturation II + Resistance II (10s) |
| Sunflower Kernal | `sunflower_kernal` | 2 | 0.2 | — |

All cheese slices are always edible.

---

### Nature Items

| Item | Registry | Notes |
|---|---|---|
| Sunflower Seeds | `sunflower_seed` | Placeable as Domesticated Sunflower crop |

---

### Block Items

All blocks have corresponding block items registered automatically:
- `thermal_pipe`, `thermal_siphon_drain`, `thermal_conductor`, `thermal_outflow`
- `aroma_disperser`, `sprinkler`, `rotary_joint`, `rotary_union`
- `fragrance` (empty), `anchor`, `intensified_anchor`
- `fragrance_cinder`, `fragrance_malice`, `fragrance_bastion`
- `phosphate_ore`, `deepslate_phosphate_ore`
- `cheese_block`, `blue_cheese_block`, `parmesan_cheese_block`
- `domestic_sunflower`

---

### Creative Header Items

6 decorative header items used as section dividers in the creative tab:
- `kinetic_header`, `cheese_header`, `nature_header`, `dystheism_header`, `totem_header`, `ingredient_header`

---

## Mechanics

### Soul Link System

The Soul Link system (stored in `SoulLinkData` SavedData) tracks per-player, per-type block bindings in the Nether.

**Data Structure:**
```
Player UUID → Map<Type(String), Position(BlockPos)>
```

**Supported Types:**
| Type | Source Block | Effects |
|---|---|---|
| `"cinder"` | Fragrance of Cinder | Fire Resistance, Haste |
| `"malice"` | Fragrance of Malice | Strength II, Health Boost II |
| `"bastion"` | Fragrance of Bastion | Speed II, Luck, Piglin passivity, Brute damage halved |
| `"anchor"` | Intensified Anchor | Resistance II, Regeneration II, Lava nav, Ghast passivity, Wither immunity |

**Rules:**
- One link per type per player (placing a second of same type does nothing).
- Cross-type is allowed (can be bound to cinder + anchor simultaneously).
- Breaking the source block removes the link.
- Effects are applied every player tick while in the Nether.
- If the source block is broken, the link is automatically severed with a chat message.

**Persistence:** Stored in world data (`soullinkdata`), survives server restarts.

---

### Anchor Ritual

A multi-phase ritual that transforms an Anchor into an Intensified Anchor.

**Setup Requirements:**
1. Place an **Anchor** at the center.
2. Surround it with a **3x3 ring of Soul Fire** (8 blocks, anchor in center).
3. Place **2 different Fragrances** in opposite corners (at distance 2 from center).
4. Place **2 Empty Fragrance Casings** in the other opposite corners.

**Ritual Phases:**
1. **Phase 1 (20%-40% of duration):** Consumes blocks below corner positions every 40 ticks.
2. **Phase 2 (60%-80% of duration):** Consumes blocks at corner positions every 100 ticks.
3. **Throughout:** Spawns soul dome particles, applies Wither effect + knockback to nearby entities.
4. **Every 1200 ticks:** Small explosion (no block damage).
5. **Completion:** 
   - 5x5 area below becomes bedrock (within radius 2.8)
   - Nearby players get Blindness (7 seconds)
   - Anchor transforms into Intensified Anchor

**Validation:**
- Exactly 8 soul fire blocks in the 3x3 ring (excluding center).
- Exactly 2 different fragrance types in corners.
- Exactly 2 empty fragrance casings in remaining corners.

---

### Natural Breeding

**Configurable via:**
- `enableNaturalBreeding` (default: true)
- `breedingChancePercent` (default: 0.33%)

**Behavior:**
- Every 400 ticks (20 seconds), each animal rolls for breeding.
- If roll succeeds (within percentage), searches for a compatible partner within 8 blocks.
- Requires: both animals of same class, both adults (age 0), neither in love.
- Group size must be 2-16 animals.
- Both animals enter love mode.

**Game Rule:** `doNaturalBreeding` (can be toggled via `/gamerule`).

---

### Thermal System Mechanics (WIP)

> **WARNING:** This section describes the thermal system which is Work In Progress and subject to change.

**Core Loop:**
1. **Siphon Drain** detects lava source (world block or fluid handler).
2. Evaluates source pool size → calculates base flow percentage.
3. Runs delta-propagation BFS through connected pipes and conductors.
4. Pushes fluid into connected **Thermal Outflows** (1000 mB per outflow per tick).
5. Pushes effective flow (post-series-degradation) to each **Thermal Conductor**.
6. Conductor evaluates phase from fluid type + flow percentage.
7. Phase updates blockstate (heat level for Create basin compatibility).
8. Hazard system checks for stall explosion, entity contact, environmental melting.

**Flow Rules:**
- Pipe-to-pipe: splits equally among all open exits (excluding entry).
- Pipe-to-conductor: passes through on perpendicular axis.
- Conductor-to-pipe: exits on perpendicular axis.
- Drain-to-pipe: 100% output (never blocked).
- Outflow: absorbs all incoming flow into internal buffer.

**Series vs Parallel:**
- **Series:** Consecutive conductors degrade flow (cumulative penalty from baseFlow).
- **Parallel:** Flow splits equally among branches, recombines at merge points.
- **Hybrid:** Delta-propagation BFS correctly handles split→merge→series combinations.

---

## Recipes

### Kinetic Crafting

| Recipe | Type | Result |
|---|---|---|
| `aroma_disperser_assembly` | Sequenced Assembly | Mechanical Aroma Disperser |
| `sprinkler/sprinkler` | Crafting | Fluid Sprinkler |
| `sprinkler/rotary_joint` | Crafting | Mechanical Rotary Joint |
| `sprinkler/rotary_union` | Crafting | Mechanical Rotary Union |

### Thermal Crafting (WIP)

| Recipe | Type | Result |
|---|---|---|
| `thermal_pipe` | Shaped Crafting | 4x Thermal Pipe |
| `thermal_siphon_drain` | Shaped Crafting | Thermal Siphon Drain |
| `thermal_outflow` | Shaped Crafting | Thermal Outflow |
| `thermal_outflow_upgrade` | Shaped Crafting | Thermal Outflow (upgrade path) |
| `thermal_conductor` | Shaped Crafting | Thermal Conductor |

### Dystheism Crafting

| Recipe | Type | Result |
|---|---|---|
| `anchor` | Sequenced Assembly | Anchor |
| `fragrance/frangrance` | Crafting | Empty Fragrance Casing |
| `fragrance/cinder` | Crafting | Fragrance of Cinder |
| `fragrance/malice` | Crafting | Fragrance of Malice |
| `fragrance/bastion` | Crafting | Fragrance of Bastion |
| `fragrance/sheeted_base` | Crafting | Fragrance Plate |
| `fragrance/sheeted_pillar` | Crafting | Fragrance Pillar |

### Nature / Processing

| Recipe | Type | Result |
|---|---|---|
| `galvanized_iron_alloy` | Create Mixing (heated) | Galvanized Iron Alloy |
| `galvanized_iron_sheet` | Create Pressing | 2x Galvanized Iron Sheet |
| `iron_stone` | Create Mixing (heated) | 2x Iron Ingot |
| `copper_stone` | Sequenced Assembly | Copper (22%) / Copper Nuggets (53%) / Air (25%) |
| `c_superphosphate` | Create Mixing (heated) | Superphosphate |
| `fragment_crush` | Create Crushing | 4x Nether Star Fragment (90%) |
| `fragment_mill` | Create Milling | 4x Nether Star Fragment (90%) |
| `fragment_drain` | Create Deploying | Nether Star Fragment (from Drained + Blaze Powder) |
| `kernal_crush` | Create Crushing | Sunflower Kernal |
| `kernal_mill` | Create Milling | Sunflower Kernal |
| `dirt_press` | Create Pressing | Dirt |
| `gravel_stone` | Create Pressing | 2x Gravel |
| `coal_smoke` | Smoking | Coal |
| `redstone_blast` | Blasting | Redstone |

### Nether Star / Netherite Chain

| Recipe | Type | Result |
|---|---|---|
| `netherstar_c` | Sequenced Assembly | Nether Star (from Fragment) |
| `netherite_c` | Sequenced Assembly | Netherite Ingot or Scrap (50/50) |
| `diamond_carbon` | Sequenced Assembly | Diamond (25%) or 2x Pressure Core (25%) |

### Food Crafting

| Recipe | Type | Result |
|---|---|---|
| `cheese` | Create Mixing (heated) | Cheese Block |
| `blue_cheese_block` | Create Mixing (heated) | Blue Cheese Block |
| `parmasean` | Create Mixing (heated) | Parmesan Cheese Block |
| `cheese_slice` | Shapeless Crafting | 6x Cheese Slice |
| `blue_cheese_slice` | Shapeless Crafting | 6x Blue Cheese Slice |
| `parmesan_slice` | Shapeless Crafting | 6x Parmesan Slice |

### Elytra Chain

| Recipe | Type | Result |
|---|---|---|
| `m_wing_feather` | Shaped Crafting | Wing |
| `m_c_wing` | Mechanical Crafting | Wing |
| `m_elytrawing_wing` | Shaped Crafting | Fabricated Elytra Piece |
| `c_elytra_wing` | Mechanical Crafting | Fabricated Elytra Piece |
| `m_elytra_wing` | Shaped Crafting | Elytra |
| `m_c_elytra` | Mechanical Crafting | Elytra |
| `c_elytra` | Create Deploying | Elytra |

---

## World Generation

### Ores

| Ore | Dimension | Y Range | Vein Size | Frequency |
|---|---|---|---|---|
| Phosphate Ore | Overworld | Standard stone layer | Standard | Configured in `ore_phosphate.json` |
| Deepslate Phosphate Ore | Overworld | Deepslate layer | Standard | Configured in `ore_deepslate_phosphate.json` |

Both ores are registered via NeoForge biome modifiers:
- `add_surface_phosphate.json` — Adds to overworld biomes
- `add_deepslate_phosphate.json` — Adds to overworld biomes (deepslate)

Requires correct tool (iron+) for drops.

### Loot Tables

| Source | Drop |
|---|---|
| Phosphate Ore | Raw Phosphate + XP (2-4) |
| Deepslate Phosphate Ore | Raw Phosphate + XP (4-8) |
| Evoker | Has chance to drop Totems |
| Witch | Has chance to drop items |
| Simple Dungeon | Custom loot pool |

---

## Advancements

### Beyond Limits (Main Tab)

| Advancement | Trigger | Description |
|---|---|---|
| Root | — | Entry point |
| Dairy | First cheese | Cheese introduction |
| Advancing | Second cheese | Cheese progression |
| Advancing Again | Third cheese | All cheeses |
| Overdose | Too much cheese | Cheese excess |

### Kinetic

| Advancement | Trigger | Description |
|---|---|---|
| Hydration | Sprinkler + water | First sprinkler use |
| Transformation | Sprinkler + lava | Lava transmutation |
| Acceleration | Sprinkler + honey | Crop acceleration |
| Complexity | Rotary Joint/Union | Mechanical complexity |
| Mechanical Aroma Disperser | Build disperser | Aroma disperser crafting |

### Materials

| Advancement | Trigger | Description |
|---|---|---|
| Nether Star Fragment | Obtain fragment | Material discovery |
| Phosphate Powder | Obtain phosphate | Nature material |
| Sub-Totems | Craft any totem | Totem crafting |

### Path of Dystheism

| Advancement | Trigger | Description |
|---|---|---|
| Root | — | Dystheism entry |
| Descension | — | Dystheism progression |
| Transformation | — | Anchor ritual |
| Fragrance of Cinder | Place cinder | Cinder binding |
| Fragrance of Malice | Place malice | Malice binding |
| Fragrance of Bastion | Place bastion | Bastion binding |
| Intensified Claim | Bind to intensified anchor | Full anchor binding |

### Custom Criteria

| Criterion | ID | Type |
|---|---|---|
| Ritual Started | `ritual_started` | `RitualStartedTrigger` |
| Anchor Claimed | `anchor_claimed` | `AnchorClaimedTrigger` |
| Sprinkler Connected | `sprinkler_connected` | `SimpleTrigger` |
| Sprinkler Hydration | `sprinkler_hydration` | `SimpleTrigger` |
| Sprinkler Transformation | `sprinkler_transformation` | `SimpleTrigger` |
| Sprinkler Acceleration | `sprinkler_acceleration` | `SimpleTrigger` |

---

## Sounds

| Sound Event | ID | Usage |
|---|---|---|
| Signal Massage | `signal_massage` | Music disc |
| Epic Consume | `epic_consume` | Nether Star Fragment use |
| Aroma Step | `aroma_step` | Aroma block step sound |
| Aroma Aura | `aroma_aura` | Ambient aroma effect |
| Aroma Place | `aroma_place` | Aroma block placement |
| Aroma Break | `aroma_break` | Aroma block breaking |
| Aroma Core | `aroma_core` | Core interaction |
| Aroma Ambient | `aroma_ambient` | Ambient sound |

---

## Configuration

File: `createbeyondlimits-common.toml`

### Animal Mechanics
| Config | Type | Default | Range | Description |
|---|---|---|---|---|
| `enableNaturalBreeding` | Boolean | true | — | Enable natural animal breeding |
| `breedingChancePercent` | Double | 0.33 | 0-100 | % chance per 20s for breeding |

### Fragrance System
| Config | Type | Default | Range | Description |
|---|---|---|---|---|
| `rebindDamage` | Integer | 2 | 0-20 | Damage when rebinding fragrance |

### Anchor Ritual
| Config | Type | Default | Range | Description |
|---|---|---|---|---|
| `particleMultiplier` | Integer | 1 | 1-20 | Ritual particle density multiplier |
| `ritualDurationTicks` | Integer | 6000 | 1200-72000 | Ritual duration (20 ticks/sec) |

---

## Commands

### `/beyondlimits breedingFrequency <value>`
- **Permission:** Level 2 (op)
- **Description:** Changes the breeding chance value at runtime.
- **Example:** `/beyondlimits breedingFrequency 100` → Breeding chance is now 1 in 100

---

## Technical Details

### Registry System
- Uses NeoForge `DeferredRegister` for blocks, items, block entities, sounds, criteria, and creative tabs.
- Blocks: `DeferredRegister.Blocks`
- Items: `DeferredRegister.Items`
- Block Entities: `DeferredRegister<BlockEntityType<?>>`
- Sounds: `DeferredRegister<SoundEvent>`
- Criteria: `DeferredRegister<CriterionTrigger<?>>`
- Creative Tabs: `DeferredRegister<CreativeModeTab>`

### Capability Registration
Fluid handler capabilities registered for:
- `ThermalSiphonDrainBlockEntity` — `getFluidHandler(side)`
- `ThermalOutflowBlockEntity` — `getFluidHandler(side)`
- `ThermalPipeBlockEntity` — `getFluidHandler(side)`

### Client/Server Split
- **Client:** `BeyondLimitsClient` (config screen), `CBLPartialModels` (partial models), `ThermalPipeClientEvents` (model registration), `ThermalPipeBakedModel` (custom rendering), `AromaDisperserRenderer`, `SprinklerRenderer`, `MechanicalRotaryJointRenderer`, `MechanicalRotaryUnionRenderer`
- **Server:** `ModEvents` (game events), `ModCapabilities` (capability registration)

### Mixins
- `CreativeModeTabMixin` / `CreativeModeTabAccessor` — Creative tab modifications
- `CreativeModeInventoryScreenMixin` / `ItemPickerMenuMixin` — Client GUI modifications

### Ponder Scenes
- `bastion` — Bastion fragrance tutorial
- `malice` — Malice fragrance tutorial
- `cinder` — Cinder fragrance tutorial
- `int_anch` — Anchor ritual tutorial
- `aroma_disperser` — Aroma disperser setup
- `sprinkler_1_water` — Water sprinkler
- `sprinkler_2_lava` — Lava sprinkler
- `sprinkler_3_honey` — Honey sprinkler

### Data Files
- **Blockstates:** 21 files (including thermal_pipe with 30 multipart variants)
- **Block Models:** ~145 files
- **Item Models:** ~71 files
- **Recipes:** 47 files
- **Loot Tables:** 18 files
- **Advancements:** 23 files
- **Tags:** 12 files (block mineable, item tags, biome tags)
- **World Gen:** 4 files (configured + placed features)
- **Biome Modifiers:** 3 files
- **Damage Types:** 1 file (`pressure_core`)
- **Animations:** 4 files (fragrance/intensified anchor)
- **Textures:** ~130 files (block + item + GUI)
- **Sounds:** 1 OGG file + sounds.json

### Localization
- Primary: `en_us.json` (151 keys)
- Secondary: `ar_sa.json` (Arabic)
