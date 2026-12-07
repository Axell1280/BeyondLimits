# Thermal System - Complete Flaws & Issues

## Critical (System Non-Functional)

### 1. Thermal Conductor PHASE Never Updates
**File:** `ThermalConductorBlockEntity.java:35-57`  
**Impact:** The conductor block always renders as IDLE. All visual phases, hazard checks, and environmental effects reference the `PHASE` blockstate property which is never set. The `ConductorPhaseStateMachine` class exists but is never invoked.

**Root cause:** The `tick()` method in `ThermalConductorBlockEntity` calculates temperature but never calls `ConductorPhaseStateMachine.updateWorldState()` to set the block's PHASE property.

**Fix needed:** After temperature calculation in `tick()`, evaluate phase via `ConductorPhaseStateMachine.evaluatePhase()` and call `ConductorPhaseStateMachine.updateWorldState()`.

### 2. Conductor Hazard System Dead Code
**File:** `ConductorHazardSystem.java`  
**Impact:** Three critical methods are never called:
- `tickStallExplosion()` - Overheat explosion doesn't work
- `tickEnvironmentalMelting()` - Ice/snow melting doesn't work
- `handleEntityContact()` - Called from block, but checks PHASE which is always IDLE, so damage never triggers

**Root cause:** The conductor's `tick()` method doesn't delegate to the hazard system or heat handler.

### 3. Basin Heating Not Implemented
**File:** `ConductorHeatHandler.java:10-19`  
**Impact:** The conductor doesn't actually heat Mechanical Basins above it. The method only sends a `blockUpdated` call which doesn't inject heat into Create's system.

**Root cause:** No integration with Create's `HeatedBlockEntity` or similar heat capability interface.

---

## High (Spec Deviation)

### 4. Closed Loop Depletion Not Implemented
**File:** `ThermalSiphonDrainBlockEntity.java`  
**Impact:** The spec says "Closed loops returning to the source pool never deplete it. Open networks slowly consume source blocks." The code always consumes sources regardless of loop topology.

### 5. Temperature Formula Contradicts Spec
**File:** `ConductorPhaseStateMachine.java:28-35` vs `ThermalConductorBlockEntity.java:42`  
**Impact:** Phase state machine targets: IDLE=25, HEAT_1=50, HEAT_2=100, HEAT_3=150, SUPERHEAT=350. Block entity formula: `25 + flow * 2.75` giving 50%=162, 100%=300, 200%=575. Two different temperature models exist.

### 6. No Recipes
**Impact:** None of the 4 thermal blocks have crafting recipes in `data/createbeyondlimits/recipes/`. Players cannot obtain them in survival.

### 7. Water State Not Functional
**File:** `ConductorPhaseStateMachine.java:14`  
**Impact:** Water is treated the same as empty - just sets phase to IDLE. Spec says water should "cool network / prevent heat buildup."

---

## Medium (Behavioral Issues)

### 8. Flow from FluidHandler Always 100%
**File:** `ThermalSiphonDrainBlockEntity.java:82-83`  
**Impact:** When draining from a pipe/tank capability, baseFlow is hardcoded to 100%. The pool-based scaling (25/50/100/200%) only works for in-world fluid blocks.

### 9. Conductor Ghost State Race Condition
**File:** `ThermalSiphonDrainBlockEntity.java:102-110`  
**Impact:** Each drain tracks its own `previousVisitedConductors`. If two drains connect to the same conductor, only the last drain to tick clears it correctly. This could cause stale flow data.

### 10. Source Block Can Be Lost on Fill Failure
**File:** `ThermalSiphonDrainBlockEntity.java:145-160`  
**Impact:** `BucketPickup.pickupBlock()` destroys the source, then `fill()` is called. If fill fails after pickup, the source block is permanently lost. Mitigated by simulate-first check but race conditions are possible.

### 11. Conductor Temperature Not Synced to Blockstate
**File:** `ThermalConductorBlockEntity.java`  
**Impact:** Temperature and flow are synced via NBT, but the PHASE blockstate which drives model selection stays IDLE. Client always sees the idle model regardless of actual temperature.

### 12. No Light Emission Based on Phase
**Impact:** Spec says "radiates orange/red light" but no `lightLevel` property is defined in the block behavior. Conductor never emits light.

---

## Low (Minor Issues)

### 13. Outflow Blockstate Has Unreachable UP Variant
**File:** `blockstates/thermal_outflow.json`  
**Impact:** `facing=up` variant exists but the block only allows DOWN, NORTH, SOUTH, EAST, WEST. The up variant is unreachable dead JSON.

### 14. Outflow HUD Missing Pipeline Status
**Impact:** Spec says "Pipeline Status: Directory Connected OR Dead End Warning" but outflow only shows buffer contents.

### 15. Drain HUD Missing Source Capacity Percentage
**Impact:** Spec says "Source Capacity: X%" but drain HUD only shows Status/Conductors/Fluid name.

### 16. overheatTicks Not Persisted
**File:** `ConductorHazardSystem.java:24`  
**Impact:** The stall explosion counter would reset on chunk load even if it were being called.

### 17. HeatHandler Phase Parameter Mismatch
**File:** `ConductorHeatHandler.java:10`  
**Impact:** Method accepts `ConductorPhase` parameter but block entity tick never passes the actual phase.

### 18. Pipe Internal Buffer Unused
**File:** `ThermalPipeBlockEntity.java:24`  
**Impact:** Each pipe has a 1000mB FluidTank but the network graph traversal pushes fluid directly from drain source to outflow buffer, bypassing pipe buffers entirely.

### 19. item models for drain, outflow, conductor missing proper references
**File:** `models/item/thermal_siphon_drain.json` etc.  
**Impact:** 3 of 4 item models reference "coming soon" per the file list. May cause missing model warnings.

### 20. No Galvanized Iron Sheet or Pipe recipe dependency
**Impact:** Thermal Pipe recipe requires Galvanized Iron Sheet (exists as item) but no recipe to create sheets from the alloy.
