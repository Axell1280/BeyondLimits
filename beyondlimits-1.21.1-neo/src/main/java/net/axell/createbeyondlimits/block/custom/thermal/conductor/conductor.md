# ========================================================
# SECTION 1: FUNCTIONAL & FEATURE SPECIFICATION
# ========================================================

# 1. Overview & Core Mechanics
* **Core Purpose**: The centerpiece utility block in the thermal siphon network. It converts internal lava flow into heat for Create components (e.g., Mechanical Basins), emits light, and impacts surrounding entities/blocks.
* **Fluid Reactivity**:
    * **Lava**: Fully drives thermal output, gauge visual phases, environmental hazards, and basin heating.
    * **Water**: Non-functional in v2.0.0. Forces the conductor into a dormant, inactive state with 0% flow and 25°C room temp.

# 2. Visual Phases & Gauge Display
Uses horizontal `FACING` orientation and a 5-stage `PHASE` state driven strictly by fluid identity and calculated flow rate:
* **idle**: Disconnected, empty, or Water | Flow = 0% | Temp = 25°C (Dot 1) | Both flow indicator lights off.
* **heat_1**: Lava | Flow 1%–50% | Temp = 50°C (Dot 2) | 1st flow bulb half-filled.
* **heat_2**: Lava | Flow 51%–100% | Temp = 100°C (Dot 3) | 1st flow bulb full | **Contact Burn Hazard Active**.
* **heat_3**: Lava | Flow 101%–150% | Temp = 150°C (Dot 4) | 1st bulb full, 2nd bulb half-filled | **Burn + Ice/Snow Melting Active**.
* **superheat**: Lava | Flow 151%–200% | Temp = 350°C (Dot 5 / Red Zone) | Both bulbs full | **Max Efficiency + Hazards Active**.

# 3. World Interactions & Environmental Rules
* **Mechanical Basin Heating**: When active (`PHASE != idle`), supplies heat to any Create Mechanical Basin directly overhead (`pos.above()`), acting as a Blaze Burner equivalent.
* **Contact Damage**: Inflicts fire damage on entities stepping on or touching the block when internal temperature exceeds 100°C (`heat_2` and higher).
* **Environmental Melting**: Evaluates 5 adjacent sides (North, South, East, West, Down) on a 20-tick interval and converts neighboring Snow or Ice blocks into Water or Air when temp > 100°C.
* **Stall Overheat Explosion**: If Lava is present but flow efficiency drops to 0% (stalled network or dead-end pipe), a 100-tick (5-second) countdown initiates. At 100 ticks, the conductor explodes, destroying the block and spawning a 3x3 fire grid. Countdown resets to 0 if flow restores before 100 ticks.

# 4. Dynamic Flow Mathematics
* **Parallel Junction Splitting**: Incoming flow divides evenly across N child paths ($Flow_{incoming} / N$). Junction nodes explicitly reset the continuous conductor depth counter ($k$) back to 0 for each outgoing branch.
* **Series Flow Degradation**: Consecutive conductors on an unbranched branch line subtract a linear penalty starting at the 2nd conductor ($k \ge 2$):
    * **Low Flow Base ($\le 50\%$)**: Subtracts 10% per additional conductor ($Flow_k = Flow_{base} - (k-1) \times 10\%$).
    * **High / Superheated Base ($> 50\%$)**: Subtracts 15% per extra conductor ($Flow_k = Flow_{base} - (k-1) \times 15\%$).


# ========================================================
# SECTION 2: ADVANCED SYSTEM ARCHITECTURE PLAN (JAVA)
# ========================================================

# 1. Structural Decoupling & Component Overview
To ensure modularity, maintainability, and zero ghost-state bugs, the Conductor system is split across six dedicated classes:
* **ThermalConductorBlock**: Pure presentation layer for collision bounds, orientation placement, and event passthrough.
* **ThermalConductorBlockEntity**: Lightweight data holder managing NBT persistence, capability queries, and lifecycle delegates.
* **ConductorPhaseStateMachine**: Handles state transition logic, state evaluation thresholds, and chunk-re-render minimization.
* **ConductorHazardSystem**: Handles world-ticking hazards (contact burning, 5-direction ice melting, and stall explosion timers).
* **ConductorHeatHandler**: Dedicated bridge integrating with Create's heat capability and Mechanical Basin processing directly overhead.
* **ConductorGogglesProvider**: Encapsulates client-side HUD generation and tooltip formatting for Engineer's Goggles.

