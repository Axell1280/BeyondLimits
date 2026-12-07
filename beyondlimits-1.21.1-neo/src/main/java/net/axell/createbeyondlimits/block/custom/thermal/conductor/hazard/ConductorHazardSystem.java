package net.axell.createbeyondlimits.block.custom.thermal.conductor.hazard;

import net.axell.createbeyondlimits.block.custom.thermal.conductor.ConductorPhase;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.ThermalConductorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class ConductorHazardSystem {

    private static final int MELT_INTERVAL_TICKS = 20;
    private static final float MELT_THRESHOLD = 100.0f;
    private static final float STALL_EXPLOSION_RADIUS = 3.0F;

    private ConductorHazardSystem() {
    }

    public static int tickStallExplosion(Level level, BlockPos pos, Fluid activeFluid, float flowPercentage, int currentOverheatTicks) {
        if (activeFluid == Fluids.LAVA && flowPercentage <= 0) {
            currentOverheatTicks++;
            if (currentOverheatTicks >= 100) {
                level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        STALL_EXPLOSION_RADIUS, Level.ExplosionInteraction.BLOCK);
                createFireGrid(level, pos);
                return 0;
            }
            return currentOverheatTicks;
        }
        return 0;
    }

    public static void tickEnvironmentalMelting(Level level, BlockPos pos, float currentTemp) {
        if (currentTemp <= MELT_THRESHOLD) return;
        if (level.getGameTime() % MELT_INTERVAL_TICKS != 0) return;

        Direction[] meltDirections = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN};
        for (Direction dir : meltDirections) {
            BlockPos targetPos = pos.relative(dir);
            BlockState state = level.getBlockState(targetPos);
            if (state.is(Blocks.SNOW)) {
                level.destroyBlock(targetPos, false);
            } else if (state.is(Blocks.ICE) || state.is(Blocks.SNOW_BLOCK)) {
                level.setBlockAndUpdate(targetPos, Blocks.WATER.defaultBlockState());
            }
        }
    }

    public static void handleEntityContact(Level level, BlockState state, Entity entity) {
        if (level.isClientSide()) return;
        if (!state.hasProperty(ThermalConductorBlock.PHASE)) return;
        ConductorPhase phase = state.getValue(ThermalConductorBlock.PHASE);
        if (phase == ConductorPhase.HEAT_2 || phase == ConductorPhase.HEAT_3 || phase == ConductorPhase.SUPERHEAT) {
            entity.hurt(level.damageSources().inFire(), 2.0F);
        }
    }

    private static void createFireGrid(Level level, BlockPos centerPos) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos firePos = centerPos.offset(x, 0, z);
                if (level.getBlockState(firePos).isAir()) {
                    level.setBlockAndUpdate(firePos, Blocks.FIRE.defaultBlockState());
                }
            }
        }
    }
}
