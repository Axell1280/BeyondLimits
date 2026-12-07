package net.axell.createbeyondlimits.block.custom.thermal.conductor;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.hazard.ConductorHazardSystem;
import net.axell.createbeyondlimits.client.particle.ThermalParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ThermalConductorBlock extends HorizontalDirectionalBlock implements EntityBlock {

    public static final MapCodec<ThermalConductorBlock> CODEC = simpleCodec(ThermalConductorBlock::new);
    public static final EnumProperty<ConductorPhase> PHASE = EnumProperty.create("phase", ConductorPhase.class);

    public ThermalConductorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PHASE, ConductorPhase.IDLE)
                .setValue(BlazeBurnerBlock.HEAT_LEVEL, BlazeBurnerBlock.HeatLevel.NONE));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PHASE, BlazeBurnerBlock.HEAT_LEVEL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        ConductorHazardSystem.handleEntityContact(level, state, entity);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        ConductorHazardSystem.handleEntityContact(level, state, entity);
        super.entityInside(state, level, pos, entity);
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        ConductorPhase phase = state.getValue(PHASE);
        return switch (phase) {
            case HEAT_1 -> 3;
            case HEAT_2 -> 8;
            case HEAT_3 -> 12;
            case SUPERHEAT -> 15;
            default -> 0;
        };
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ThermalConductorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (lvl, pos, st, be) -> {
            if (be instanceof ThermalConductorBlockEntity conductor) {
                if (lvl.isClientSide()) {
                    // Client-side: spawn heat / superheat particles based on phase
                    if (lvl.getGameTime() % 10 == 0) {
                        ConductorPhase phase = conductor.getCurrentTemp() > 90.0f
                                ? ConductorPhase.SUPERHEAT
                                : conductor.getCurrentTemp() > 60.0f
                                ? ConductorPhase.HEAT_3
                                : conductor.getCurrentTemp() > 35.0f
                                ? ConductorPhase.HEAT_2
                                : conductor.getCurrentTemp() > 25.0f
                                ? ConductorPhase.HEAT_1
                                : ConductorPhase.IDLE;
                        double px = pos.getX() + 0.5;
                        double py = pos.getY() + 0.5;
                        double pz = pos.getZ() + 0.5;
                        switch (phase) {
                            case HEAT_1 -> ThermalParticles.spawnHeat(lvl, px, py, pz, 0.3f);
                            case HEAT_2 -> ThermalParticles.spawnHeat(lvl, px, py, pz, 0.6f);
                            case HEAT_3 -> ThermalParticles.spawnHeat(lvl, px, py, pz, 0.9f);
                            case SUPERHEAT -> ThermalParticles.spawnSuperheat(lvl, px, py, pz);
                            default -> {}
                        }
                    }
                } else {
                    ThermalConductorBlockEntity.tick(lvl, pos, st, conductor);
                }
            }
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            tooltip.add(Component.empty());
            tooltip.add(Component.literal("Summary").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal(" ")
                    .append(Component.translatable(this.getDescriptionId() + ".summary"))
                    .withStyle(ChatFormatting.DARK_GRAY));

            tooltip.add(Component.empty());
            tooltip.add(Component.literal("Usage & Behavior").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal(" ")
                    .append(Component.translatable(this.getDescriptionId() + ".usage_1"))
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.literal(" ")
                    .append(Component.translatable(this.getDescriptionId() + ".usage_2"))
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.empty());
            tooltip.add(Component.literal("Hold ")
                    .withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.literal("[Shift]").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" for Summary").withStyle(ChatFormatting.DARK_GRAY)));
        }

        super.appendHoverText(stack, context, tooltip, flagIn);
    }
}
