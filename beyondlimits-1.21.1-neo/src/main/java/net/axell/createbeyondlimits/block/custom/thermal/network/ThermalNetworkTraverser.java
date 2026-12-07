package net.axell.createbeyondlimits.block.custom.thermal.network;

import net.axell.createbeyondlimits.block.ModBlocks;
import net.axell.createbeyondlimits.block.custom.thermal.ThermalOutflowBlock;
import net.axell.createbeyondlimits.block.custom.thermal.ThermalPipeBlock;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.ThermalConductorBlock;
import net.axell.createbeyondlimits.block.custom.thermal.network.ThermalSourceAnalyzer.SourceInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public final class ThermalNetworkTraverser {

    private static final int MAX_NODES = 512;
    private static final int RELAX_ITERATIONS = 80;
    private static final double EPS = 1.0e-6;
    private static final double FAIRNESS = 0.5;

    public record TraversalResult(Map<BlockPos, Float> conductorFlows, List<BlockPos> outflows,
                                  Map<BlockPos, Float> outflowFlows, Map<BlockPos, Float> pipeFlows,
                                  boolean closedLoop, int maxDepth, int mergeCount) {
    }

    private ThermalNetworkTraverser() {
    }

    public static TraversalResult traverse(Level level, BlockPos drainPos, SourceInfo source) {
        Map<BlockPos, Float> conductorFlows = new HashMap<>();
        List<BlockPos> outflows = new ArrayList<>();
        Map<BlockPos, Float> outflowFlows = new HashMap<>();

        if (!source.present() || source.baseFlow() <= 0.0f) {
            return new TraversalResult(conductorFlows, outflows, outflowFlows, Map.of(), false, 0, 0);
        }

        float baseFlow = source.baseFlow();
        boolean closedLoop = false;
        Set<BlockPos> outflowSet = new HashSet<>();
        List<BlockPos> entries = new ArrayList<>();
        List<BlockPos> directOutflows = new ArrayList<>();

        for (Direction dir : Direction.values()) {
            BlockPos neighbor = drainPos.relative(dir);
            BlockState neighborState = level.getBlockState(neighbor);
            if (neighborState.is(ModBlocks.THERMAL_OUTFLOW.get())) {
                if (outflowSet.add(neighbor)) {
                    outflows.add(neighbor);
                    directOutflows.add(neighbor);
                    if (outflowReturnsToSource(level, neighbor, source)) {
                        closedLoop = true;
                    }
                }
            } else if (neighborState.is(ModBlocks.THERMAL_PIPE.get())
                    || neighborState.is(ModBlocks.THERMAL_CONDUCTOR.get())) {
                if (neighborState.is(ModBlocks.THERMAL_CONDUCTOR.get())
                        && dir.getAxis() != conductorFlowAxis(neighborState)) {
                    continue;
                }
                entries.add(neighbor);
            }
        }

        if (outflows.isEmpty() && entries.isEmpty()) {
            return new TraversalResult(conductorFlows, outflows, outflowFlows, Map.of(), closedLoop, 0, 0);
        }

        if (entries.isEmpty()) {
            float share = baseFlow / outflows.size();
            for (BlockPos outflow : outflows) {
                outflowFlows.put(outflow, share);
            }
            return new TraversalResult(conductorFlows, outflows, outflowFlows, Map.of(), closedLoop, 0, 0);
        }

        Set<BlockPos> entrySet = new HashSet<>(entries);
        Map<BlockPos, List<BlockPos>> adjacency = new LinkedHashMap<>();
        Set<BlockPos> network = new LinkedHashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        for (BlockPos entry : entries) {
            network.add(entry);
            adjacency.put(entry, new ArrayList<>());
            queue.add(entry);
        }

        // The drain acts as a virtual source node so directly adjacent outflows
        // receive flow even when they are not reachable through pipes.
        network.add(drainPos);
        adjacency.put(drainPos, new ArrayList<>());
        for (BlockPos direct : directOutflows) {
            network.add(direct);
            List<BlockPos> drainEdges = adjacency.get(drainPos);
            if (!drainEdges.contains(direct)) {
                drainEdges.add(direct);
                adjacency.computeIfAbsent(direct, p -> new ArrayList<>()).add(drainPos);
            }
        }

        Set<BlockPos> sourceSet = new HashSet<>(entrySet);
        sourceSet.add(drainPos);

        while (!queue.isEmpty() && network.size() < MAX_NODES) {
            BlockPos pos = queue.poll();
            BlockState state = level.getBlockState(pos);

            if (state.is(ModBlocks.THERMAL_OUTFLOW.get())) {
                continue;
            }

            for (Direction dir : Direction.values()) {
                BlockPos neighbor = pos.relative(dir);
                BlockState neighborState = level.getBlockState(neighbor);

                boolean isCandidate = neighborState.is(ModBlocks.THERMAL_OUTFLOW.get())
                        || neighborState.is(ModBlocks.THERMAL_PIPE.get())
                        || neighborState.is(ModBlocks.THERMAL_CONDUCTOR.get());
                if (!isCandidate || !blocksConnect(state, neighborState, dir)) {
                    continue;
                }

                boolean isNew = network.add(neighbor);
                List<BlockPos> posList = adjacency.computeIfAbsent(pos, p -> new ArrayList<>());
                if (!posList.contains(neighbor)) {
                    posList.add(neighbor);
                    adjacency.computeIfAbsent(neighbor, p -> new ArrayList<>()).add(pos);
                }

                if (isNew && !neighborState.is(ModBlocks.THERMAL_OUTFLOW.get())) {
                    queue.add(neighbor);
                }
                if (neighborState.is(ModBlocks.THERMAL_OUTFLOW.get()) && outflowSet.add(neighbor)) {
                    outflows.add(neighbor);
                    if (outflowReturnsToSource(level, neighbor, source)) {
                        closedLoop = true;
                    }
                }
            }
        }

        if (outflows.isEmpty()) {
            return new TraversalResult(conductorFlows, outflows, outflowFlows, Map.of(), false, 0, 0);
        }

        Map<BlockPos, Double> potential = new HashMap<>();
        for (BlockPos node : network) {
            potential.put(node, 0.5);
        }
        for (BlockPos entry : entries) {
            potential.put(entry, 1.0);
        }
        for (BlockPos outflow : outflows) {
            potential.put(outflow, 0.0);
        }
        potential.put(drainPos, 1.0);

        for (int iter = 0; iter < RELAX_ITERATIONS; iter++) {
            for (BlockPos node : network) {
                if (sourceSet.contains(node) || outflowSet.contains(node)) {
                    continue;
                }
                List<BlockPos> neighbors = adjacency.get(node);
                if (neighbors == null || neighbors.isEmpty()) {
                    continue;
                }
                double sum = 0.0;
                for (BlockPos neighbor : neighbors) {
                    sum += potential.get(neighbor);
                }
                potential.put(node, sum / neighbors.size());
            }
        }

        double totalInjected = 0.0;
        for (BlockPos entry : sourceSet) {
            List<BlockPos> neighbors = adjacency.get(entry);
            if (neighbors != null) {
                for (BlockPos neighbor : neighbors) {
                    totalInjected += potential.get(entry) - potential.get(neighbor);
                }
            }
        }
        if (totalInjected < EPS) {
            return new TraversalResult(conductorFlows, List.of(), outflowFlows, Map.of(), closedLoop, 0, 0);
        }
        double scale = baseFlow / totalInjected;

        List<BlockPos> order = new ArrayList<>(network);
        order.sort(Comparator.comparingDouble((BlockPos p) -> potential.get(p)).reversed());

        Map<BlockPos, Map<BlockPos, Double>> edgeFlow = new HashMap<>();
        for (BlockPos node : network) {
            Map<BlockPos, Double> outs = new HashMap<>();
            List<BlockPos> neighbors = adjacency.get(node);
            if (neighbors != null) {
                for (BlockPos neighbor : neighbors) {
                    double dv = potential.get(node) - potential.get(neighbor);
                    if (dv > EPS) {
                        outs.put(neighbor, dv * scale);
                    }
                }
            }
            if (!outs.isEmpty()) {
                edgeFlow.put(node, outs);
            }
        }

        Map<BlockPos, Double> inflow = new HashMap<>();
        for (BlockPos node : order) {
            double totalIn = 0.0;
            if (sourceSet.contains(node)) {
                Map<BlockPos, Double> outs = edgeFlow.get(node);
                if (outs != null) {
                    for (double v : outs.values()) {
                        totalIn += v;
                    }
                }
            } else {
                List<BlockPos> neighbors = adjacency.get(node);
                if (neighbors != null) {
                    for (BlockPos neighbor : neighbors) {
                        Double flow = edgeFlow.getOrDefault(neighbor, Map.of()).get(node);
                        if (flow != null) {
                            totalIn += flow;
                        }
                    }
                }
            }
            inflow.put(node, totalIn);

            Map<BlockPos, Double> outs = edgeFlow.get(node);
            if (outs == null || outs.isEmpty()) {
                continue;
            }
            double rawOut = 0.0;
            for (double v : outs.values()) {
                rawOut += v;
            }
            double avg = totalIn / outs.size();
            for (Map.Entry<BlockPos, Double> edge : outs.entrySet()) {
                double norm = edge.getValue() * totalIn / rawOut;
                edge.setValue((1.0 - FAIRNESS) * norm + FAIRNESS * avg);
            }
        }

        for (BlockPos outflow : outflows) {
            outflowFlows.put(outflow, inflow.getOrDefault(outflow, 0.0).floatValue());
        }

        Map<BlockPos, Integer> depth = new HashMap<>();
        int maxDepth = 0;
        int mergeCount = 0;
        for (BlockPos node : order) {
            BlockState state = level.getBlockState(node);
            boolean isConductor = state.is(ModBlocks.THERMAL_CONDUCTOR.get());

            int maxInflowDepth = 0;
            int inflowCount = 0;
            List<BlockPos> neighbors = adjacency.get(node);
            if (neighbors != null) {
                for (BlockPos neighbor : neighbors) {
                    double dv = potential.get(neighbor) - potential.get(node);
                    if (dv > EPS) {
                        inflowCount++;
                        maxInflowDepth = Math.max(maxInflowDepth, depth.getOrDefault(neighbor, 0));
                    }
                }
            }

            if (inflowCount >= 2) {
                mergeCount++;
            }
            int nodeDepth = (inflowCount >= 2 ? 0 : maxInflowDepth) + (isConductor ? 1 : 0);
            depth.put(node, nodeDepth);

            if (isConductor) {
                maxDepth = Math.max(maxDepth, nodeDepth);
                float flow = inflow.getOrDefault(node, 0.0).floatValue();
                float effective = ThermalFlowCalculator.applySeriesDegradation(flow, nodeDepth);
                conductorFlows.put(node, effective);
            }
        }

        Map<BlockPos, Float> pipeFlows = new HashMap<>();
        for (BlockPos node : network) {
            if (level.getBlockState(node).is(ModBlocks.THERMAL_PIPE.get())) {
                pipeFlows.put(node, inflow.getOrDefault(node, 0.0).floatValue());
            }
        }

        return new TraversalResult(conductorFlows, outflows, outflowFlows, pipeFlows, closedLoop, maxDepth, mergeCount);
    }

    private static boolean blocksConnect(BlockState from, BlockState to, Direction dir) {
        if (from.getBlock() instanceof ThermalPipeBlock && !ThermalPipeBlock.isOpenAt(from, dir)) {
            return false;
        }
        if (to.getBlock() instanceof ThermalPipeBlock && !ThermalPipeBlock.isOpenAt(to, dir.getOpposite())) {
            return false;
        }
        if (from.is(ModBlocks.THERMAL_CONDUCTOR.get()) && dir.getAxis() != conductorFlowAxis(from)) {
            return false;
        }
        if (to.is(ModBlocks.THERMAL_CONDUCTOR.get()) && dir.getAxis() != conductorFlowAxis(to)) {
            return false;
        }
        return true;
    }

    private static Direction.Axis conductorFlowAxis(BlockState conductorState) {
        Direction facing = conductorState.getValue(ThermalConductorBlock.FACING);
        boolean northSouth = facing.getAxis() == Direction.Axis.Z;
        return northSouth ? Direction.Axis.X : Direction.Axis.Z;
    }

    private static boolean outflowReturnsToSource(Level level, BlockPos outflowPos, SourceInfo source) {
        BlockState state = level.getBlockState(outflowPos);
        if (!state.hasProperty(ThermalOutflowBlock.FACING)) {
            return false;
        }
        BlockPos target = outflowPos.relative(state.getValue(ThermalOutflowBlock.FACING));

        // Info 1: Check if blocks surrounding the pool that the siphon is sucking from have outflows
        boolean info1 = false;
        for (Direction dir : Direction.values()) {
            BlockPos checkPos = target.relative(dir);
            BlockState checkState = level.getBlockState(checkPos);
            if (checkState.is(ModBlocks.THERMAL_OUTFLOW.get())) {
                info1 = true;
                break;
            }
        }

        // Info 2: Check if the pipeline connecting the siphon with the outflow is the same outflow that is at the pool
        // This means checking if the target position is part of the siphon's pool footprint
        boolean info2 = source.poolFootprint().contains(target);

        // Get all outflows from the source to determine how many are connected
        // We need to check all directions from the source position
        int outflowCount = 0;
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = source.sourcePos().relative(dir);
            BlockState neighborState = level.getBlockState(neighbor);
            if (neighborState.hasProperty(ThermalOutflowBlock.FACING)) {
                outflowCount++;
            }
        }

        // Determine if this is a closed loop based on the user's specification:
        // - If only 1 outflow is connected AND info1=true AND info2=true → it's a loop
        // - If 2+ outflows are connected AND info1=true for one AND info1=false for another
        //   AND info2=true for one AND info2=false for another → not a loop
        // - Vise versa

        if (outflowCount <= 1) {
            // Single outflow system: loop if both info1 and info2 are true
            if (info1 && info2) {
                if (target.equals(source.sourcePos())) {
                    return true;
                }
            }
        } else {
            // Multiple outflows system: only a loop if ALL outflows have info1=true and info2=true
            // Since we're checking one outflow at a time, we need to check if this outflow's info1 and info2
            // are consistent with a loop pattern
            // For now, if this outflow has info1=true and info2=true, and there are multiple outflows,
            // it's NOT a loop (the system branches to different destinations)
            if (info1 && info2) {
                // Check if ALL outflows would have info1=true and info2=true
                boolean allInfo1 = true;
                boolean allInfo2 = true;
                for (Direction dir : Direction.values()) {
                    BlockPos checkNeighbor = source.sourcePos().relative(dir);
                    BlockState checkNeighborState = level.getBlockState(checkNeighbor);
                    if (checkNeighborState.hasProperty(ThermalOutflowBlock.FACING)) {
                        BlockPos checkTarget = checkNeighbor.relative(checkNeighborState.getValue(ThermalOutflowBlock.FACING));
                        // Info 1 for this outflow
                        boolean thisInfo1 = false;
                        for (Direction d : Direction.values()) {
                            BlockPos checkPos = checkTarget.relative(d);
                            if (level.getBlockState(checkPos).is(ModBlocks.THERMAL_OUTFLOW.get())) {
                                thisInfo1 = true;
                                break;
                            }
                        }
                        // Info 2 for this outflow
                        boolean thisInfo2 = source.poolFootprint().contains(checkTarget);
                        if (!thisInfo1 || !thisInfo2) {
                            allInfo1 = false;
                            allInfo2 = false;
                            break;
                        }
                    }
                }
                // Only count as loop if ALL outflows have both info1 and info2 true
                if (allInfo1 && allInfo2 && target.equals(source.sourcePos())) {
                    return true;
                }
            }
        }

        return false;
    }
}
