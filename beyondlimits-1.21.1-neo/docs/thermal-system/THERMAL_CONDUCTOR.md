# Thermal Conductor

**Registry Name:** `thermal_conductor`  
**Block Class:** `ThermalConductorBlock.java` (76 lines)  
**Block Entity:** `ThermalConductorBlockEntity.java` (119 lines)  
**Phase Enum:** `ConductorPhase.java` (22 lines)  
**Phase State Machine:** `ConductorPhaseStateMachine.java` (43 lines)  
**Heat Handler:** `ConductorHeatHandler.java` (21 lines)  
**Hazard System:** `ConductorHazardSystem.java` (60 lines)  
**Goggles Provider:** `ConductorGogglesProvider.java` (33 lines)  
**Path:** `src/main/java/net/axell/createbeyondlimits/block/custom/thermal/conductor/`

---

## Plan Spec

- **Role:** Utility block - converts lava flow into heat for Create components
- **Lava State:** Radiates orange/red light, melts snow/ice, heats Mechanical Basins, fire damage >100C
- **Water State:** Cools network, non-functional heating
- **Overheat Explode:** Stalled lava with no valid Outflow builds heat for 5 seconds (100 ticks) -> explosion + 3x3 fire
- **Recipe:** 3x Copper Sheet + 4x Galvanized Iron Sheet + 1x Thermal Pipe + 1x Redstone Dust

## Implementation Analysis

### Block Properties
- Extends `HorizontalDirectionalBlock` (NORTH, SOUTH, EAST, WEST only)
- State properties: `FACING`, `PHASE` (ConductorPhase enum)
- Default state: `FACING=NORTH, PHASE=IDLE`

### ConductorPhase Enum
```java
IDLE("idle"), HEAT_1("heat_1"), HEAT_2("heat_2"), HEAT_3("heat_3"), SUPERHEAT("superheat")
```

### Phase State Machine (`ConductorPhaseStateMachine`)

| Phase | Condition | Target Temp |
|-------|-----------|-------------|
| IDLE | No lava or flow <= 0 | 25C |
| HEAT_1 | Lava, flow 1-50% | 50C |
| HEAT_2 | Lava, flow 51-100% | 100C |
| HEAT_3 | Lava, flow 101-150% | 150C |
| SUPERHEAT | Lava, flow 151%+ | 350C |

**Issue:** The phase state machine is defined but **NOT called from the block entity tick**. The `ThermalConductorBlockEntity.tick()` method calculates temperature independently using a different formula:
```java
int targetTemp = 25 + (int) (flowPercentage * 2.75f);
// 50% = 162C, 100% = 300C, 200% = 575C
```
This contradicts the phase state machine's target temperatures (50, 100, 150, 350). The block state `PHASE` is never updated from the tick - it stays at `IDLE` forever unless externally set.

### Block Entity Tick
```java
public void tick(Level level, BlockPos pos, BlockState state) {
    if (flowPercentage > 0 && activeFluid != Fluids.EMPTY) {
        int targetTemp = 25 + (int) (flowPercentage * 2.75f);
        if (currentTemp < targetTemp) {
            currentTemp = Math.min(targetTemp, currentTemp + 2); // Warm up
        }
    } else {
        if (currentTemp > 25) {
            currentTemp = Math.max(25, currentTemp - 1); // Cool down
        }
    }
}
```
- Temperature ramps up by 2C/tick toward target
- Temperature cools by 1C/tick toward 25C ambient
- **No phase state update** - the PHASE blockstate property is never set by the tick

### Hazard System (`ConductorHazardSystem`)

#### Contact Damage
- Applied when phase is HEAT_2, HEAT_3, or SUPERHEAT
- Deals 2.0F fire damage
- Called from `stepOn` and `entityInside` in the block

#### Stall Overheat Explosion
```java
if (activeFluid == Fluids.LAVA && flowPercentage <= 0) {
    currentOverheatTicks++;
    if (currentOverheatTicks >= 100) {
        level.explode(..., 3.0F, Level.ExplosionInteraction.BLOCK);
        createFireGrid(level, pos);
        return 0;
    }
}
```
- **However:** `tickStallExplosion` is never called from anywhere! The method exists but has no caller.

#### Environmental Melting
```java
if (currentTemp <= 100) return;
// Check 5 directions (N, S, E, W, Down), convert Ice/Snow -> Water
```
- **However:** `tickEnvironmentalMelting` is never called from anywhere! The method exists but has no caller.

### Heat Handler (`ConductorHeatHandler`)
```java
public static void tickBasinHeating(Level level, BlockPos pos, ConductorPhase phase) {
    if (phase == ConductorPhase.IDLE) return;
    BlockPos abovePos = pos.above();
    BlockState stateAbove = level.getBlockState(abovePos);
    if (!stateAbove.isAir()) {
        level.blockUpdated(abovePos, stateAbove.getBlock());
    }
}
```
- Only sends a block update to the block above - doesn't actually inject heat
- **However:** `tickBasinHeating` is also never called from anywhere!

### Goggles Provider
Shows: Temperature (C), Flow (%), Fluid type, Warning if temp > 100C
- Matches spec for HUD content

### Blockstate & Models
- Blockstate JSON has all 5 phases x 4 facings = 20 variants
- Models reference phase-specific textures from `conductor/` directory
- **Issue:** Since PHASE is never updated from IDLE, only the idle model ever renders

## Flaws & Gaps

| # | Issue | Severity | Details |
|---|-------|----------|---------|
| 1 | **PHASE state never updated** | CRITICAL | The ConductorPhaseStateMachine is defined but never called. PHASE stays IDLE forever. No visual phase transitions. |
| 2 | **tickStallExplosion never called** | CRITICAL | Explosion mechanic is dead code. No overheat protection works. |
| 3 | **tickEnvironmentalMelting never called** | HIGH | Ice/snow melting is dead code. |
| 4 | **tickBasinHeating never called** | HIGH | Basin heating is dead code - just sends a block update, doesn't inject heat. |
| 5 | **Temperature formula contradicts phase spec** | HIGH | Block entity uses `25 + flow * 2.75` (linear), spec says phase-based thresholds (50, 100, 150, 350). |
| 6 | **overheatTicks not stored in NBT** | MEDIUM | The stall explosion counter would reset on chunk load even if it were called. |
| 7 | **No light emission based on phase** | MEDIUM | Spec says "radiates orange/red light" but no `lightLevel` property in blockstate. |
| 8 | **Water state not implemented** | MEDIUM | Spec says water "cools network / prevents heat buildup" but the code treats any non-lava as idle. |
| 9 | **No recipe implemented** | HIGH | 3x Copper + 4x Galvanized Iron + 1x Pipe + 1x Redstone recipe not in data/ |
| 10 | **Hazard damage only on HEAT_2+** | LOW | Spec says ">100C" which matches HEAT_2 (100C target), but since PHASE is never set, damage checks against the default IDLE phase and never triggers. Wait - re-reading the code, `handleEntityContact` checks `phase == HEAT_2 \|\| phase == HEAT_3 \|\| phase == SUPERHEAT`. Since PHASE is always IDLE, this never triggers either. So **all hazards are completely non-functional**. |
| 11 | **No gauge/meter animation** | LOW | Spec says "non-animated meters/gauges" but the static Blockbench models are provided. Since PHASE is always IDLE, only one texture shows. |
| 12 | **ConductorTemperature not synced to client properly** | MEDIUM | NBT sync works but the blockstate PHASE which drives model selection is never updated, so client always sees idle model. |
