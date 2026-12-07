package net.axell.createbeyondlimits.block.custom.thermal.conductor.state;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.ConductorPhase;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.ThermalConductorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class ConductorPhaseStateMachine {

    public static ConductorPhase evaluatePhase(Fluid activeFluid, float flowPercentage) {
        if (activeFluid != Fluids.LAVA || flowPercentage <= 0) {
            return ConductorPhase.IDLE;
        }
        if (flowPercentage <= 50) {
            return ConductorPhase.HEAT_1;
        } else if (flowPercentage <= 100) {
            return ConductorPhase.HEAT_2;
        } else if (flowPercentage <= 150) {
            return ConductorPhase.HEAT_3;
        } else {
            return ConductorPhase.SUPERHEAT;
        }
    }

    public static float getTargetTemperature(ConductorPhase phase) {
        return switch (phase) {
            case IDLE -> 25.0f;
            case HEAT_1 -> 50.0f;
            case HEAT_2 -> 100.0f;
            case HEAT_3 -> 150.0f;
            case SUPERHEAT -> 350.0f;
        };
    }

    public static BlazeBurnerBlock.HeatLevel getHeatLevelForPhase(ConductorPhase phase) {
        return switch (phase) {
            case IDLE -> BlazeBurnerBlock.HeatLevel.NONE;
            case HEAT_1 -> BlazeBurnerBlock.HeatLevel.SMOULDERING;
            case HEAT_2 -> BlazeBurnerBlock.HeatLevel.KINDLED;
            case HEAT_3 -> BlazeBurnerBlock.HeatLevel.KINDLED;
            case SUPERHEAT -> BlazeBurnerBlock.HeatLevel.SEETHING;
        };
    }

    public static boolean updateWorldState(Level level, BlockPos pos, BlockState currentState, ConductorPhase targetPhase) {
        if (!currentState.hasProperty(ThermalConductorBlock.PHASE)) return false;
        if (currentState.getValue(ThermalConductorBlock.PHASE) != targetPhase) {
            BlazeBurnerBlock.HeatLevel heatLevel = getHeatLevelForPhase(targetPhase);
            BlockState newState = currentState
                    .setValue(ThermalConductorBlock.PHASE, targetPhase)
                    .setValue(BlazeBurnerBlock.HEAT_LEVEL, heatLevel);
            level.setBlock(pos, newState, 3);
            return true;
        }
        return false;
    }
}
