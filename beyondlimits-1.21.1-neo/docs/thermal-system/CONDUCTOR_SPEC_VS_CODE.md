# Thermal Conductor - Spec vs Code Comparison

## Spec from `conductor.md`

### Section 1: Functional Specification

| Feature | Spec | Code Status |
|---------|------|-------------|
| 5 visual phases (idle, heat_1-3, superheat) | Defined | PHASE never updated from IDLE |
| Phase driven by fluid identity + flow rate | Defined | `evaluatePhase()` exists but is never called |
| Contact burn hazard at HEAT_2+ | Defined | `handleEntityContact()` called but checks PHASE which is always IDLE |
| Environmental melting (5 directions, >100C) | Defined | `tickEnvironmentalMelting()` exists but is never called |
| Stall overheat explosion (100 ticks) | Defined | `tickStallExplosion()` exists but is never called |
| Basin heating (pos.above) | Defined | `tickBasinHeating()` exists but is never called |
| Parallel junction splitting (Flow/N) | Defined | Implemented in drain's `traverseGraph()` |
| Series degradation (-10%/-15%) | Defined | Implemented in drain's `traverseGraph()` |

### Section 2: Architecture Plan

| Component | Spec | Code Status |
|-----------|------|-------------|
| ThermalConductorBlock - presentation layer | Defined | Implemented correctly |
| ThermalConductorBlockEntity - data carrier | Defined | Partially (temp calc works, phase update missing) |
| ConductorPhaseStateMachine - state transitions | Defined | Implemented but never invoked |
| ConductorHazardSystem - world hazards | Defined | Implemented but never invoked |
| ConductorHeatHandler - Create integration | Defined | Stub only (block update, no heat injection) |
| ConductorGogglesProvider - HUD | Defined | Implemented correctly |
| ThermalNetworkGraph - global network | Defined | NOT implemented as separate class; traversal is in drain |

---

## Phase Threshold Comparison

| Phase | Spec Flow Range | Spec Temp | Code Flow Check | Code Temp Target |
|-------|----------------|-----------|-----------------|------------------|
| IDLE | 0% or no lava | 25C | `flow <= 0 \|\| fluid != LAVA` | 25C |
| HEAT_1 | 1-50% | 50C | `flow <= 50` | 50C |
| HEAT_2 | 51-100% | 100C | `flow <= 100` | 100C |
| HEAT_3 | 101-150% | 150C | `flow <= 150` | 150C |
| SUPERHEAT | 151%+ | 350C | `flow > 150` | 350C |

The phase state machine's thresholds are correct per spec. But the block entity uses a completely different formula:
```java
int targetTemp = 25 + (int) (flowPercentage * 2.75f);
// 50% = 162.5C, 100% = 300C, 200% = 575C
```

---

## What Works vs What Doesn't

### Working
- Block placement with horizontal facing
- Block entity creation and NBT persistence
- Temperature variable tracking (internal, not synced to blockstate)
- Goggles HUD tooltip display (shows temp, flow, fluid)
- Phase enum definition and blockstate property
- Phase state machine logic (correct thresholds)
- Hazard system logic (correct damage/melting/explosion logic)
- Heat handler structure (correct position check)

### Broken / Dead Code
- PHASE blockstate is always IDLE
- Visual phase transitions never happen
- All hazards are non-functional
- Basin heating doesn't inject heat
- Temperature formula contradicts spec
- Explosion counter isn't persisted
- No light emission

### Missing
- Integration with Create's heat capability system
- ThermalNetworkGraph as a separate management class
- Node invalidation listener (mentioned in spec Section 2.F)
- Recipe implementation