# 2. Subsystem Specifications

## A. Core Block & Entity (Data Carrier & Event Passthrough)
* **ThermalConductorBlock**:
    * Registers horizontal `FACING` direction and `PHASE` enum property.
    * Delegates `entityInside` and `stepOn` calls directly to `ConductorHazardSystem`.
    * Overrides block destruction/neighbor update callbacks to trigger graph node invalidation on the global `ThermalNetworkManager`.
* **ThermalConductorBlockEntity**:
    * Stores atomic state data: `currentTemp`, `flowPercentage`, `overheatTicks`, and `activeFluid`.
    * Implements `BlockEntityTicker` to delegate server processing down to `ConductorHazardSystem` and `ConductorHeatHandler`.
    * Serializes/Deserializes state data safely via `saveAdditional` / `loadAdditional`.

## B. ConductorPhaseStateMachine (State Control)
* **Phase Evaluation**: Compares `flowPercentage` and `activeFluid` against phase boundaries (`IDLE`, `HEAT_1`, `HEAT_2`, `HEAT_3`, `SUPERHEAT`).
* **Update Throttle**: Compares proposed phase against current world state; issues `level.setBlock` with flag `3` ONLY when phase actually changes, preventing light lag and chunk rebuild spam.
* **Temperature Interpolator**: Smoothly steps internal temperature toward target phase temp to allow fluid gauge transitions to sync cleanly.

## C. ConductorHazardSystem (World Interactions)
* **Collision Damage Module**: Checks entity list in bounding box during `stepOn` / `entityInside`. If current phase is `HEAT_2` or higher (>100°C), applies fire damage via level damage sources.
* **Environmental Ticker**: Runs every 20 ticks. Scans neighbor offsets (`pos.relative(direction)`) across 5 valid directions. Converts `SnowBlock` and `Ice` into `Water` or `Air` if temp > 100°C.
* **Stall Overheat Controller**: Evaluates flow rate when lava is active. If flow is <= 0%, increments `overheatTicks`. Reaching 100 ticks invokes `level.explode` with `BlockInteraction.DESTROY` and populates a 3x3 fire field via block state sets. Resets counter to 0 instantly if flow becomes positive.

## D. ConductorHeatHandler (Create Capability Integration)
* **Basin Detection**: Queries block directly overhead (`pos.above()`).
* **Heat Level Injection**: Checks Create's heat capability or block heat provider interfaces. Signals active heating (Blaze Burner KINDLED/SEETHING equivalent) when Lava is active, and revokes heating when state is `IDLE`.

## E. ConductorGogglesProvider (HUD Render Subsystem)
* **HUD Formatting**: Implements Create's `IHaveGoggleInformation` interface away from the main block entity logic.
* **Component Pipeline**:
    * **Line 1**: Temperature display (`Temp: X°C`).
    * **Line 2**: Flow efficiency (`Flow: X%`).
    * **Line 3**: Fluid identity (`Fluid: Lava`, `Water`, or `None`).
    * **Line 4 (Conditional)**: Red-formatted warning text (`[WARNING: Surface >100°C - Severe Burn Risk]`) appended strictly when temperature exceeds 100°C.

## F. ThermalNetworkGraph & Invalidation Listener (Global Network)
* **Topology Manager**: Maintains connected graph nodes across Pipes, Drains, Outflows, and Conductors.
* **Node Invalidation Listener**: Listens for `onRemove` / block break events anywhere in the pipe chain. Instantly flags connected components as orphaned/dirty, wiping stale active states (fixing D1/O1 persistent flow bugs).
* **Flow Traversal Pipeline**:
    * **Parallel Branching**: Divides incoming flow by N at multi-pipe junctions and resets continuous conductor depth counter ($k = 0$).
    * **Series Subtraction**: Applies linear flow reduction (-10% low base, -15% high base) for each consecutive conductor along an unbranched route.