package net.axell.createbeyondlimits.client;

import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = "createbeyondlimits", bus = EventBusSubscriber.Bus.MOD)
public class ModCapabilities {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Expose IFluidHandler on the sprinkler's DOWN face only.
        // This replaces FluidTransportBehaviour and stops pipes connecting from all sides.
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.SPRINKLER.get(),
                (be, side) -> (side == null || side == Direction.DOWN)
                        ? be.getFluidHandler()
                        : null
        );
    }
}