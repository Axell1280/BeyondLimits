package net.axell.createbeyondlimits.block.custom.thermal;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.axell.createbeyondlimits.block.entity.thermal.ThermalOutflowBlockEntity;
import net.axell.createbeyondlimits.client.particle.ThermalParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ThermalOutflowBlock extends DirectionalBlock implements EntityBlock, IWrenchable {

    public static final MapCodec<ThermalOutflowBlock> CODEC = simpleCodec(ThermalOutflowBlock::new);

    public ThermalOutflowBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.DOWN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction target = context.getClickedFace();
        if (target == Direction.UP) {
            target = Direction.DOWN;
        }
        return this.defaultBlockState().setValue(FACING, target);
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        var be = level.getBlockEntity(pos);
        if (be instanceof ThermalOutflowBlockEntity outflowBe) {
            if (outflowBe.hasFluid() || outflowBe.isActive()) {
                return 8;
            }
        }
        return 0;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ThermalOutflowBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (lvl, pos, st, be) -> {
            if (be instanceof ThermalOutflowBlockEntity outflowBe) {
                if (lvl.isClientSide()) {
                    // Client-side: spawn steam when buffer has fluid, burst when actively dumping
                    if (lvl.getGameTime() % 10 == 0 && !outflowBe.getInternalBuffer().isEmpty()) {
                        double px = pos.getX() + 0.5;
                        double py = pos.getY() + 0.5;
                        double pz = pos.getZ() + 0.5;
                        ThermalParticles.spawnSteam(lvl, px, py, pz);
                        if (outflowBe.isActive()) {
                            ThermalParticles.spawnBurst(lvl, px, py, pz);
                        }
                    }
                } else {
                    outflowBe.serverTick(lvl, pos, st);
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