package net.axell.createbeyondlimits.block.custom.thermal.network;

public final class ThermalFlowCalculator {

    public static final float MAX_FLOW_PERCENT = 200.0f;
    public static final int MAX_SERIES_DEPTH = 10;
    public static final int LOW_FLOW_THRESHOLD = 50;
    public static final int LOW_FLOW_PENALTY = 10;
    public static final int HIGH_FLOW_PENALTY = 15;

    private ThermalFlowCalculator() {
    }

    public static float baseFlowFromPoolSize(int poolSize, int drainedAmount) {
        int remainingPoolSize = Math.max(0, poolSize - drainedAmount);
        // For bucket-by-bucket depletion:
        // pool of size N: flow is 100% until completely empty, then 0%
        // This ensures each transfer adds exactly 1/poolSize of the total capacity
        if (remainingPoolSize <= 0) return 0.0f;
        return 100.0f;
    }

    public static int penaltyForFlow(float flowPercent) {
        return flowPercent <= LOW_FLOW_THRESHOLD ? LOW_FLOW_PENALTY : HIGH_FLOW_PENALTY;
    }

    public static float applySeriesDegradation(float incomingFlow, int seriesDepth) {
        if (seriesDepth <= 1) {
            return incomingFlow;
        }
        float penalty = (float) penaltyForFlow(incomingFlow) * (seriesDepth - 1);
        return Math.max(0.0f, incomingFlow - penalty);
    }

    public static int clampDepth(int depth) {
        return Math.min(depth, MAX_SERIES_DEPTH);
    }
}
