package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.rotaries.MechanicalRotaryUnionBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class MechanicalRotaryUnionBlockEntity extends KineticBlockEntity {

    protected float lastSpeed;

    public MechanicalRotaryUnionBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROTARY_UNION.get(), pos, state);
        this.lastSpeed = 0f;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(new UnionFluidTransportBehaviour(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;

        float speed = getSpeed();

        if (hasSpeedDirectionChanged()) {
            FluidPropagator.propagateChangedPipe(level, worldPosition, getBlockState());
            lastSpeed = speed;
        }

        if (speed == 0) return;

        FluidTransportBehaviour fluidBehavior = BlockEntityBehaviour.get(
                level, worldPosition, FluidTransportBehaviour.TYPE
        );
        if (fluidBehavior == null) return;

        Direction facing = getBlockState().getValue(MechanicalRotaryUnionBlock.FACING);
        float pressure = Math.min(16f, Math.abs(speed) / 16f);

        if (speed > 0) {
            fluidBehavior.addPressure(Direction.UP, false, pressure);
            fluidBehavior.addPressure(facing, true, pressure);
        } else {
            fluidBehavior.addPressure(Direction.UP, true, pressure);
            fluidBehavior.addPressure(facing, false, pressure);
        }
    }

    private boolean hasSpeedDirectionChanged() {
        float speed = getSpeed();
        if ((lastSpeed == 0) != (speed == 0)) return true;
        return (lastSpeed > 0) != (speed > 0);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);

        tooltip.add(Component.empty());
        tooltip.add(Component.literal("Fluid Transfer:").withStyle(net.minecraft.ChatFormatting.GRAY));

        float currentSpeed = getSpeed();
        Direction facing = getBlockState().getValue(MechanicalRotaryUnionBlock.FACING);

        if (currentSpeed > 0) {
            tooltip.add(Component.literal("  Flow: ").withStyle(net.minecraft.ChatFormatting.DARK_GRAY)
                    .append(Component.literal(facing.name() + " ↔ UP").withStyle(net.minecraft.ChatFormatting.AQUA)));
        } else if (currentSpeed < 0) {
            tooltip.add(Component.literal("  Flow: ").withStyle(net.minecraft.ChatFormatting.DARK_GRAY)
                    .append(Component.literal("UP ↔ " + facing.name()).withStyle(net.minecraft.ChatFormatting.AQUA)));
        } else {
            tooltip.add(Component.literal("  Status: ").withStyle(net.minecraft.ChatFormatting.DARK_GRAY)
                    .append(Component.literal("Idle").withStyle(net.minecraft.ChatFormatting.GOLD)));
        }
        return true;
    }

    public static class UnionFluidTransportBehaviour extends FluidTransportBehaviour {
        public UnionFluidTransportBehaviour(KineticBlockEntity be) {
            super(be);
        }

        @Override
        public boolean canHaveFlowToward(BlockState state, Direction direction) {
            Direction facing = state.getValue(MechanicalRotaryUnionBlock.FACING);
            return direction == facing || direction == Direction.UP;
        }
    }
}