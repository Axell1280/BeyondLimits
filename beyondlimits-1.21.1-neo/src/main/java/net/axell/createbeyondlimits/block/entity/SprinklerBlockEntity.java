package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.advancement.ModCriteria;
import net.axell.createbeyondlimits.advancement.SimpleTrigger;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;
import java.util.function.Supplier;

public class SprinklerBlockEntity extends KineticBlockEntity implements IHaveGoggleInformation {

    public SmartFluidTankBehaviour fluidBehaviour;
    private int tickCounter = 0;
    private boolean connectionAcknowledged = false;

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPRINKLER.get(), pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        this.fluidBehaviour = SmartFluidTankBehaviour.single(this, 1000);
        this.fluidBehaviour.forbidExtraction();
        behaviours.add(this.fluidBehaviour);
    }

    public IFluidHandler getFluidHandler() {
        return fluidBehaviour.getPrimaryHandler();
    }

    public float getEffectiveSpeed() {
        if (level == null) return getSpeed();
        var belowBE = level.getBlockEntity(this.getBlockPos().below());
        if (belowBE instanceof MechanicalRotaryJointBlockEntity mrj) {
            return -mrj.getSpeed();
        }
        return this.getSpeed();
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null) return;

        boolean hasFluid = fluidBehaviour != null && !fluidBehaviour.getPrimaryHandler().getFluidInTank(0).isEmpty();
        float speed = getEffectiveSpeed();
        boolean isRunning = Math.abs(speed) > 0.01f && hasFluid;

        if (level.isClientSide) {
            if (isRunning) {
                if (!connectionAcknowledged) {
                    connectionAcknowledged = true;
                    for (int i = 0; i < 15; i++) {
                        level.addParticle(ParticleTypes.HAPPY_VILLAGER,
                                worldPosition.getX() + 0.5 + (level.random.nextDouble() - 0.5),
                                worldPosition.getY() + 0.5,
                                worldPosition.getZ() + 0.5 + (level.random.nextDouble() - 0.5),
                                0, 0.1, 0);
                    }
                }
                var tank = fluidBehaviour.getPrimaryHandler();
                var fluidType = tank.getFluidInTank(0).getFluid();
                SimpleParticleType particleType = ParticleTypes.SPLASH;

                if (fluidType.isSame(Fluids.LAVA) || fluidType.is(FluidTags.LAVA)) {
                    particleType = ParticleTypes.LAVA;
                } else if (isCreateHoney(fluidType)) {
                    particleType = ParticleTypes.FALLING_HONEY;
                }

                long time = level.getGameTime();
                float absSpeed = Math.abs(speed);
                float visualSpeed = absSpeed >= 64f ? 64f : (absSpeed >= 32f ? 32f : 16f);
                float angle = (time * visualSpeed * 0.5f) % 360f;
                float radians = (float) Math.toRadians(angle);

                double sprayForce = 0.15;
                double vx1 = Math.sin(radians) * sprayForce;
                double vz1 = Math.cos(radians) * sprayForce;

                level.addParticle(particleType, worldPosition.getX() + 0.5, worldPosition.getY() + 0.8, worldPosition.getZ() + 0.5, vx1, 0.05, vz1);
                level.addParticle(particleType, worldPosition.getX() + 0.5, worldPosition.getY() + 0.8, worldPosition.getZ() + 0.5, -vx1, 0.05, -vz1);
            } else {
                connectionAcknowledged = false;
            }
            return;
        }

        if (isRunning) {
            if (!connectionAcknowledged) {
                var belowBE = level.getBlockEntity(worldPosition.below());
                if (belowBE instanceof MechanicalRotaryJointBlockEntity || belowBE instanceof MechanicalRotaryUnionBlockEntity) {
                    connectionAcknowledged = true;
                    level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.NOTE_BLOCK_CHIME.value(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0f, 1.0f);
                    triggerAdvancement(ModCriteria.SPRINKLER_CONNECTED);
                }
            }

            var tank = fluidBehaviour.getPrimaryHandler();
            tickCounter++;
            int targetInterval = Math.max(5, (int) (80.0f / Math.abs(speed)));
            if (tickCounter >= targetInterval) {
                tickCounter = 0;
                executeSprinklerCycle(tank, Math.abs(speed));
            }
        } else {
            connectionAcknowledged = false;
        }
    }

    private void triggerAdvancement(Supplier<SimpleTrigger> trigger) {
        if (level instanceof ServerLevel serverLevel) {
            for (ServerPlayer player : serverLevel.players()) {
                if (player.distanceToSqr(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ()) < 100) {
                    trigger.get().trigger(player);
                }
            }
        }
    }

    private void executeSprinklerCycle(IFluidHandler tank, float rpm) {
        FluidStack fluidStack = tank.getFluidInTank(0);
        int costPerCycle = 25;

        if (fluidStack.getAmount() < costPerCycle) return;

        int radius = Math.max(1, Mth.floor(rpm / 8.0));
        Fluid fluid = fluidStack.getFluid();
        boolean hasValidTargetsInRange = false;

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z > radius * radius) continue;

                BlockPos targetPos = null;

                for (int i = 1; i <= 5; i++) {
                    BlockPos checkPos = worldPosition.offset(x, -i, z);
                    BlockState checkState = level.getBlockState(checkPos);

                    if (checkState.getBlock() instanceof FarmBlock || checkState.is(Blocks.DIRT) || checkState.is(Blocks.GRASS_BLOCK)) {
                        targetPos = checkPos;
                        break;
                    }

                    if (checkState.getBlock() instanceof CropBlock) {
                        targetPos = checkPos.below();
                        break;
                    }
                }

                if (targetPos == null) {
                    targetPos = worldPosition.offset(x, -3, z);
                }

                BlockState targetState = level.getBlockState(targetPos);

                if (targetState.getBlock() instanceof FarmBlock) {
                    hasValidTargetsInRange = true;
                } else if (isCreateHoney(fluid) && level.getBlockState(targetPos.above()).getBlock() instanceof CropBlock) {
                    hasValidTargetsInRange = true;
                }

                applyFluidEffect(targetPos, fluid);
            }
        }

        if (hasValidTargetsInRange) {
            tank.drain(new FluidStack(fluid, costPerCycle), IFluidHandler.FluidAction.EXECUTE);
            notifyUpdate();
            setChanged();
        }
    }

    private boolean applyFluidEffect(BlockPos pos, Fluid fluid) {
        BlockState state = level.getBlockState(pos);

        if (fluid.isSame(Fluids.WATER) || fluid.is(FluidTags.WATER)) {
            if (state.getBlock() instanceof FarmBlock && state.getValue(FarmBlock.MOISTURE) < 7) {
                level.setBlock(pos, state.setValue(FarmBlock.MOISTURE, 7), 3);
                triggerAdvancement(ModCriteria.SPRINKLER_HYDRATION);
                return true;
            }
        }

        if (fluid.isSame(Fluids.LAVA) || fluid.is(FluidTags.LAVA)) {
            if (state.getBlock() instanceof FarmBlock) {
                if (level.random.nextInt(100) < 2) {
                    BlockState conversionState = level.random.nextBoolean() ? Blocks.TUFF.defaultBlockState() : Blocks.GRANITE.defaultBlockState();
                    level.setBlock(pos, conversionState, 3);
                    triggerAdvancement(ModCriteria.SPRINKLER_TRANSFORMATION);
                    return true;
                }
            }
        }

        if (isCreateHoney(fluid)) {
            BlockPos cropPos = pos.above();
            BlockState cropState = level.getBlockState(cropPos);

            if (cropState.getBlock() instanceof CropBlock crop && !crop.isMaxAge(cropState)) {
                if (level instanceof ServerLevel serverLevel && serverLevel.random.nextInt(100) < 30) {
                    crop.growCrops(serverLevel, cropPos, cropState);
                    triggerAdvancement(ModCriteria.SPRINKLER_ACCELERATION);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isCreateHoney(Fluid fluid) {
        ResourceLocation fluidKey = net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(fluid);
        return fluidKey.getNamespace().equals("create") && fluidKey.getPath().equals("honey");
    }

    public IFluidHandler getCapabilityFluidHandler(Direction contextSide) {
        if (this.fluidBehaviour != null) {
            return this.fluidBehaviour.getPrimaryHandler();
        }
        return null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.translatable("createbeyondlimits.sprinkler.goggles.header").withStyle(ChatFormatting.WHITE));

        if (fluidBehaviour == null) return true;
        var tank = fluidBehaviour.getPrimaryHandler();
        var fluidStack = tank.getFluidInTank(0);

        if (fluidStack.isEmpty()) {
            tooltip.add(Component.literal("  ").append(Component.literal("Empty").withStyle(ChatFormatting.GRAY)));
        } else {
            tooltip.add(Component.literal("  ")
                    .append(fluidStack.getHoverName().copy().withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" " + fluidStack.getAmount() + " / " + tank.getTankCapacity(0) + " mB")
                            .withStyle(ChatFormatting.GREEN)));

            Fluid fluid = fluidStack.getFluid();
            String modeTxt = "Irrigation";
            ChatFormatting modeColor = ChatFormatting.BLUE;

            if (fluid.isSame(Fluids.LAVA) || fluid.is(FluidTags.LAVA)) {
                modeTxt = "Transmutation";
                modeColor = ChatFormatting.RED;
            } else if (isCreateHoney(fluid)) {
                modeTxt = "Accelerated Growth";
                modeColor = ChatFormatting.GOLD;
            }

            tooltip.add(Component.literal("  Mode: ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.literal(modeTxt).withStyle(modeColor)));
        }

        double rpm = Math.abs(getEffectiveSpeed());
        double radius = rpm / 8.0;

        tooltip.add(Component.literal("  Working Area: ").withStyle(ChatFormatting.DARK_GRAY)
                .append(Component.literal(String.format("%.1f", radius) + " blocks").withStyle(ChatFormatting.WHITE)));

        return true;
    }
}