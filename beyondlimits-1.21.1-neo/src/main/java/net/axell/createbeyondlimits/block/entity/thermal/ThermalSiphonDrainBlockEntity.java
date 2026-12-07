package net.axell.createbeyondlimits.block.entity.thermal;

import net.axell.createbeyondlimits.advancement.ModCriteria;
import net.axell.createbeyondlimits.advancement.SimpleTrigger;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.ThermalConductorBlockEntity;
import net.axell.createbeyondlimits.block.custom.thermal.network.ThermalFluidTransfer;
import net.axell.createbeyondlimits.block.custom.thermal.network.ThermalNetworkTraverser;
import net.axell.createbeyondlimits.block.custom.thermal.network.ThermalSourceAnalyzer;
import net.axell.createbeyondlimits.block.custom.thermal.network.ThermalSourceAnalyzer.SourceInfo;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class ThermalSiphonDrainBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public enum StatusReason { ACTIVE, NO_SOURCE, NO_OUTFLOW, OUTPUT_FULL }

    private StatusReason currentStatus = StatusReason.NO_SOURCE;
    private float currentBaseFlow = 0.0f;
    private Fluid activeFluid = null;
    private boolean pipelineConnected = false;
    private boolean closedLoop = false;
    private final Set<BlockPos> previousOwnedConductors = new HashSet<>();
    private final Set<BlockPos> consumedHoles = new HashSet<>();

    private StatusReason previousStatus = StatusReason.NO_SOURCE;
    private float previousBaseFlow = 0.0f;
    private boolean previousConnected = false;
    private boolean hadSourceLastTick = false;
    private int soundCooldown = 0;

    public ThermalSiphonDrainBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THERMAL_SIPHON_DRAIN_BE.get(), pos, state);
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;

        if (soundCooldown > 0) {
            soundCooldown--;
        }

        SourceInfo source = ThermalSourceAnalyzer.analyze(level, pos, state, consumedHoles);

        boolean justStarted = !hadSourceLastTick && source.present();
        boolean justStopped = hadSourceLastTick && !source.present();

        if (!source.present()) {
            this.activeFluid = null;
            this.currentBaseFlow = 0.0f;
            this.pipelineConnected = false;
            this.closedLoop = false;
            setStatus(StatusReason.NO_SOURCE);
            releaseOwnedConductors(Set.of());
            if (hadSourceLastTick && !consumedHoles.isEmpty()) {
                triggerAdvancement(ModCriteria.THERMAL_EXTINCTION);
            }
            if (justStopped && soundCooldown <= 0) {
                level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3f, 1.0f);
                soundCooldown = 40;
            }
            hadSourceLastTick = false;
            notifyIfChanged();
            return;
        }

        this.activeFluid = source.fluid();
        this.currentBaseFlow = source.baseFlow();

        ThermalNetworkTraverser.TraversalResult traversal =
                ThermalNetworkTraverser.traverse(level, pos, source);
        ThermalFluidTransfer.TransferResult transfer =
                ThermalFluidTransfer.transfer(level, pos, source, traversal);

        this.closedLoop = traversal.closedLoop();

        if (!closedLoop) {
            enforceConsumedHoles(level);
        }

        if (!transfer.consumedWorldSources().isEmpty()) {
            triggerAdvancement(ModCriteria.THERMAL_POOL_TAPPED);
            if (consumedHoles.addAll(transfer.consumedWorldSources())) {
                setChanged();
            }
        }

        this.pipelineConnected = transfer.hasAcceptingOutflow() || !traversal.outflows().isEmpty();

        if (traversal.outflows().isEmpty()) {
            setStatus(StatusReason.NO_OUTFLOW);
        } else if (!transfer.hasAcceptingOutflow()) {
            setStatus(StatusReason.OUTPUT_FULL);
        } else {
            setStatus(StatusReason.ACTIVE);
        }

        if (justStarted && soundCooldown <= 0) {
            level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.3f, 1.1f);
            soundCooldown = 40;
        }
        if (currentStatus == StatusReason.ACTIVE && previousStatus != StatusReason.ACTIVE && soundCooldown <= 0) {
            level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.3f, 0.9f);
            soundCooldown = 40;
        }

        if (currentStatus == StatusReason.ACTIVE) {
            triggerAdvancement(ModCriteria.THERMAL_FIRST_FLOW);
            if (currentBaseFlow >= 200.0f) {
                triggerAdvancement(ModCriteria.THERMAL_FULL_FLOW);
            }
            if (traversal.closedLoop()) {
                triggerAdvancement(ModCriteria.THERMAL_LOOP_FORMED);
            }
            if (traversal.outflows().size() >= 2) {
                triggerAdvancement(ModCriteria.THERMAL_PARALLEL_SPLIT);
            }
            if (traversal.mergeCount() >= 1) {
                triggerAdvancement(ModCriteria.THERMAL_CONVERGENCE);
            }
            if (traversal.maxDepth() >= 5) {
                triggerAdvancement(ModCriteria.THERMAL_LONG_HAUL);
            }
        }
        hadSourceLastTick = true;

        pushConductorStates(level, source, traversal, transfer);
        notifyIfChanged();
    }

    private void triggerAdvancement(Supplier<SimpleTrigger> trigger) {
        if (level instanceof ServerLevel serverLevel) {
            for (ServerPlayer player : serverLevel.players()) {
                if (player.distanceToSqr(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ()) < 10000) {
                    trigger.get().trigger(player);
                }
            }
        }
    }

    private void pushConductorStates(Level level, SourceInfo source,
                                     ThermalNetworkTraverser.TraversalResult traversal,
                                     ThermalFluidTransfer.TransferResult transfer) {
        boolean stalled = !transfer.hasAcceptingOutflow();
        Set<BlockPos> current = new HashSet<>(traversal.conductorFlows().keySet());

        for (var entry : traversal.conductorFlows().entrySet()) {
            if (level.getBlockEntity(entry.getKey()) instanceof ThermalConductorBlockEntity conductor) {
                float flow = stalled ? 0.0f : entry.getValue();
                conductor.setNetworkState(worldPosition, source.fluid(), flow);
            }
        }

        releaseOwnedConductors(current);
    }

    private void releaseOwnedConductors(Set<BlockPos> currentOwners) {
        for (BlockPos oldPos : previousOwnedConductors) {
            if (!currentOwners.contains(oldPos) && level != null
                    && level.getBlockEntity(oldPos) instanceof ThermalConductorBlockEntity conductor) {
                conductor.releaseNetworkState(worldPosition);
            }
        }
        previousOwnedConductors.clear();
        previousOwnedConductors.addAll(currentOwners);
    }

    private void enforceConsumedHoles(Level level) {
        if (consumedHoles.isEmpty()) return;
        var it = consumedHoles.iterator();
        while (it.hasNext()) {
            BlockPos hole = it.next();
            if (!level.isLoaded(hole)) continue;
            BlockState holeState = level.getBlockState(hole);
            if (!holeState.getFluidState().isEmpty()) {
                level.setBlock(hole, Blocks.AIR.defaultBlockState(), 3);
            } else if (!holeState.isAir()) {
                it.remove();
            }
        }
    }

    private void notifyUpdate() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    private void setStatus(StatusReason status) {
        if (this.currentStatus != status) {
            boolean wasActive = this.currentStatus == StatusReason.ACTIVE;
            this.currentStatus = status;
            boolean isActive = status == StatusReason.ACTIVE;
            if (wasActive != isActive && level != null) {
                level.updateNeighborsAt(worldPosition, level.getBlockState(worldPosition).getBlock());
            }
            notifyUpdate();
        }
    }

    private void notifyIfChanged() {
        if (this.currentStatus != previousStatus
                || Math.abs(this.currentBaseFlow - previousBaseFlow) > 0.01f
                || this.pipelineConnected != previousConnected) {
            previousStatus = this.currentStatus;
            previousBaseFlow = this.currentBaseFlow;
            previousConnected = this.pipelineConnected;
            notifyUpdate();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Status", currentStatus.ordinal());
        tag.putFloat("BaseFlow", currentBaseFlow);
        tag.putBoolean("PipelineConnected", pipelineConnected);
        tag.putBoolean("ClosedLoop", closedLoop);

        long[] holes = new long[consumedHoles.size()];
        int i = 0;
        for (BlockPos hole : consumedHoles) {
            holes[i++] = hole.asLong();
        }
        tag.putLongArray("ConsumedHoles", holes);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Status")) {
            this.currentStatus = StatusReason.values()[tag.getInt("Status")];
        }
        this.currentBaseFlow = tag.getFloat("BaseFlow");
        this.pipelineConnected = tag.getBoolean("PipelineConnected");
        this.closedLoop = tag.getBoolean("ClosedLoop");

        consumedHoles.clear();
        for (long packed : tag.getLongArray("ConsumedHoles")) {
            consumedHoles.add(BlockPos.of(packed));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            loadAdditional(tag, lookupProvider);
        }
    }

    @Nullable
    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        return null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ")
                .append(Component.translatable("block.createbeyondlimits.thermal_siphon_drain"))
                .withStyle(ChatFormatting.GOLD));

        boolean active = currentStatus == StatusReason.ACTIVE;
        tooltip.add(Component.literal("      ")
                .append(Component.translatable("createbeyondlimits.thermal.goggles.status").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(active
                        ? Component.translatable("createbeyondlimits.thermal.goggles.active").withStyle(ChatFormatting.GREEN)
                        : Component.translatable("createbeyondlimits.thermal.goggles.inactive").withStyle(ChatFormatting.RED)));

        if (!active) {
            Component reason = switch (currentStatus) {
                case NO_SOURCE -> Component.translatable("createbeyondlimits.thermal.goggles.no_source").withStyle(ChatFormatting.GOLD);
                case NO_OUTFLOW -> Component.translatable("createbeyondlimits.thermal.goggles.no_outflow").withStyle(ChatFormatting.GOLD);
                case OUTPUT_FULL -> Component.translatable("createbeyondlimits.thermal.goggles.output_full").withStyle(ChatFormatting.GOLD);
                default -> Component.literal("Unknown").withStyle(ChatFormatting.GRAY);
            };
            tooltip.add(Component.literal("      ")
                    .append(Component.translatable("createbeyondlimits.thermal.goggles.reason").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(reason));
        }

        tooltip.add(Component.literal("      ")
                .append(Component.translatable("createbeyondlimits.thermal.goggles.pipeline").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(pipelineConnected
                        ? Component.translatable("createbeyondlimits.thermal.goggles.connected").withStyle(ChatFormatting.GREEN)
                        : Component.translatable("createbeyondlimits.thermal.goggles.dead_end").withStyle(ChatFormatting.RED)));

        tooltip.add(Component.literal("      ")
                .append(Component.translatable("createbeyondlimits.thermal.goggles.closed_loop").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(closedLoop
                        ? Component.translatable("createbeyondlimits.thermal.goggles.conjuring").withStyle(ChatFormatting.LIGHT_PURPLE)
                        : Component.translatable("createbeyondlimits.thermal.goggles.open_network").withStyle(ChatFormatting.DARK_GRAY)));

        tooltip.add(Component.literal("      ")
                .append(Component.translatable("createbeyondlimits.thermal.goggles.source_capacity").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal((int) currentBaseFlow + "%").withStyle(ChatFormatting.AQUA)));

        if (activeFluid != null) {
            tooltip.add(Component.literal("      ")
                    .append(Component.translatable("createbeyondlimits.thermal.goggles.fluid").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(Component.translatable(activeFluid.getFluidType().getDescriptionId()).withStyle(ChatFormatting.AQUA)));
        }

        return true;
    }

    public StatusReason getCurrentStatus() { return currentStatus; }
}
