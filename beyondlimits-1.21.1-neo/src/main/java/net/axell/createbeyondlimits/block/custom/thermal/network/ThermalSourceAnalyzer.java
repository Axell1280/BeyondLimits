package net.axell.createbeyondlimits.block.custom.thermal.network;

import net.axell.createbeyondlimits.block.custom.thermal.ThermalSiphonDrainBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

public final class ThermalSourceAnalyzer {

    private static final int MAX_POOL_SEARCH = 16;

    public record SourceInfo(
            Fluid fluid,
            boolean present,
            boolean worldSource,
            float baseFlow,
            BlockPos sourcePos,
            Direction drainFacing,
            Set<BlockPos> poolPositions,
            Set<BlockPos> poolFootprint,
            int drainedAmount
    ) {
        public static SourceInfo none(BlockPos sourcePos, Direction drainFacing) {
            return new SourceInfo(Fluids.EMPTY, false, false, 0.0f, sourcePos, drainFacing, Set.of(), Set.of(), 0);
        }
    }

    private ThermalSourceAnalyzer() {
    }

    public static SourceInfo analyze(Level level, BlockPos drainPos, BlockState drainState, Set<BlockPos> consumedHoles) {
        Direction facing = drainState.getValue(ThermalSiphonDrainBlock.FACING);
        BlockPos sourcePos = drainPos.relative(facing);

        SourceInfo fromHandler = analyzeFluidHandler(level, sourcePos, facing);
        if (fromHandler != null) {
            return fromHandler;
        }

        SourceInfo fromWorld = analyzeWorldSource(level, sourcePos, facing, consumedHoles);
        if (fromWorld != null) {
            return fromWorld;
        }

        return SourceInfo.none(sourcePos, facing);
    }

    @Nullable
    private static SourceInfo analyzeFluidHandler(Level level, BlockPos sourcePos, Direction drainFacing) {
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, sourcePos, drainFacing.getOpposite());
        if (handler == null || handler.getTankCapacity(0) <= 0) {
            return null;
        }

        FluidStack contents = handler.getFluidInTank(0);
        if (contents.isEmpty() || contents.getAmount() <= 0) {
            return null;
        }

        float fillRatio = (float) contents.getAmount() / handler.getTankCapacity(0);
        float baseFlow = Math.min(100.0f, fillRatio * 100.0f);
        Set<BlockPos> pool = Set.of(sourcePos);
        return new SourceInfo(contents.getFluid(), true, false, baseFlow, sourcePos, drainFacing, pool, pool, 0);
    }

    @Nullable
    private static SourceInfo analyzeWorldSource(Level level, BlockPos sourcePos, Direction drainFacing, Set<BlockPos> consumedHoles) {
        Fluid fluid = null;
        Set<BlockPos> pool;

        FluidState frontState = level.getFluidState(sourcePos);
        if (!frontState.isEmpty() && frontState.isSource()) {
            fluid = frontState.getType();
            pool = collectConnectedSources(level, sourcePos, fluid);
        } else {
            pool = Set.of();
            outer:
            for (Direction dir : Direction.values()) {
                BlockPos neighbor = sourcePos.relative(dir);
                FluidState neighborState = level.getFluidState(neighbor);
                if (!neighborState.isEmpty() && neighborState.isSource()) {
                    fluid = neighborState.getType();
                    pool = collectConnectedSources(level, neighbor, fluid);
                    break outer;
                }
            }
        }

        if (fluid == null) {
            return null;
        }

        // Calculate how much of the pool has been drained
        // Count pool positions that are in consumedHoles
        int drainedAmount = 0;
        for (BlockPos poolPos : pool) {
            if (consumedHoles.contains(poolPos)) {
                drainedAmount++;
            }
        }
        // Limit drained amount to pool size
        drainedAmount = Math.min(drainedAmount, pool.size());

        // Calculate remaining pool size and adjust base flow
        int remainingPoolSize = pool.size() - drainedAmount;
        float adjustedBaseFlow = ThermalFlowCalculator.baseFlowFromPoolSize(pool.size(), drainedAmount);

        // Consume from the farthest block in the pool (inward drainage):
        // Sort pool positions by distance from source so the farthest block is consumed first
        // This ensures all blocks in the pool get drained evenly (4 -> 3 -> 2 -> 1 instead of 1 -> 2 -> 3)
        BlockPos farthestPos = pool.iterator().next();
        int maxDist = -1;
        for (BlockPos pos : pool) {
            int dist = sourcePos.distManhattan(pos);
            if (dist > maxDist) {
                maxDist = dist;
                farthestPos = pos;
            }
        }
        BlockPos consumePos = farthestPos;
        // Footprint is just the source position for world sources
        Set<BlockPos> footprint = Set.of(consumePos);
        return new SourceInfo(fluid, true, true, adjustedBaseFlow, consumePos, drainFacing, pool, footprint, drainedAmount);
    }

    private static Set<BlockPos> collectConnectedSources(Level level, BlockPos start, Fluid targetFluid) {
        Set<BlockPos> visited = new LinkedHashSet<>();
        Queue<BlockPos> queue = new LinkedList<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty() && visited.size() < MAX_POOL_SEARCH) {
            BlockPos current = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos neighbor = current.relative(dir);
                if (visited.contains(neighbor)) {
                    continue;
                }
                FluidState state = level.getFluidState(neighbor);
                if (!state.isEmpty() && state.isSource() && state.getType() == targetFluid) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        return visited;
    }
}
