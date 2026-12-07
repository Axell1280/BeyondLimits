package net.axell.createbeyondlimits.block.custom.thermal.network;

import net.axell.createbeyondlimits.block.custom.thermal.ThermalOutflowBlock;
import net.axell.createbeyondlimits.block.entity.thermal.ThermalOutflowBlockEntity;
import net.axell.createbeyondlimits.block.entity.thermal.ThermalSiphonDrainBlockEntity;
import net.axell.createbeyondlimits.block.custom.thermal.network.ThermalNetworkTraverser.TraversalResult;
import net.axell.createbeyondlimits.block.custom.thermal.network.ThermalSourceAnalyzer.SourceInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ThermalFluidTransfer {

    public static final long TRANSFER_INTERVAL_TICKS = 20L;
    private static final int BUCKET = 1000;

    public record TransferResult(List<BlockPos> acceptingOutflows, List<BlockPos> consumedWorldSources) {
        public TransferResult(List<BlockPos> acceptingOutflows) {
            this(acceptingOutflows, List.of());
        }

        public boolean hasAcceptingOutflow() {
            return !acceptingOutflows.isEmpty();
        }
    }

    private ThermalFluidTransfer() {
    }

    public static TransferResult transfer(Level level, BlockPos drainPos, SourceInfo source, TraversalResult traversal) {
        List<BlockPos> accepting = new ArrayList<>();
        List<BlockPos> consumed = new ArrayList<>();
        if (!source.present() || traversal.outflows().isEmpty()) {
            return new TransferResult(accepting, consumed);
        }

        if (traversal.closedLoop()) {
            circulateClosedLoop(level, source, traversal, accepting);
            return new TransferResult(accepting, consumed);
        }

        Map<BlockPos, Integer> amounts = distributeAmounts(traversal);
        Map<BlockPos, IFluidHandler> handlers = new HashMap<>();
        for (BlockPos outflowPos : traversal.outflows()) {
            if (amounts.getOrDefault(outflowPos, 0) <= 0) {
                continue;
            }
            IFluidHandler buffer = bufferHandler(level, outflowPos);
            if (buffer == null) {
                continue;
            }
            FluidStack testStack = new FluidStack(source.fluid(), amounts.get(outflowPos));
            if (buffer.fill(testStack, IFluidHandler.FluidAction.SIMULATE) <= 0) {
                continue;
            }
            accepting.add(outflowPos);
            handlers.put(outflowPos, buffer);
        }

        if (accepting.isEmpty() || level.getGameTime() % TRANSFER_INTERVAL_TICKS != 0L) {
            return new TransferResult(accepting, consumed);
        }

        if (source.worldSource()) {
            if (!consumeWorldSource(level, source)) {
                return new TransferResult(accepting, consumed);
            }
            consumed.add(source.sourcePos().immutable());
            fillAll(handlers, amounts, new FluidStack(source.fluid(), BUCKET));
        } else {
            FluidStack drained = drainHandlerBucket(level, source, drainPos);
            if (drained == null || drained.isEmpty()) {
                return new TransferResult(accepting, consumed);
            }
            FluidStack leftover = fillAll(handlers, amounts, drained);
            returnRefill(level, source, drainPos, leftover);
        }

        return new TransferResult(accepting, consumed);
    }

    private static void circulateClosedLoop(Level level, SourceInfo source, TraversalResult traversal,
                                            List<BlockPos> accepting) {
        for (BlockPos outflowPos : traversal.outflows()) {
            float flow = traversal.outflowFlows().getOrDefault(outflowPos, 0.0f);
            int amount = Math.round(1000.0f * (flow / 100.0f) / (float) TRANSFER_INTERVAL_TICKS);
            if (amount <= 0) {
                continue;
            }
            IFluidHandler buffer = bufferHandler(level, outflowPos);
            if (buffer == null) {
                continue;
            }
            FluidStack stack = new FluidStack(source.fluid(), amount);
            if (buffer.fill(stack, IFluidHandler.FluidAction.SIMULATE) <= 0) {
                continue;
            }
            accepting.add(outflowPos);
            buffer.fill(stack, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private static Map<BlockPos, Integer> distributeAmounts(TraversalResult traversal) {
        Map<BlockPos, Integer> amounts = new HashMap<>();
        float total = 0.0f;
        for (float share : traversal.outflowFlows().values()) {
            total += share;
        }

        if (total <= 0.0f) {
            int even = BUCKET / Math.max(1, traversal.outflows().size());
            for (BlockPos outflowPos : traversal.outflows()) {
                amounts.put(outflowPos, even);
            }
            return amounts;
        }

        int assigned = 0;
        List<BlockPos> order = traversal.outflows();
        for (int i = 0; i < order.size(); i++) {
            BlockPos outflowPos = order.get(i);
            float share = traversal.outflowFlows().getOrDefault(outflowPos, 0.0f);
            int amount;
            if (i == order.size() - 1) {
                amount = BUCKET - assigned;
            } else {
                amount = Math.round(BUCKET * (share / total));
                assigned += amount;
            }
            amounts.put(outflowPos, Math.max(0, amount));
        }
        return amounts;
    }

    private static FluidStack fillAll(Map<BlockPos, IFluidHandler> handlers,
                                      Map<BlockPos, Integer> amounts, FluidStack available) {
        FluidStack leftover = available.copy();
        for (var entry : handlers.entrySet()) {
            int amount = amounts.getOrDefault(entry.getKey(), 0);
            if (amount <= 0 || leftover.getAmount() <= 0) {
                continue;
            }
            FluidStack portion = leftover.copy();
            portion.setAmount(Math.min(portion.getAmount(), amount));
            int filled = entry.getValue().fill(portion, IFluidHandler.FluidAction.EXECUTE);
            if (filled > 0) {
                leftover.shrink(filled);
            }
        }
        return leftover;
    }

    private static boolean consumeWorldSource(Level level, SourceInfo source) {
        BlockPos sourcePos = source.sourcePos();
        if (level.getFluidState(sourcePos).isEmpty()) {
            return false;
        }
        level.setBlock(sourcePos, Blocks.AIR.defaultBlockState(), 3);
        return true;
    }

    @Nullable
    private static FluidStack drainHandlerBucket(Level level, SourceInfo source, BlockPos drainPos) {
        Direction drainFacing = source.drainFacing();
        BlockPos sourcePos = source.sourcePos();
        if (!drainPos.relative(drainFacing).equals(sourcePos)) {
            return null;
        }

        IFluidHandler sourceHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, sourcePos, drainFacing.getOpposite());
        if (sourceHandler == null) {
            return null;
        }

        FluidStack drained = sourceHandler.drain(BUCKET, IFluidHandler.FluidAction.EXECUTE);
        return drained.isEmpty() ? null : drained;
    }

    private static void returnRefill(Level level, SourceInfo source, BlockPos drainPos, @Nullable FluidStack leftover) {
        if (leftover == null || leftover.isEmpty()) {
            return;
        }
        Direction drainFacing = source.drainFacing();
        BlockPos sourcePos = source.sourcePos();
        if (!drainPos.relative(drainFacing).equals(sourcePos)) {
            return;
        }
        IFluidHandler sourceHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, sourcePos, drainFacing.getOpposite());
        if (sourceHandler != null) {
            sourceHandler.fill(leftover, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    @Nullable
    private static IFluidHandler bufferHandler(Level level, BlockPos outflowPos) {
        BlockEntity be = level.getBlockEntity(outflowPos);
        if (!(be instanceof ThermalOutflowBlockEntity outflow)) {
            return null;
        }
        Direction outFacing = outflow.getBlockState().getValue(ThermalOutflowBlock.FACING);
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, outflowPos, outFacing.getOpposite());
        return handler != null ? handler : outflow.getFluidHandler(outFacing.getOpposite());
    }
}
