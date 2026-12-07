package net.axell.createbeyondlimits.block.entity.thermal;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.custom.thermal.ThermalPipeBlock;
import net.axell.createbeyondlimits.client.model.ThermalPipeBakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

public class ThermalPipeBlockEntity extends SmartBlockEntity {

    private final FluidTank internalBuffer = new FluidTank(1000);

    public ThermalPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THERMAL_PIPE_BE.get(), pos, state);
    }

    @Nullable
    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        BlockState state = getBlockState();
        if (side == null || (state.getBlock() instanceof ThermalPipeBlock && ThermalPipeBlock.isOpenAt(state, side))) {
            return internalBuffer;
        }
        return null;
    }

    public FluidTank getInternalBuffer() {
        return internalBuffer;
    }

    public boolean hasFluid() {
        return !internalBuffer.isEmpty();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new BracketedBlockEntityBehaviour(this));
    }

    @Override
    public ModelData getModelData() {
        Map<Direction, Boolean> rims = new EnumMap<>(Direction.class);
        Map<Direction, Boolean> rimConnectors = new EnumMap<>(Direction.class);
        Map<Direction, Boolean> connections = new EnumMap<>(Direction.class);
        BlockState state = getBlockState();

        if (level != null && state.getBlock() instanceof ThermalPipeBlock) {
            boolean selfHasCasing = ThermalPipeBlock.shouldDrawCasing(level, worldPosition, state);
            boolean selfIsStraight = ThermalPipeBlock.getStraightPipeAxis(state) != null;

            for (Direction dir : Direction.values()) {
                if (ThermalPipeBlock.isOpenAt(state, dir)) {
                    boolean isRim = ThermalPipeBlock.shouldDrawRim(level, worldPosition, state, dir);

                    if (isRim) {
                        rims.put(dir, true);
                        rimConnectors.put(dir, true);
                    } else if (selfIsStraight) {
                        connections.put(dir, true);
                    } else {
                        rimConnectors.put(dir, true);
                    }
                }
            }

            return ModelData.builder()
                    .with(ThermalPipeBakedModel.RIMS_PROPERTY, rims)
                    .with(ThermalPipeBakedModel.RIM_CONNECTORS_PROPERTY, rimConnectors)
                    .with(ThermalPipeBakedModel.CONNECTIONS_PROPERTY, connections)
                    .with(ThermalPipeBakedModel.CASING_PROPERTY, selfHasCasing)
                    .build();
        }

        return super.getModelData();
    }
}