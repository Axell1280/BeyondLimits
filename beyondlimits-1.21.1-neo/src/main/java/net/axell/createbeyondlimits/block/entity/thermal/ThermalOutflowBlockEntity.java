package net.axell.createbeyondlimits.block.entity.thermal;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.custom.thermal.ThermalOutflowBlock;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ThermalOutflowBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    private final FluidTank internalBuffer = new FluidTank(1000);
    private FluidStack lastEjectedFluid = FluidStack.EMPTY;
    private int activeTimer = 0;
    private boolean pipelineConnected = false;
    private int soundCooldown = 0;
    private boolean previousHasFluid = false;
    private boolean previousIsActive = false;

    public ThermalOutflowBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THERMAL_OUTFLOW_BE.get(), pos, state);
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (soundCooldown > 0) {
            soundCooldown--;
        }

        if (activeTimer > 0) {
            activeTimer--;
            if (activeTimer == 0) {
                notifyUpdate();
            }
        }

        Direction facing = state.getValue(ThermalOutflowBlock.FACING);
        BlockPos destinationPos = pos.relative(facing);

        IFluidHandler targetHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, destinationPos, facing.getOpposite());
        BlockState targetState = level.getBlockState(destinationPos);
        boolean connected = targetHandler != null || targetState.isAir() || targetState.getBlock() instanceof LiquidBlock;
        if (connected != pipelineConnected) {
            boolean wasConnected = pipelineConnected;
            pipelineConnected = connected;
            if (soundCooldown <= 0) {
                level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4f, 1.1f);
                soundCooldown = 40;
            }
            notifyUpdate();
        }

        if (internalBuffer.isEmpty()) {
            return;
        }

        // 1. Target Container Ejection (Pipes / Tanks)
        if (targetHandler != null) {
            FluidStack toTransfer = internalBuffer.getFluid().copy();
            int filled = targetHandler.fill(toTransfer, IFluidHandler.FluidAction.EXECUTE);
            if (filled > 0) {
                this.lastEjectedFluid = internalBuffer.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                if (soundCooldown <= 0) {
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.3f, 1.0f);
                    soundCooldown = 30;
                }
                triggerActive();
                return;
            }
        }

        // 2. World Dumping Fallback (Dumps source block into air/liquid space)
        if (internalBuffer.getFluidAmount() >= 1000) {
            if (targetState.isAir() || targetState.getBlock() instanceof LiquidBlock) {
                FluidStack fluidStack = internalBuffer.getFluid();
                level.setBlock(destinationPos, fluidStack.getFluid().defaultFluidState().createLegacyBlock(), 3);
                this.lastEjectedFluid = internalBuffer.drain(1000, IFluidHandler.FluidAction.EXECUTE);
                if (soundCooldown <= 0) {
                    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.4f, 0.9f);
                    soundCooldown = 40;
                }
                triggerActive();
            }
        }

        // Trigger light recalculation when emission-relevant state changes
        boolean nowHasFluid = hasFluid();
        boolean nowIsActive = isActive();
        if (nowHasFluid != previousHasFluid || nowIsActive != previousIsActive) {
            level.updateNeighborsAt(pos, state.getBlock());
            previousHasFluid = nowHasFluid;
            previousIsActive = nowIsActive;
        }
    }

    private void triggerActive() {
        this.activeTimer = 25; // Keep HUD active during continuous siphoning loops
        notifyUpdate();
    }

    private void notifyUpdate() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("ActiveTimer", activeTimer);
        tag.putBoolean("PipelineConnected", pipelineConnected);
        if (!lastEjectedFluid.isEmpty()) {
            tag.put("LastFluid", lastEjectedFluid.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.activeTimer = tag.getInt("ActiveTimer");
        this.pipelineConnected = tag.getBoolean("PipelineConnected");
        if (tag.contains("LastFluid")) {
            this.lastEjectedFluid = FluidStack.parse(registries, tag.getCompound("LastFluid")).orElse(FluidStack.EMPTY);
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
        Direction facing = getBlockState().getValue(ThermalOutflowBlock.FACING);
        if (side == null || side == facing.getOpposite()) {
            return internalBuffer;
        }
        return null;
    }

    public FluidTank getInternalBuffer() {
        return internalBuffer;
    }

    public boolean isActive() {
        return activeTimer > 0;
    }

    public boolean hasFluid() {
        return !internalBuffer.isEmpty();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ")
                .append(Component.translatable("block.createbeyondlimits.thermal_outflow"))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal("      ")
                .append(Component.translatable("createbeyondlimits.thermal.goggles.pipeline").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(pipelineConnected
                        ? Component.translatable("createbeyondlimits.thermal.goggles.connected").withStyle(ChatFormatting.GREEN)
                        : Component.translatable("createbeyondlimits.thermal.goggles.dead_end").withStyle(ChatFormatting.RED)));

        FluidStack fluid = internalBuffer.getFluid();
        if (!fluid.isEmpty()) {
            tooltip.add(Component.literal("      ")
                    .append(Component.translatable("createbeyondlimits.thermal.goggles.stored").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(fluid.getHoverName().copy().withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(" (" + fluid.getAmount() + " mB)").withStyle(ChatFormatting.GRAY)));
        } else {
            tooltip.add(Component.literal("      ")
                    .append(Component.translatable("createbeyondlimits.thermal.goggles.buffer").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(Component.translatable("createbeyondlimits.thermal.goggles.empty").withStyle(ChatFormatting.DARK_GRAY)));
        }
        return true;
    }
}