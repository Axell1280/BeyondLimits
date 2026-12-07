package net.axell.createbeyondlimits.advancement;

import net.axell.createbeyondlimits.BeyondLimits; // your mod's main class / MOD_ID
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;

import java.util.function.Supplier;

public class ModCriteria {
    public static final DeferredRegister<net.minecraft.advancements.CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, BeyondLimits.MODID);

    // Existing
    public static final Supplier<RitualStartedTrigger> RITUAL_STARTED = TRIGGERS.register("ritual_started", RitualStartedTrigger::new);
    public static final Supplier<AnchorClaimedTrigger> ANCHOR_CLAIMED = TRIGGERS.register("anchor_claimed", AnchorClaimedTrigger::new);

    // New Sprinkler Triggers
    public static final Supplier<SimpleTrigger> SPRINKLER_CONNECTED = TRIGGERS.register("sprinkler_connected", SimpleTrigger::new);
    public static final Supplier<SimpleTrigger> SPRINKLER_HYDRATION = TRIGGERS.register("sprinkler_hydration", SimpleTrigger::new);
    public static final Supplier<SimpleTrigger> SPRINKLER_TRANSFORMATION = TRIGGERS.register("sprinkler_transformation", SimpleTrigger::new);
    public static final Supplier<SimpleTrigger> SPRINKLER_ACCELERATION = TRIGGERS.register("sprinkler_acceleration", SimpleTrigger::new);

    // Thermal Triggers
    public static final Supplier<SimpleTrigger> THERMAL_FIRST_FLOW = TRIGGERS.register("thermal_first_flow", SimpleTrigger::new);
    public static final Supplier<SimpleTrigger> THERMAL_POOL_TAPPED = TRIGGERS.register("thermal_pool_tapped", SimpleTrigger::new);
    public static final Supplier<SimpleTrigger> THERMAL_LOOP_FORMED = TRIGGERS.register("thermal_loop_formed", SimpleTrigger::new);
    public static final Supplier<SimpleTrigger> THERMAL_FULL_FLOW = TRIGGERS.register("thermal_full_flow", SimpleTrigger::new);
    public static final Supplier<SimpleTrigger> THERMAL_PARALLEL_SPLIT = TRIGGERS.register("thermal_parallel_split", SimpleTrigger::new);
    public static final Supplier<SimpleTrigger> THERMAL_CONVERGENCE = TRIGGERS.register("thermal_convergence", SimpleTrigger::new);
    public static final Supplier<SimpleTrigger> THERMAL_LONG_HAUL = TRIGGERS.register("thermal_long_haul", SimpleTrigger::new);
    public static final Supplier<SimpleTrigger> THERMAL_EXTINCTION = TRIGGERS.register("thermal_extinction", SimpleTrigger::new);

    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}