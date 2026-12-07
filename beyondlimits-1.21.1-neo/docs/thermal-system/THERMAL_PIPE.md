# Thermal Pipe

**Registry Name:** `thermal_pipe`  
**Block Class:** `ThermalPipeBlock.java` (308 lines)  
**Block Entity:** `ThermalPipeBlockEntity.java` (84 lines)  
**Path:** `src/main/java/net/axell/createbeyondlimits/block/custom/thermal/ThermalPipeBlock.java`

---

## Plan Spec

- **Role:** Passive thermal fluid transport bypassing Create's pressure limits
- **Base Material:** Galvanized Iron Sheets

## Implementation Analysis

### Block Properties
- Extends `PipeBlock` with 4/16 (0.25) pixel thickness
- Implements `SimpleWaterloggedBlock`, `IWrenchableWithBracket`, `EncasableBlock`, `TransformableBlock`, `IBE<ThermalPipeBlockEntity>`
- Blockstate properties: `NORTH, EAST, SOUTH, WEST, UP, DOWN, WATERLOGGED`
- Occlusion box: 4x4x4 to 12x12x12 (central cube)

### Connection Logic (`canConnectTo`)
The pipe connects to:
1. **Other Thermal Pipes** - always
2. **Thermal Siphon Drain** - only from the drain's back output port (opposite of FACING)
3. **Thermal Outflow** - only to the outflow's back input port (opposite of FACING)
4. **Thermal Conductor** - perpendicular to the conductor's FACING direction (N/S facing connects E/W, E/W facing connects N/S)

### Visual System
- **Casing:** Drawn on 3+ way junctions (T-pipes, 4-ways)
- **Rims:** Drawn on open ends that don't connect to another pipe
- **Rim Connectors:** Drawn behind rims when not a straight pipe
- **Connections:** Drawn between straight pipe segments
- Uses custom `ThermalPipeBakedModel` for dynamic model composition

### Block Entity
- `ThermalPipeBlockEntity` extends `SmartBlockEntity`
- Contains a 1000mB `FluidTank` internal buffer
- `getFluidHandler()` returns the tank only for open directions (matching `isOpenAt`)
- Provides model data for the baked model system (rims, connectors, connections, casing)
- Has `BracketedBlockEntityBehaviour` for Create bracket support

### Network Integration
- On `onRemove`, triggers `blockUpdated` on all 6 neighbors for instant network invalidation
- This is the pipe's main role in the network: **signal propagation on break**

### Placement
- `getStateForPlacement` uses `updateBlockState` to auto-connect to neighbors
- `updateShape` handles neighbor changes and forces model data invalidation on client

## Flaws & Gaps

| # | Issue | Severity | Details |
|---|-------|----------|---------|
| 1 | **No recipes implemented** | HIGH | No crafting/smithing recipes exist in `data/` directory |
| 2 | **Internal buffer unused in network flow** | LOW | The 1000mB FluidTank exists but the network graph traversal in the drain doesn't push fluid through pipe buffers - it pushes directly from source to outflow |
| 3 | **No pressure/temperature mechanics** | MEDIUM | The pipe is purely a connection topology marker; it doesn't independently track fluid, temperature, or flow |
| 4 | **Conductor connection logic is asymmetric** | INFO | Pipe->Conductor works via perpendicular alignment, but the conductor's own traversal in the drain checks `entryDir` against the conductor's facing - this is correct but non-obvious |
