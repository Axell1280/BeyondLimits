# Thermal System - Complete File Map

## Java Source Files

### Block Classes
| File | Lines | Description |
|------|-------|-------------|
| `block/custom/thermal/ThermalPipeBlock.java` | 308 | Pipe connection logic, model data, bracket support |
| `block/custom/thermal/ThermalSiphonDrainBlock.java` | 63 | Drain placement, ticker delegation |
| `block/custom/thermal/ThermalOutflowBlock.java` | 63 | Outflow placement, ticker delegation |
| `block/custom/thermal/conductor/ThermalConductorBlock.java` | 76 | Conductor block, hazard passthrough, PHASE state |

### Block Entity Classes
| File | Lines | Description |
|------|-------|-------------|
| `block/entity/thermal/ThermalPipeBlockEntity.java` | 84 | Pipe buffer, model data provider |
| `block/entity/thermal/ThermalSiphonDrainBlockEntity.java` | 368 | **Main network brain** - graph traversal, flow calc, fluid transfer |
| `block/entity/thermal/ThermalOutflowBlockEntity.java` | 158 | Outflow buffer, fluid ejection, world dumping |
| `block/custom/thermal/conductor/ThermalConductorBlockEntity.java` | 119 | Temperature tracking, NBT sync, goggle tooltip |

### Conductor Subsystem
| File | Lines | Description |
|------|-------|-------------|
| `conductor/ConductorPhase.java` | 22 | Phase enum: IDLE, HEAT_1, HEAT_2, HEAT_3, SUPERHEAT |
| `conductor/state/ConductorPhaseStateMachine.java` | 43 | Phase evaluation + world state update (UNUSED) |
| `conductor/heat/ConductorHeatHandler.java` | 21 | Basin heating stub (UNUSED) |
| `conductor/hazard/ConductorHazardSystem.java` | 60 | Contact damage, melting, explosion (MOSTLY UNUSED) |
| `conductor/client/ConductorGogglesProvider.java` | 33 | Goggles HUD tooltip formatting |

### Client
| File | Lines | Description |
|------|-------|-------------|
| `client/model/ThermalPipeBakedModel.java` | 96 | Custom baked model for dynamic pipe rendering |
| `client/event/ThermalPipeClientEvents.java` | 66 | Model registration event handlers |

### Registration
| File | Lines | Description |
|------|-------|-------------|
| `block/ModBlocks.java` | 206 | Block registration (lines 28-46) |
| `block/ModBlockEntities.java` | 113 | Block entity registration (lines 32-50) |
| `item/Moditems.java` | 230 | Item registration (lines 149-159) |

### Existing Spec
| File | Lines | Description |
|------|-------|-------------|
| `conductor/conductor.md` | 84 | Internal conductor spec (sections 1-2) |

---

## Resource Files

### Blockstates (4 files)
| File | Format |
|------|--------|
| `blockstates/thermal_pipe.json` | Multipart (30 entries) |
| `blockstates/thermal_siphon_drain.json` | Variants (6 entries: N/S/E/W/up/down) |
| `blockstates/thermal_outflow.json` | Variants (6 entries: N/S/E/W/up/down) |
| `blockstates/thermal_conductor.json` | Variants (20 entries: 4 facing x 5 phase) |

### Block Models
| Directory | Count | Description |
|-----------|-------|-------------|
| `models/block/thermal_pipe/` | 39+ | Casing, core_x/y/z, 30 directional, 6 rims, 6 rim_connectors, 6 connections, 6 drains |
| `models/block/thermal_siphon_drain/` | 6 | 4 directional + 1 up-facing + 1 item |
| `models/block/thermal_outflow/` | 6 | 4 directional + 1 up-down + 1 item |
| `models/block/thermal_conductor/` | 5 | idle, heat_1, heat_2, heat_3, superheat |

### Item Models (4 files)
| File | Status |
|------|--------|
| `models/item/thermal_pipe.json` | Complete |
| `models/item/thermal_siphon_drain.json` | Exists |
| `models/item/thermal_outflow.json` | Exists |
| `models/item/thermal_conductor.json` | Exists |

### Textures
| File | Description |
|------|-------------|
| `textures/block/thermal_pipes.png` | Pipe base texture |
| `textures/block/thermal_pipes_connected.png` | Pipe connected texture |
| `textures/block/thermal_outflow.png` | Outflow texture |
| `textures/block/thermal_conductor_1.png` | Conductor face texture 1 |
| `textures/block/thermal_conductor_2.png` | Conductor face texture 2 |
| `textures/block/conductor/thermal_conductor_idle.png` | Phase: idle |
| `textures/block/conductor/thermal_conductor_1.png` | Phase: heat_1 |
| `textures/block/conductor/thermal_conductor_2.png` | Phase: heat_2 |
| `textures/block/conductor/thermal_conductor_3.png` | Phase: heat_3 |
| `textures/block/conductor/thermal_conductor_4.png` | Phase: superheat |

### Lang Entries
```
"block.createbeyondlimits.thermal_pipe": "Thermal Pipe"
"block.createbeyondlimits.thermal_conductor": "Thermal Conductor"
"block.createbeyondlimits.thermal_outflow": "Thermal Outflow"
"block.createbeyondlimits.thermal_siphon_drain": "Thermal Siphon Drain"
```

### Data Files
- **Recipes:** NONE (no crafting recipes exist)
- **Tags:** NONE
- **Loot Tables:** Not checked (likely exist from block registration)
