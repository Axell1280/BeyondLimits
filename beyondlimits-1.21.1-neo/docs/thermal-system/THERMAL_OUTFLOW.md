# Thermal Outflow

**Registry Name:** `thermal_outflow`  
**Block Class:** `ThermalOutflowBlock.java` (63 lines)  
**Block Entity:** `ThermalOutflowBlockEntity.java` (158 lines)  
**Path:** `src/main/java/net/axell/createbeyondlimits/block/custom/thermal/ThermalOutflowBlock.java`

---

## Plan Spec

- **Role:** Discharge block - dumps fluid back into the world to complete the circuit
- **Placement:** 5 valid orientations (4 sides, top face pointing DOWN)
- **Recipes:** Direct (4x Mesh + 4x Galvanized Iron Sheet + 1x Thermal Pipe) or Upgrade (4x Mesh + 1x Thermal Siphon Drain)

## Implementation Analysis

### Block Placement (`getStateForPlacement`)
```java
Direction target = context.getClickedFace();
if (target == Direction.UP) {
    target = Direction.DOWN;
}
```
- Clicking a face places with FACING pointing toward that face
- **BLOCKED:** Clicking top face forces FACING to DOWN (outflow points down = correct for top-mounted discharge)
- Allows 5 orientations: DOWN, NORTH, SOUTH, EAST, WEST

### Block Entity
- `ThermalOutflowBlockEntity` extends `BlockEntity` (not SmartBlockEntity)
- Contains 1000mB `FluidTank` internal buffer
- Implements `IHaveGoggleInformation`

### Server Tick Logic
1. Decrements `activeTimer` (cosmetic HUD timer)
2. If buffer empty, return
3. **Target Container Ejection:** Tries to fill an `IFluidHandler` at `pos.relative(facing)`
4. **World Dumping Fallback:** If buffer has >= 1000mB and target is air or liquid, places a fluid source block

### Fluid Handler Exposure
```java
public IFluidHandler getFluidHandler(@Nullable Direction side) {
    Direction facing = getBlockState().getValue(ThermalOutflowBlock.FACING);
    if (side == null || side == facing.getOpposite()) {
        return internalBuffer;
    }
    return null;
}
```
- Only exposes the back side (opposite of FACING) to external handlers
- This means the drain pushes fluid into the outflow's buffer via the back port

### Engineer's Goggles HUD
Shows: Block name + Stored fluid name and amount, or "Buffer: Empty"

## Flaws & Gaps

| # | Issue | Severity | Details |
|---|-------|----------|---------|
| 1 | **No recipes implemented** | HIGH | Both recipes (direct + upgrade) not in data/ |
| 2 | **Blockstate doesn't use FACING for up/down variants properly** | LOW | `thermal_outflow.json` has `facing=up` and `facing=down` but the block only allows DOWN, NORTH, SOUTH, EAST, WEST orientations (no UP). The `facing=up` variant is unreachable. |
| 3 | **No backpressure flow reduction** | MEDIUM | When buffer is full, the drain gets `OUTPUT_FULL` status but the outflow doesn't signal backpressure to reduce flow |
| 4 | **World dump places at destination, not below** | INFO | Spec says "top face pointing DOWN" but world dumping places at `pos.relative(facing)` which is the block the outflow faces. This is correct. |
| 5 | **1000mB minimum for world dump** | LOW | Must accumulate a full bucket before dumping. This means fluid sits in buffer until 1000mB accumulated. |
| 6 | **No pipeline status in HUD** | LOW | Spec says "Pipeline Status: Directory Connected OR Dead End Warning" but the outflow only shows buffer contents. |
