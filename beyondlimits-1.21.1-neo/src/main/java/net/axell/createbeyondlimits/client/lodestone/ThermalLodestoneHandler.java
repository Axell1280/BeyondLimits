package net.axell.createbeyondlimits.client.lodestone;

import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.block.custom.thermal.ThermalOutflowBlock;
import net.axell.createbeyondlimits.block.custom.thermal.ThermalPipeBlock;
import net.axell.createbeyondlimits.block.custom.thermal.ThermalSiphonDrainBlock;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.ThermalConductorBlock;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.ConductorPhase;
import net.axell.createbeyondlimits.block.entity.thermal.ThermalOutflowBlockEntity;
import net.axell.createbeyondlimits.block.entity.thermal.ThermalPipeBlockEntity;
import net.axell.createbeyondlimits.block.entity.thermal.ThermalSiphonDrainBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Client-only handler that activates Lodestone thermal bloom / heat-haze post-processing
 * when the player is near an active thermal block, and disables it when they move away.
 *
 * All Lodestone access is routed through {@link LodestoneIntegration}.
 */
@EventBusSubscriber(modid = BeyondLimits.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class ThermalLodestoneHandler {

    private static int tickCounter = 0;
    private static boolean effectActive = false;

    // Scan radius (blocks) around the player for thermal activity
    private static final int SCAN_RADIUS = 16;
    // Rescan interval in ticks (20 ticks = 1 second)
    private static final int RESCAN_INTERVAL = 20;

    private ThermalLodestoneHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(LevelTickEvent.Post event) {
        var level = event.getLevel();
        if (!level.isClientSide) {
            return;
        }

        var player = Minecraft.getInstance().player;
        if (player == null || player.level() == null) {
            return;
        }

        if (!LodestoneIntegration.isLodestoneReady()) {
            return;
        }

        tickCounter++;
        if (tickCounter < RESCAN_INTERVAL) {
            return;
        }
        tickCounter = 0;

        boolean nearbyThermal = scanForThermalActivity(player.level(), player.blockPosition(), SCAN_RADIUS);

        if (nearbyThermal && !effectActive) {
            LodestoneIntegration.enableThermalBloom();
            LodestoneIntegration.enableHeatHaze();
            effectActive = true;
        } else if (!nearbyThermal && effectActive) {
            LodestoneIntegration.disableThermalBloom();
            LodestoneIntegration.disableHeatHaze();
            effectActive = false;
        }
    }

    /**
     * Scans a cubic region around {@code center} for any active thermal block.
     */
    private static boolean scanForThermalActivity(Level level, BlockPos center, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (!level.hasChunkAt(pos)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    Object block = state.getBlock();

                    if (block instanceof ThermalConductorBlock) {
                        ConductorPhase phase = state.getValue(ThermalConductorBlock.PHASE);
                        if (phase != ConductorPhase.IDLE) {
                            return true;
                        }
                    } else if (block instanceof ThermalOutflowBlock) {
                        var be = level.getBlockEntity(pos);
                        if (be instanceof ThermalOutflowBlockEntity outflowBe) {
                            if (outflowBe.hasFluid() || outflowBe.isActive()) {
                                return true;
                            }
                        }
                    } else if (block instanceof ThermalSiphonDrainBlock) {
                        var be = level.getBlockEntity(pos);
                        if (be instanceof ThermalSiphonDrainBlockEntity siphonBe) {
                            if (siphonBe.getCurrentStatus() == ThermalSiphonDrainBlockEntity.StatusReason.ACTIVE) {
                                return true;
                            }
                        }
                    } else if (block instanceof ThermalPipeBlock) {
                        var be = level.getBlockEntity(pos);
                        if (be instanceof ThermalPipeBlockEntity pipeBe) {
                            if (pipeBe.hasFluid()) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
}
