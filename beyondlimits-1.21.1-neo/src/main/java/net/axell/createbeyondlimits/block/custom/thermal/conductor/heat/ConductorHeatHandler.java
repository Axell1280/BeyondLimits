package net.axell.createbeyondlimits.block.custom.thermal.conductor.heat;

import net.axell.createbeyondlimits.block.custom.thermal.conductor.ConductorPhase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ConductorHeatHandler {

    public static void tickBasinHeating(Level level, BlockPos pos, ConductorPhase phase) {
        if (phase == ConductorPhase.IDLE) return;

        BlockPos abovePos = pos.above();
        BlockState stateAbove = level.getBlockState(abovePos);

        if (!stateAbove.isAir()) {
            level.blockUpdated(abovePos, stateAbove.getBlock());
        }
    }
}
