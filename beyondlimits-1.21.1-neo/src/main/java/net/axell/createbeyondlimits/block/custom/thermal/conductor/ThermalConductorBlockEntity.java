package net.axell.createbeyondlimits.block.custom.thermal.conductor;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.client.ConductorGogglesProvider;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.hazard.ConductorHazardSystem;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.heat.ConductorHeatHandler;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.state.ConductorPhaseStateMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ThermalConductorBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    private float currentTemp = 25.0f;
    private float flowPercentage = 0.0f;
    private Fluid activeFluid = Fluids.EMPTY;
    private int overheatTicks = 0;
    private BlockPos networkOwner = null;
    private int soundCooldown = 0;

    public ThermalConductorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THERMAL_CONDUCTOR_BE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ThermalConductorBlockEntity be) {
        if (level.isClientSide()) return;

        if (be.soundCooldown > 0) {
            be.soundCooldown--;
        }

        boolean updated = false;

        ConductorPhase targetPhase = ConductorPhaseStateMachine.evaluatePhase(be.activeFluid, be.flowPercentage);
        float targetTemp = ConductorPhaseStateMachine.getTargetTemperature(targetPhase);

        boolean tempChanged = Math.abs(be.currentTemp - targetTemp) > 0.5f;
        if (tempChanged) {
            be.currentTemp += (targetTemp - be.currentTemp) * 0.1f;
            updated = true;
        } else if (be.currentTemp != targetTemp) {
            be.currentTemp = targetTemp;
            updated = true;
        }

        if (ConductorPhaseStateMachine.updateWorldState(level, pos, state, targetPhase)) {
            ConductorHeatHandler.tickBasinHeating(level, pos, targetPhase);
        }

        int newOverheatTicks = ConductorHazardSystem.tickStallExplosion(
                level, pos, be.activeFluid, be.flowPercentage, be.overheatTicks);
        if (newOverheatTicks != be.overheatTicks) {
            be.overheatTicks = newOverheatTicks;
            updated = true;
        }

        ConductorHazardSystem.tickEnvironmentalMelting(level, pos, be.currentTemp);

        if (updated) {
            be.notifyUpdate();
        }
    }

    public void setNetworkState(BlockPos owner, Fluid fluid, float flowPercentage) {
        boolean changed = this.networkOwner == null || !this.networkOwner.equals(owner)
                || this.activeFluid != fluid || this.flowPercentage != flowPercentage;
        this.networkOwner = owner;
        this.activeFluid = fluid;
        this.flowPercentage = flowPercentage;
        if (changed) {
            notifyUpdate();
        }
    }

    public void releaseNetworkState(BlockPos owner) {
        if (this.networkOwner == null || !this.networkOwner.equals(owner)) {
            return;
        }
        this.networkOwner = null;
        this.activeFluid = Fluids.EMPTY;
        this.flowPercentage = 0.0f;
        this.overheatTicks = 0;
        notifyUpdate();
    }

    private void notifyUpdate() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        ConductorGogglesProvider.appendGoggleTooltips(tooltip, currentTemp, flowPercentage, activeFluid);
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Temp", currentTemp);
        tag.putFloat("Flow", flowPercentage);
        tag.putInt("OverheatTicks", overheatTicks);
        tag.putString("Fluid", BuiltInRegistries.FLUID.getKey(activeFluid).toString());
        if (networkOwner != null) {
            tag.putLong("NetworkOwner", networkOwner.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.currentTemp = tag.getFloat("Temp");
        this.flowPercentage = tag.getFloat("Flow");
        this.overheatTicks = tag.getInt("OverheatTicks");
        if (tag.contains("Fluid")) {
            this.activeFluid = BuiltInRegistries.FLUID.get(ResourceLocation.parse(tag.getString("Fluid")));
        }
        this.networkOwner = tag.contains("NetworkOwner") ? BlockPos.of(tag.getLong("NetworkOwner")) : null;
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

    public float getCurrentTemp() { return currentTemp; }
    public float getFlowPercentage() { return flowPercentage; }
    public Fluid getActiveFluid() { return activeFluid; }
    public int getOverheatTicks() { return overheatTicks; }
}
