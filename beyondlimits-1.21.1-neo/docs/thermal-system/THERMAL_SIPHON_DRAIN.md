# Thermal Siphon Drain

**Registry Name:** `thermal_siphon_drain`  
**Block Class:** `ThermalSiphonDrainBlock.java` (63 lines)  
**Block Entity:** `ThermalSiphonDrainBlockEntity.java` (368 lines)  
**Path:** `src/main/java/net/axell/createbeyondlimits/block/custom/thermal/ThermalSiphonDrainBlock.java`

---

## Plan Spec

- **Role:** Intake block - siphons fluid from world sources or fluid handlers
- **Placement:** 5 valid orientations (4 sides, bottom face pointing UP)
- **Source Pool Flow:** 1 block = 25% | 2 blocks = 50% | 4 blocks = 100% | 8+ blocks = 200% (Superheated)
- **Depletion Rule:** Closed loops returning to source pool never deplete. Open networks slowly consume source blocks.

## Implementation Analysis

### Block Placement (`getStateForPlacement`)
```java
Direction target = context.getClickedFace().getOpposite();
if (target == Direction.DOWN) {
    target = Direction.UP;
}
```
- Clicking a face places the drain with FACING pointing away from that face
- **BLOCKED:** If you click the top face, FACING becomes UP (correct - drain points into source above)
- **BLOCKED:** If you click the bottom face, FACING becomes DOWN which is then forced to UP
- **Issue:** The plan says "bottom face pointing UP" meaning the drain should be placeable on the bottom of a pool. The code forces DOWN->UP, but the spec says 5 orientations (4 sides + bottom). The code allows UP, NORTH, SOUTH, EAST, WEST = 5 orientations. This matches.

### Flow Calculation

#### Source Detection
Two paths:
1. **IFluidHandler capability** (pipes, tanks): Drains 100mB/tick simulation, gets fluid type, sets `baseFlow = 100`
2. **In-world fluid sources**: Counts connected source blocks via BFS, maps to flow%

#### Pool Counting (`countConnectedSources`)
- BFS from target position, counts adjacent source blocks of same fluid type
- Max search: 8 blocks visited
- Counts the starting position too

#### Flow Mapping (`calculateBaseFlowFromPool`)
```
8+ sources -> 200%
4-7 sources -> 100%
2-3 sources -> 50%
1 source -> 25%
0 sources -> 0%
```

### Network Traversal (`traverseGraph`)
BFS-based graph traversal with:
- **Max depth:** 64 nodes
- **Parallel splitting:** Flow divides equally at junctions (`branchFlow = currentFlow / n`)
- **Conductor depth reset:** When splitting at a junction, `branchDepth` resets to 0
- **Series degradation:** Applied at conductors (k >= 2):
  - Low flow (<=50%): -10% per conductor
  - High flow (>50%): -15% per conductor

### Fluid Transfer
1. If source has IFluidHandler: drain -> fill outflow buffer
2. If in-world source: `BucketPickup.pickupBlock()` -> fill outflow buffer (1000mB)
3. Outflow buffer capacity: 1000mB

### Ghost State Clearing
Each tick, conductors visited in previous tick but not current tick get `setNetworkState(EMPTY, 0)` - this prevents stale flow data on disconnected conductors.

### Status System
```java
enum StatusReason { ACTIVE, NO_SOURCE, NO_OUTFLOW, OUTPUT_FULL }
```
- `ACTIVE`: Successfully siphoning
- `NO_SOURCE`: No fluid source at target
- `NO_OUTFLOW`: No Thermal Outflow found in network
- `OUTPUT_FULL`: Outflow's buffer is full

### Engineer's Goggles HUD
Shows: Status, Conductors (Yes/No), Siphoning fluid name (when active), or Status + Reason (when inactive).

## Flaws & Gaps

| # | Issue | Severity | Details |
|---|-------|----------|---------|
| 1 | **Closed loop depletion not implemented** | HIGH | Spec says "Closed loops returning to the source pool never deplete it. Open networks slowly consume source blocks." The code always picks up source blocks or drains from handlers. There is no open/closed loop detection. |
| 2 | **Flow from IFluidHandler hardcoded to 100%** | MEDIUM | When draining from a capability (pipe/tank), baseFlow is always 100 regardless of how many sources the handler represents. The pool-based flow scaling only works for in-world fluid blocks. |
| 3 | **Outflow buffer always 1000mB** | LOW | The outflow buffer is fixed. If the outflow can't eject fast enough, the drain will stall with OUTPUT_FULL. No backpressure flow reduction. |
| 4 | **No recipe implemented** | HIGH | 4x Galvanized Iron Sheet + 1x Thermal Pipe recipe not in data/ |
| 5 | **Conductor ghost clearing is drain-scoped** | MEDIUM | Each drain tracks its own `previousVisitedConductors`. If two drains connect to the same conductor, only the last drain to tick will correctly clear it. Race condition possible. |
| 6 | **Fluid consumed even when buffer full** | MEDIUM | `BucketPickup.pickupBlock()` destroys the source block, then checks if fill succeeded. If fill fails after pickup, the source block is lost. (Mitigated by the `accepted < WORLD_SOURCE_AMOUNT` check before pickup, but the simulate check could still race.) |
| 7 | **Goggles don't show source capacity %** | LOW | Spec says "Source Capacity: X% (Siphon Drain only)" but the HUD only shows Status/Conductors/Siphoning fluid. No percentage display. |
| 8 | **activeTimer is cosmetic only** | LOW | `activeTimer` keeps the HUD active for 25 ticks after last siphon but doesn't affect actual flow logic. |
