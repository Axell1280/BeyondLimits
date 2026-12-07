package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class MechanicalRotaryJointBlockEntity extends KineticBlockEntity {

    protected float lastSpeed;

    public MechanicalRotaryJointBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROTARY_JOINT.get(), pos, state);
        this.lastSpeed = 0f;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(new JointFluidTransportBehaviour(this));
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || level.isClientSide) return;

        if (hasSpeedDirectionChanged()) {
            FluidPropagator.propagateChangedPipe(level, worldPosition, getBlockState());
            lastSpeed = getSpeed();
        }

        float speed = getSpeed();
        if (speed == 0) return;

        FluidTransportBehaviour fluidBehavior = BlockEntityBehaviour.get(level, worldPosition, FluidTransportBehaviour.TYPE);
        if (fluidBehavior != null) {
            float pressure = Math.min(16f, Math.abs(speed) / 16f);

            if (speed > 0) {
                fluidBehavior.addPressure(Direction.UP, false, pressure);
                fluidBehavior.addPressure(Direction.DOWN, true, pressure);
            } else {
                fluidBehavior.addPressure(Direction.DOWN, false, pressure);
                fluidBehavior.addPressure(Direction.UP, true, pressure);
            }
        }
    }

    private boolean hasSpeedDirectionChanged() {
        if ((lastSpeed == 0) != (getSpeed() == 0)) return true;
        return (lastSpeed > 0) != (getSpeed() > 0);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);

        tooltip.add(Component.empty());
        tooltip.add(Component.literal("Fluid Transfer:").withStyle(net.minecraft.ChatFormatting.GRAY));

        float currentSpeed = getSpeed();
        if (currentSpeed > 0) {
            tooltip.add(Component.literal("  Pumping: ").withStyle(net.minecraft.ChatFormatting.DARK_GRAY)
                    .append(Component.literal("Upward").withStyle(net.minecraft.ChatFormatting.AQUA)));
        } else if (currentSpeed < 0) {
            tooltip.add(Component.literal("  Pumping: ").withStyle(net.minecraft.ChatFormatting.DARK_GRAY)
                    .append(Component.literal("Downward").withStyle(net.minecraft.ChatFormatting.AQUA)));
        } else {
            tooltip.add(Component.literal("  Status: ").withStyle(net.minecraft.ChatFormatting.DARK_GRAY)
                    .append(Component.literal("Idle").withStyle(net.minecraft.ChatFormatting.GOLD)));
        }
        return true;
    }

    public static class JointFluidTransportBehaviour extends FluidTransportBehaviour {
        public JointFluidTransportBehaviour(KineticBlockEntity be) {
            super(be);
        }

        @Override
        public boolean canHaveFlowToward(BlockState state, Direction direction) {
            return direction.getAxis() == Direction.Axis.Y;
        }
    }
}