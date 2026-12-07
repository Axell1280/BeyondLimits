package net.axell.createbeyondlimits;


import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.axell.createbeyondlimits.client.lodestone.LodestoneIntegration;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = BeyondLimits.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = BeyondLimits.MODID, value = Dist.CLIENT)
public class BeyondLimitsClient {
    public BeyondLimitsClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Initialize Lodestone post-processors for thermal bloom / heat-haze effects
        event.enqueueWork(() -> {
            LodestoneIntegration.init();
        });
    }
}
