# Thermal Heating Core System - Overview

**Mod:** Beyond Limits (createbeyondlimits)  
**Minecraft Version:** 1.21.1 (NeoForge)  
**Spec Version:** v2.0.0  
**Documentation Date:** 2026-09-05  

---

## System Summary

The Thermal Heating Core is a fluid-based heat transport network that bypasses Create's pressure limits. It consists of 4 blocks:

| Block | Role | Registry Name |
|-------|------|---------------|
| Thermal Pipe | Passive fluid transport | `thermal_pipe` |
| Thermal Siphon Drain | Fluid intake from world/sources | `thermal_siphon_drain` |
| Thermal Outflow | Fluid discharge back to world/tanks | `thermal_outflow` |
| Thermal Conductor | Heat utility (basin heating, hazards, light) | `thermal_conductor` |

## Registration

All 4 blocks are registered in:
- **Blocks:** `net.axell.createbeyondlimits.block.ModBlocks`
- **Block Entities:** `net.axell.createbeyondlimits.block.ModBlockEntities`
- **Items:** `net.axell.createbeyondlimits.item.Moditems` (lines 149-159)

All blocks use `BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion()`.

## File Paths (Source)

```
src/main/java/net/axell/createbeyondlimits/
  block/
    ModBlocks.java                          # Block registration
    ModBlockEntities.java                   # Block entity registration
    custom/thermal/
      ThermalPipeBlock.java                 # Pipe block logic
      ThermalSiphonDrainBlock.java          # Drain block logic
      ThermalOutflowBlock.java              # Outflow block logic
      conductor/
        ThermalConductorBlock.java          # Conductor block
        ThermalConductorBlockEntity.java    # Conductor tile entity
        ConductorPhase.java                 # Phase enum (IDLE, HEAT_1-3, SUPERHEAT)
        state/
          ConductorPhaseStateMachine.java   # Phase evaluation logic
        heat/
          ConductorHeatHandler.java         # Basin heating integration
        hazard/
          ConductorHazardSystem.java        # Contact damage, melting, explosion
        client/
          ConductorGogglesProvider.java     # Engineer's Goggles HUD
        conductor.md                        # Internal spec document
    entity/thermal/
      ThermalPipeBlockEntity.java           # Pipe tile entity
      ThermalSiphonDrainBlockEntity.java    # Drain tile entity (main network brain)
      ThermalOutflowBlockEntity.java        # Outflow tile entity
  client/
    model/ThermalPipeBakedModel.java        # Custom baked model for pipe rendering
    event/ThermalPipeClientEvents.java      # Model registration events
```

## File Paths (Resources)

```
src/main/resources/assets/createbeyondlimits/
  blockstates/
    thermal_pipe.json          # Multipart pipe blockstate
    thermal_siphon_drain.json  # Variant-based drain blockstate
    thermal_outflow.json       # Variant-based outflow blockstate
    thermal_conductor.json     # Variant-based conductor blockstate (facing x phase)
  models/block/
    thermal_pipe/              # 39+ models (casing, rims, connections, directional)
    thermal_siphon_drain/      # 6 models (4 horizontal + up/down + item)
    thermal_outflow/           # 6 models (4 horizontal + up-down + item)
    thermal_conductor/         # 5 models (idle, heat_1, heat_2, heat_3, superheat)
  models/item/
    thermal_pipe.json
    thermal_siphon_drain.json
    thermal_outflow.json
    thermal_conductor.json
  textures/block/
    thermal_pipes.png
    thermal_pipes_connected.png
    thermal_outflow.png
    thermal_conductor_1.png
    thermal_conductor_2.png
    conductor/
      thermal_conductor_idle.png
      thermal_conductor_1.png
      thermal_conductor_2.png
      thermal_conductor_3.png
      thermal_conductor_4.png
```

## Network Architecture

The system uses a **centralized drain-as-controller** pattern:
1. **ThermalSiphonDrainBlockEntity** acts as the network brain
2. On each server tick, it traverses the pipe graph via BFS (`traverseGraph()`)
3. It discovers conductors and outflows along the path
4. It pushes fluid from source -> outflow's internal buffer
5. It sets conductor states (fluid + flow%) during traversal
6. Ghost states on disconnected conductors are cleared each tick

There is **no separate ThermalNetworkGraph class** - all graph traversal is embedded in the drain's block entity.
