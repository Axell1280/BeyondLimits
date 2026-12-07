# MISC - All Miscellaneous Classes (Core, Advancement, Config, Event, Mixin, Networking, Ponder, Sound, Util, World)

## Core

### BeyondLimits.java
`src/main/java/net/axell/createbeyondlimits/BeyondLimits.java`
```java
package net.axell.createbeyondlimits;

import com.mojang.logging.LogUtils;
import net.axell.createbeyondlimits.advancement.ModCriteria;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.ModBlocks;
import net.axell.createbeyondlimits.client.CBLPartialModels;
import net.axell.createbeyondlimits.client.render.AromaDisperserRenderer;
import net.axell.createbeyondlimits.client.render.MechanicalRotaryJointRenderer;
import net.axell.createbeyondlimits.client.render.MechanicalRotaryUnionRenderer;
import net.axell.createbeyondlimits.client.render.SprinklerRenderer;
import net.axell.createbeyondlimits.config.ModConfigs;
import net.axell.createbeyondlimits.item.ModCreativeModeTabs;
import net.axell.createbeyondlimits.item.Moditems;
import net.axell.createbeyondlimits.ponder.BeyondLimitsPonderPlugin;
import net.axell.createbeyondlimits.sound.ModSounds;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.GameRules;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

@Mod(BeyondLimits.MODID)
public class BeyondLimits {
    public static final String MODID = "createbeyondlimits";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static int breedingChance = 300;
    public static GameRules.Key<GameRules.BooleanValue> RULE_NATURAL_BREEDING;

    public BeyondLimits(IEventBus modEventBus, ModContainer modContainer) {
        // Registering modern NeoForge subsystems
        ModBlocks.register(modEventBus);
        Moditems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);
        ModSounds.register(modEventBus);
        ModCriteria.register(modEventBus);

        // Configuration loader registration
        ModConfigs.register();

        // Mod bus setup listeners
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerWorldGen);

        // Global Game bus setup registration
        NeoForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            RULE_NATURAL_BREEDING = GameRules.register("doNaturalBreeding",
                    GameRules.Category.SPAWNING, GameRules.BooleanValue.create(true));
        });
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("beyondlimits")
                .then(net.minecraft.commands.Commands.literal("breedingFrequency")
                        .requires(source -> source.hasPermission(2))
                        .then(net.minecraft.commands.Commands.argument("value", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1))
                                .executes(context -> {
                                    int newValue = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "value");
                                    BeyondLimits.breedingChance = newValue;

                                    context.getSource().sendSuccess(() ->
                                            net.minecraft.network.chat.Component.literal("§bBreeding chance is now 1 in " + newValue), true);
                                    return 1;
                                })
                        )
                )
        );
    }

    private void registerWorldGen(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // World generation placement rules go here
        });
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("Beyond Limits server initialization complete.");
    }

    // Fixed package layout for the modern EventBusSubscriber import on Client setup
    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                // Initialize custom Ponder layouts
                PonderIndex.addPlugin(new BeyondLimitsPonderPlugin());

                // Register 1.21.1 Block Entity renderers natively
                BlockEntityRenderers.register(ModBlockEntities.AROMA_DISPERSER.get(), AromaDisperserRenderer::new);
                BlockEntityRenderers.register(ModBlockEntities.SPRINKLER.get(), SprinklerRenderer::new);
                BlockEntityRenderers.register(ModBlockEntities.ROTARY_JOINT.get(), MechanicalRotaryJointRenderer::new);
                BlockEntityRenderers.register(ModBlockEntities.ROTARY_UNION.get(), MechanicalRotaryUnionRenderer::new);

                // Load assets handled by Create engine partial configurations
                CBLPartialModels.init();
            });
        }
    }
}
```

### BeyondLimitsClient.java
`src/main/java/net/axell/createbeyondlimits/BeyondLimitsClient.java`
```java
package net.axell.createbeyondlimits;


import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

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

    }
}
```

### Config.java
`src/main/java/net/axell/createbeyondlimits/Config.java`
```java
package net.axell.createbeyondlimits;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue LOG_DIRT_BLOCK = BUILDER
            .comment("Whether to log the dirt block on common setup")
            .define("logDirtBlock", true);

    public static final ModConfigSpec.IntValue MAGIC_NUMBER = BUILDER
            .comment("A magic number")
            .defineInRange("magicNumber", 42, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.ConfigValue<String> MAGIC_NUMBER_INTRODUCTION = BUILDER
            .comment("What you want the introduction message to be for the magic number")
            .define("magicNumberIntroduction", "The magic number is... ");

    // a list of strings that are treated as resource locations for items
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_STRINGS = BUILDER
            .comment("A list of items to log on common setup.")
            .defineListAllowEmpty("items", List.of("minecraft:iron_ingot"), () -> "", Config::validateItemName);

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemName));
    }
}
```

## Advancement

### AnchorClaimedTrigger.java
`src/main/java/net/axell/createbeyondlimits/advancement/AnchorClaimedTrigger.java`
```java
package net.axell.createbeyondlimits.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import java.util.Optional;

public class AnchorClaimedTrigger extends SimpleCriterionTrigger<AnchorClaimedTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, triggerInstance -> true);
    }

    // Use this pattern for BOTH triggers
    public record TriggerInstance(Optional<ContextAwarePredicate> player) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player)
        ).apply(instance, TriggerInstance::new));

        // Add this helper to allow for an empty trigger
        public static TriggerInstance any() {
            return new TriggerInstance(Optional.empty());
        }
    }
}
```

### ModCriteria.java
`src/main/java/net/axell/createbeyondlimits/advancement/ModCriteria.java`
```java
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

    public static final Supplier<RitualStartedTrigger> RITUAL_STARTED =
            TRIGGERS.register("ritual_started", RitualStartedTrigger::new);

    public static final Supplier<AnchorClaimedTrigger> ANCHOR_CLAIMED =
            TRIGGERS.register("anchor_claimed", AnchorClaimedTrigger::new);

    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
```

### RitualStartedTrigger.java
`src/main/java/net/axell/createbeyondlimits/advancement/RitualStartedTrigger.java`
```java
package net.axell.createbeyondlimits.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import java.util.Optional;

public class RitualStartedTrigger extends SimpleCriterionTrigger<RitualStartedTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, triggerInstance -> true);
    }

    // Use this pattern for BOTH triggers
    public record TriggerInstance(Optional<ContextAwarePredicate> player) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player)
        ).apply(instance, TriggerInstance::new));

        // Add this helper to allow for an empty trigger
        public static TriggerInstance any() {
            return new TriggerInstance(Optional.empty());
        }
    }
}
```

## Config

### ModConfigs.java
`src/main/java/net/axell/createbeyondlimits/config/ModConfigs.java`
```java
package net.axell.createbeyondlimits.config;

import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ModConfigs {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    // Mechanics Category
    public static final ModConfigSpec.BooleanValue ENABLE_NATURAL_BREEDING;
    public static final ModConfigSpec.DoubleValue BREEDING_CHANCE_PERCENT;

    // Fragrance Category
    public static final ModConfigSpec.IntValue FRAGRANCE_REBIND_DAMAGE;

    // Ritual Category
    public static final ModConfigSpec.IntValue RITUAL_PARTICLE_MULTIPLIER;
    public static final ModConfigSpec.IntValue RITUAL_DURATION_TICKS;

    static {

        // --- ANIMAL MECHANICS ---
        BUILDER.push("Animal Mechanics");

        ENABLE_NATURAL_BREEDING = BUILDER
                .comment("Whether animals should randomly fall in love and breed on their own.")
                .define("enableNaturalBreeding", true);

        BREEDING_CHANCE_PERCENT = BUILDER
                .comment("The percentage chance (0.0 to 100.0) for an animal to seek a partner every 20 seconds.")
                .defineInRange("breedingChancePercent", 0.33D, 0.0D, 100.0D);

        BUILDER.pop();

        // --- FRAGRANCE SETTINGS ---
        BUILDER.push("Fragrance System");

        FRAGRANCE_REBIND_DAMAGE = BUILDER
                .comment("The amount of damage (in half-hearts) dealt when trying to bind to a new fragrance while already bound.")
                .defineInRange("rebindDamage", 2, 0, 20);

        BUILDER.pop();

        // --- RITUAL SETTINGS ---
        BUILDER.push("Anchor Ritual");

        RITUAL_PARTICLE_MULTIPLIER = BUILDER
                .comment(
                        "Multiplies the amount of particles in the Anchor ritual. Default is 1.",
                        "Increase this if your PC can handle it, or decrease it if you experience lag."
                )
                .defineInRange("particleMultiplier", 1, 1, 20);

        RITUAL_DURATION_TICKS = BUILDER
                .comment("The total length of the ritual in ticks (20 ticks = 1 second). Default is 6000 (5 minutes).")
                .defineInRange("ritualDurationTicks", 6000, 1200, 72000);

        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    public static void register() {
        ModLoadingContext.get().getActiveContainer().registerConfig(
                ModConfig.Type.COMMON,
                SPEC,
                "createbeyondlimits-common.toml"
        );
    }
}
```

## Event

### ModEvents.java
`src/main/java/net/axell/createbeyondlimits/event/ModEvents.java`
```java
package net.axell.createbeyondlimits.event;

import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.block.ModBlocks;
import net.axell.createbeyondlimits.config.ModConfigs;
import net.axell.createbeyondlimits.world.SoulLinkData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;


import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = BeyondLimits.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ModEvents {


    @SubscribeEvent
    public static void onGhastTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Ghast)) return;

        LivingEntity target = event.getOriginalAboutToBeSetTarget();

        if (target instanceof Player player) {
            if (player.level().dimension() == Level.NETHER && !player.level().isClientSide) {
                if (isAnchored(player)) {
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onWitherApplicable(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof Player player
                && event.getEffectInstance().getEffect() == MobEffects.WITHER) {

            if (isAnchored(player)) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }
    }

    @SubscribeEvent
    public static void onPiglinTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Piglin)) return;

        LivingEntity target = event.getOriginalAboutToBeSetTarget();

        if (target instanceof Player player) {
            if (player.level().dimension() == Level.NETHER && !player.level().isClientSide) {

                SoulLinkData data = SoulLinkData.get((ServerLevel) player.level());

                if (data.isPlayerBoundToType(player.getUUID(), "bastion")) {
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onBruteAttack(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player
                && event.getSource().getEntity() instanceof PiglinBrute) {

            if (player.level().dimension() == Level.NETHER && !player.level().isClientSide) {

                SoulLinkData data = SoulLinkData.get((ServerLevel) player.level());

                if (data.isPlayerBoundToType(player.getUUID(), "bastion")) {
                    event.setAmount(event.getAmount() * 0.5f);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onAnimalTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();

        if (!(entity instanceof Animal animal)) return;
        if (entity.level().isClientSide) return;

        if (!ModConfigs.ENABLE_NATURAL_BREEDING.get()) return;

        if (entity.tickCount % 400 != 0) return;

        if (animal.getAge() != 0 || animal.isInLove()) return;

        double roll = entity.level().random.nextDouble() * 100.0;

        if (roll >= ModConfigs.BREEDING_CHANCE_PERCENT.get()) return;

        List<Animal> partners =
                entity.level().getEntitiesOfClass(Animal.class, animal.getBoundingBox().inflate(8.0D));

        if (partners.size() < 2 || partners.size() >= 16) return;

        for (Animal partner : partners) {
            if (partner == animal) continue;

            if (partner.getClass() == animal.getClass()
                    && partner.getAge() == 0
                    && !partner.isInLove()) {

                animal.setInLove(null);
                partner.setInLove(null);
                break;
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();

        if (level.dimension() != Level.NETHER) return;

        if (!level.isClientSide) {
            SoulLinkData data = SoulLinkData.get((ServerLevel) level);
            handleLinkEffects((ServerPlayer) player, data, level);
        }

        if (isAnchored(player) && player.isInLava()) {
            Vec3 look = player.getLookAngle();
            double speedMult = 0.25;

            if (player.zza != 0 || player.xxa != 0) {
                Vec3 forward = look.scale(player.zza * speedMult);
                Vec3 side = look.yRot((float) Math.PI / 2f).scale(player.xxa * speedMult);

                Vec3 finalVel = forward.add(side);

                player.setDeltaMovement(finalVel.x, finalVel.y * 0.9, finalVel.z);
                player.hurtMarked = true;
            }
        }
    }

    @SubscribeEvent
    public static void onComputeFog(ViewportEvent.RenderFog event) {
        if (event.getCamera().getEntity() instanceof Player player && player.isInLava()) {
            if (isAnchored(player)) {
                event.setNearPlaneDistance(4.0f);
                event.setFarPlaneDistance(24.0f);
                event.setCanceled(true);
            }
        }
    }

    private static void handleLinkEffects(ServerPlayer serverPlayer, SoulLinkData data, Level level) {
        Map<String, BlockPos> links = data.getAllLinks(serverPlayer.getUUID());

        for (String type : links.keySet()) {
            BlockPos pos = links.get(type);

            if (!level.getBlockState(pos).is(getBlockForType(type))) {
                data.removeLink(serverPlayer.getUUID(), type);
                serverPlayer.displayClientMessage(
                        Component.literal("§8The " + type + " link has been severed..."),
                        true
                );
                continue;
            }

            switch (type) {
                case "malice" -> {
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0, true, true));
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 120, 1, true, true));
                }
                case "cinder" -> {
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, true, true));
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 1, true, true));
                }
                case "bastion" -> {
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, true, true));
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.LUCK, 120, 0, true, true));
                }
                case "anchor" -> {
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1, true, true));
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, true, true));
                }
            }
        }
    }

    private static boolean isAnchored(Player player) {
        return player.hasEffect(MobEffects.DAMAGE_RESISTANCE)
                && player.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier() >= 1;
    }

    private static net.minecraft.world.level.block.Block getBlockForType(String type) {
        return switch (type) {
            case "malice" -> ModBlocks.FRAGRANCE_MALICE.get();
            case "cinder" -> ModBlocks.FRAGRANCE_CINDER.get();
            case "bastion" -> ModBlocks.FRAGRANCE_BASTION.get();
            case "anchor" -> ModBlocks.INTENSIFIED_ANCHOR.get();
            default -> net.minecraft.world.level.block.Blocks.AIR;
        };
    }
}
```

### TotemEventHandler.java
`src/main/java/net/axell/createbeyondlimits/event/TotemEventHandler.java`
```java
package net.axell.createbeyondlimits.event;

import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.item.custom.CustomEffectTotemItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@EventBusSubscriber(modid = BeyondLimits.MODID, bus = EventBusSubscriber.Bus.GAME)
public class TotemEventHandler {

    @SubscribeEvent
    public static void onLivingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        // Check if the damage would kill the player
        if (event.getAmount() < player.getHealth()) return;

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();

        ItemStack used = ItemStack.EMPTY;

        if (main.getItem() instanceof CustomEffectTotemItem) {
            used = main;
        } else if (off.getItem() instanceof CustomEffectTotemItem) {
            used = off;
        }

        if (!used.isEmpty()) {
            CustomEffectTotemItem item = (CustomEffectTotemItem) used.getItem();

            event.setCanceled(true);
            player.setHealth(1.0F);

            item.activate(player, used);

            used.shrink(1); // consume the item
        }
    }
}
```

## Mixin

### CreativeModeTabAccessor.java
`src/main/java/net/axell/createbeyondlimits/mixin/CreativeModeTabAccessor.java`
```java
package net.axell.createbeyondlimits.mixin;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Collection;
import java.util.Set;

@Mixin(CreativeModeTab.class)
public interface CreativeModeTabAccessor {
    @Accessor("displayItems")
    void setDisplayItems(Collection<ItemStack> items);

    @Accessor("displayItemsSearchTab")
    void setDisplayItemsSearchTab(Set<ItemStack> items);
}
```

### CreativeModeTabMixin.java
`src/main/java/net/axell/createbeyondlimits/mixin/CreativeModeTabMixin.java`
```java
package net.axell.createbeyondlimits.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.mcexpanded.fancytabsections.FancyTabSections;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mixin(CreativeModeTab.class)
public class CreativeModeTabMixin {
    @WrapMethod(method = "buildContents")
    private void buildContents(CreativeModeTab.ItemDisplayParameters parameters, Operation<Void> original) {
        CreativeModeTab self = (CreativeModeTab)(Object)this;
        ResourceLocation rl = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(self);

        System.out.println("[CBL DEBUG] buildContents called for: " + rl);
        System.out.println("[CBL DEBUG] SECTIONS_MAP keys: " + FancyTabSections.SECTIONS_MAP.keySet());
        System.out.println("[CBL DEBUG] ITEMS_MAP keys: " + FancyTabSections.ITEMS_MAP.keySet());

        if (FancyTabSections.SECTIONS_MAP.containsKey(rl)) {
            List<ItemStack> display = FancyTabSections.ITEMS_MAP.get(rl);
            System.out.println("[CBL DEBUG] display is null? " + (display == null));
            if (display != null) {
                System.out.println("[CBL DEBUG] display size: " + display.size());
                ((CreativeModeTabAccessor)self).setDisplayItems(display);
                ((CreativeModeTabAccessor)self).setDisplayItemsSearchTab(
                        display.stream().filter(s -> !s.isEmpty()).collect(Collectors.toCollection(LinkedHashSet::new))
                );
                return;
            }
        }
        original.call(parameters);
    }
}
```

### CreativeModeInventoryScreenMixin.java
`src/main/java/net/axell/createbeyondlimits/mixin/client/CreativeModeInventoryScreenMixin.java`
```java
package net.axell.createbeyondlimits.mixin.client;

import net.mcexpanded.fancytabsections.FancyTabSections;
import net.mcexpanded.fancytabsections.creativetab.BannerRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenMixin {
    @Shadow private static CreativeModeTab selectedTab;

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void renderBanners(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        ResourceLocation tab = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab);
        if (FancyTabSections.SECTIONS_MAP.containsKey(tab)) {
            BannerRenderer.render((CreativeModeInventoryScreen)(Object)this, guiGraphics,
                    FancyTabSections.SECTIONS_MAP.get(tab));
        }
    }
}
```

### ItemPickerMenuMixin.java
`src/main/java/net/axell/createbeyondlimits/mixin/client/ItemPickerMenuMixin.java`
```java
package net.axell.createbeyondlimits.mixin.client;

import net.mcexpanded.fancytabsections.creativetab.BannerRenderer;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.ItemPickerMenu.class)
public abstract class ItemPickerMenuMixin {
    @Shadow protected abstract int getRowIndexForScroll(float f);

    @Inject(method = "scrollTo", at = @At("HEAD"))
    private void scrollTo(float f, CallbackInfo ci) {
        BannerRenderer.CURRENT_ROW = this.getRowIndexForScroll(f);
    }
}
```

## Networking

### ModNetworking.java
`src/main/java/net/axell/createbeyondlimits/networking/ModNetworking.java`
```java
package net.axell.createbeyondlimits.networking;

import net.axell.createbeyondlimits.BeyondLimits;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

// Automated registry tracking mapping to your MOD event bus
@EventBusSubscriber(modid = BeyondLimits.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModNetworking {

    @SubscribeEvent
    public static void registerNetworks(final RegisterPayloadHandlersEvent event) {
        // Sets up your custom namespace channel with clean automated versioning
        final PayloadRegistrar registrar = event.registrar(BeyondLimits.MODID)
                .versioned("1.0.0");

        // Registers your Totem payload using its static internal TYPE and STREAM_CODEC configurations
        registrar.playToClient(
                TotemActivatePacket.TYPE,
                TotemActivatePacket.STREAM_CODEC,
                TotemActivatePacket::handleClient
        );
    }

    /**
     * Optional utility helper method to keep your custom code clean.
     * Maps to the static method pipeline discovered in your version of NeoForge.
     */
    public static void send(ServerPlayer player, TotemActivatePacket msg) {
        PacketDistributor.sendToPlayer(player, msg);
    }
}
```

### TotemActivatePacket.java
`src/main/java/net/axell/createbeyondlimits/networking/TotemActivatePacket.java`
```java
package net.axell.createbeyondlimits.networking;

import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.item.custom.CustomEffectTotemItem;
import net.axell.createbeyondlimits.item.custom.TotemParticles;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TotemActivatePacket(Item item, double x, double y, double z) implements CustomPacketPayload {

    // 1.21.1 Custom ID registration for your payload
    public static final Type<TotemActivatePacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "totem_activate")
    );

    public static final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, TotemActivatePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(BuiltInRegistries.ITEM.key()), TotemActivatePacket::item,
            ByteBufCodecs.DOUBLE, TotemActivatePacket::x,
            ByteBufCodecs.DOUBLE, TotemActivatePacket::y,
            ByteBufCodecs.DOUBLE, TotemActivatePacket::z,
            TotemActivatePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // Modern unified client-side packet executor mapping
    public static void handleClient(final TotemActivatePacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.item() instanceof CustomEffectTotemItem totem) {
                float[] c = totem.getParticleColor();
                TotemParticles.spawnAt(payload.x(), payload.y(), payload.z(), c[0], c[1], c[2]);
            }
        });
    }
}
```

## Ponder

### BeyondLimitsPonderPlugin.java
`src/main/java/net/axell/createbeyondlimits/ponder/BeyondLimitsPonderPlugin.java`
```java
package net.axell.createbeyondlimits.ponder;

import net.axell.createbeyondlimits.block.ModBlocks;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class BeyondLimitsPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return "createbeyondlimits";
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        // Updated to use vanilla BuiltInRegistries for 1.21.1 NeoForge compatibility
        ResourceLocation bastionId = BuiltInRegistries.ITEM.getKey(ModBlocks.FRAGRANCE_BASTION.get().asItem());
        ResourceLocation maliceId = BuiltInRegistries.ITEM.getKey(ModBlocks.FRAGRANCE_MALICE.get().asItem());
        ResourceLocation cinderId = BuiltInRegistries.ITEM.getKey(ModBlocks.FRAGRANCE_CINDER.get().asItem());
        ResourceLocation anchorId = BuiltInRegistries.ITEM.getKey(ModBlocks.ANCHOR.get().asItem());
        ResourceLocation disperserId = BuiltInRegistries.ITEM.getKey(ModBlocks.AROMA_DISPERSER_BLOCK.get().asItem());

        // Linking items to storyboard animations remains clean and native
        helper.forComponents(bastionId)
                .addStoryBoard(
                        ResourceLocation.fromNamespaceAndPath("createbeyondlimits", "bastion"),
                        ModPonderScenes::bastionScene
                );

        helper.forComponents(maliceId)
                .addStoryBoard(
                        ResourceLocation.fromNamespaceAndPath("createbeyondlimits", "malice"),
                        ModPonderScenes::maliceScene
                );

        helper.forComponents(cinderId)
                .addStoryBoard(
                        ResourceLocation.fromNamespaceAndPath("createbeyondlimits", "cinder"),
                        ModPonderScenes::cinderScene
                );

        helper.forComponents(anchorId)
                .addStoryBoard(
                        ResourceLocation.fromNamespaceAndPath("createbeyondlimits", "int_anch"),
                        ModPonderScenes::anchorRitualScene
                );

        helper.forComponents(disperserId)
                .addStoryBoard(
                        ResourceLocation.fromNamespaceAndPath("createbeyondlimits", "aroma_disperser"),
                        ModPonderScenes::aromaDisperserScene
                );
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        // Optional placeholder setup for custom Ponder UI category groupings
    }
}
```

### ModPonderScenes.java
`src/main/java/net/axell/createbeyondlimits/ponder/ModPonderScenes.java`
```java
package net.axell.createbeyondlimits.ponder;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

public class ModPonderScenes {

    public static void anchorRitualScene(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("anchor_ritual", "The Intensified Anchor Ritual");
        scene.configureBasePlate(0, 0, 9);

        BlockPos anchorPos = new BlockPos(4, 1, 4); // Center of your NBT
        // The 3x3 Soul Fire Ring from your NBT
        Selection fireRing = util.select().fromTo(3, 1, 3, 5, 1, 5).substract(util.select().position(anchorPos));

        // 1. Show Base and Anchor
        scene.addKeyframe();
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        scene.world().showSection(util.select().position(anchorPos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(20).text("Place the Anchor at the center of your platform.")
                .pointAt(util.vector().blockSurface(anchorPos, Direction.UP));
        scene.idle(20);

        // 2. Show the Fire Ring
        scene.addKeyframe();
        scene.world().showSection(fireRing, Direction.DOWN);
        scene.overlay().showText(60).text("Surround it with a ring of Soul Fire.")
                .pointAt(util.vector().blockSurface(new BlockPos(3, 1, 4), Direction.UP));
        scene.idle(70);

        // 3. Highlight the Fragrance Corners (from your NBT)
        BlockPos corner1 = new BlockPos(2, 1, 2); // Bastion
        BlockPos corner2 = new BlockPos(6, 1, 6); // Malice
        BlockPos corner3 = new BlockPos(2, 1, 6);
        BlockPos corner4 = new BlockPos(6, 1, 2);

        scene.addKeyframe();
        scene.world().showSection(util.select().position(corner1).add(util.select().position(corner2).add(util.select().position(corner3).add(util.select().position(corner4)))), Direction.DOWN);

        scene.overlay().showOutline(PonderPalette.BLUE, corner1, util.select().position(corner1), 60);
        scene.overlay().showOutline(PonderPalette.BLUE, corner2, util.select().position(corner2), 60);
        scene.overlay().showOutline(PonderPalette.GREEN, corner3, util.select().position(corner3), 60);
        scene.overlay().showOutline(PonderPalette.GREEN, corner4, util.select().position(corner4), 60);
        scene.overlay().showText(30).text("Place two different Fragrances in opposite corners.")
                .colored(PonderPalette.BLUE).pointAt(util.vector().blockSurface(corner1, Direction.UP));
        scene.overlay().showText(30).text("Place Empty Fragrance Casings in the other opposite corners.")
                        .colored(PonderPalette.GREEN).pointAt(util.vector().blockSurface(corner4, Direction.UP));
        scene.idle(70);

        // 4. Show the Activation and Danger Zone
        scene.addKeyframe();
        scene.overlay().showText(30).text("Right-click to start. The ritual lasts 5 minutes.")
                .colored(PonderPalette.RED).pointAt(util.vector().blockSurface(anchorPos, Direction.UP));

        scene.idle(40);
        scene.overlay().showText(60).text("Warning: The surrounding zone will repel entities and apply Wither.")
                .independent(40);

        scene.idle(60);

        scene.addKeyframe();
        scene.overlay().showOutline(PonderPalette.RED, anchorPos, util.select().position(anchorPos), 120);
        scene.overlay().showText(40).text("The anchor will turn into an Intensified Anchor" )
                .colored(PonderPalette.RED).pointAt(util.vector().blockSurface(anchorPos, Direction.DOWN));
        scene.idle(40);

        scene.addKeyframe();
        scene.overlay().showText(40).text("The Effects of the Intensified Anchor:\n- Resistance II\n- Regeneration II\n- Ghast Passivity\n- Wither Immunity" )
                .colored(PonderPalette.WHITE).pointAt(util.vector().blockSurface(anchorPos, Direction.UP));
        scene.idle(40);
    }

    public static void cinderScene(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("cinder", "The Ember of the Nether");
        scene.configureBasePlate(0, 0, 9);
        // Updated to match your NBT: [4, 1, 4] is the center fragrance
        BlockPos centerPos = new BlockPos(4, 1, 4);

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);

        scene.addKeyframe();
        scene.world().showSection(util.select().position(centerPos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(40).text("createbeyondlimits.ponder.cinder.text_1").independent(40);
        renderPulse(scene, util, centerPos);

        scene.addKeyframe();
        // Reduced duration from 80 to 50 so it disappears before the conflict phase
        scene.overlay().showText(50).text("createbeyondlimits.ponder.cinder.text_2")
                .colored(PonderPalette.GREEN).pointAt(util.vector().blockSurface(centerPos, Direction.UP));
        renderParticles(scene, util, centerPos, ParticleTypes.SOUL_FIRE_FLAME);

        renderSymmetricalOverbind(scene, util, centerPos, "cinder");
    }

    public static void maliceScene(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("malice", "The Vigor of Hatred");
        scene.configureBasePlate(0, 0, 9);
        BlockPos centerPos = new BlockPos(4, 1, 4);

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);

        scene.addKeyframe();
        scene.world().showSection(util.select().position(centerPos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(40).text("createbeyondlimits.ponder.malice.text_1").independent(40);
        renderPulse(scene, util, centerPos);

        scene.addKeyframe();
        scene.overlay().showText(50).text("createbeyondlimits.ponder.malice.text_2")
                .colored(PonderPalette.RED).pointAt(util.vector().blockSurface(centerPos, Direction.UP));
        renderParticles(scene, util, centerPos, ParticleTypes.ANGRY_VILLAGER);

        renderSymmetricalOverbind(scene, util, centerPos, "malice");
    }

    public static void bastionScene(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("bastion", "The Shield of the Bastion");
        scene.configureBasePlate(0, 0, 9);
        BlockPos centerPos = new BlockPos(4, 1, 4);

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);

        scene.addKeyframe();
        scene.world().showSection(util.select().position(centerPos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(40).text("createbeyondlimits.ponder.bastion.text_1").independent(40);
        renderPulse(scene, util, centerPos);

        scene.addKeyframe();
        // Fixed duration to prevent overlapping with Phase 3
        scene.overlay().showText(50).text("createbeyondlimits.ponder.bastion.text_2")
                .colored(PonderPalette.GREEN).pointAt(util.vector().blockSurface(centerPos, Direction.UP));
        renderParticles(scene, util, centerPos, ParticleTypes.HAPPY_VILLAGER);

        renderSymmetricalOverbind(scene, util, centerPos, "bastion");
    }

    private static void renderPulse(SceneBuilder scene, SceneBuildingUtil util, BlockPos pos) {
        for(int i = 0; i < 12; i++) {
            double angle = i * (Math.PI * 2 / 12);
            scene.effects().emitParticles(util.vector().centerOf(pos),
                    scene.effects().simpleParticleEmitter(ParticleTypes.PORTAL, new Vec3(Math.cos(angle) * 0.2, 0, Math.sin(angle) * 0.2)), 1, 1);
            if(i % 3 == 0) scene.idle(2);
        }
        scene.idle(10);
    }

    private static void renderParticles(SceneBuilder scene, SceneBuildingUtil util, BlockPos pos, net.minecraft.core.particles.ParticleOptions type) {
        for(int i = 0; i < 4; i++) {
            scene.effects().emitParticles(util.vector().centerOf(pos).add(0, 0.5, 0),
                    scene.effects().simpleParticleEmitter(type, Vec3.ZERO), 4, 1);
            scene.idle(10);
        }
    }

    private static void renderSymmetricalOverbind(SceneBuilder scene, SceneBuildingUtil util, BlockPos centerPos, String id) {
        scene.addKeyframe();
        // Updated coordinates to match NBT: 1 and 7 on the X axis
        BlockPos leftPos = new BlockPos(1, 1, 4);
        BlockPos rightPos = new BlockPos(7, 1, 4);

        Selection centerSel = util.select().position(centerPos);
        Selection leftSel = util.select().position(leftPos);
        Selection rightSel = util.select().position(rightPos);

        // 1. Conflict Warning
        scene.world().showSection(leftSel.add(rightSel), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showOutline(PonderPalette.RED, leftPos, leftSel, 30);
        scene.overlay().showOutline(PonderPalette.RED, rightPos, rightSel, 30);
        scene.overlay().showText(40).text("createbeyondlimits.ponder." + id + ".text_3")
                .colored(PonderPalette.RED).placeNearTarget();
        scene.idle(25);

        // 2. Damage Indicator
        scene.overlay().showText(40).text("createbeyondlimits.ponder." + id + ".text_4")
                .pointAt(util.vector().blockSurface(rightPos, Direction.UP));
        scene.effects().emitParticles(util.vector().centerOf(rightPos),
                scene.effects().simpleParticleEmitter(ParticleTypes.DAMAGE_INDICATOR, Vec3.ZERO), 4, 1);
        scene.idle(35);

        // 3. Highlight Original for destruction
        scene.addKeyframe();
        scene.overlay().showOutline(PonderPalette.WHITE, centerPos, centerSel, 30);
        scene.overlay().showText(40).text("createbeyondlimits.ponder." + id + ".text_5")
                .pointAt(util.vector().blockSurface(centerPos, Direction.UP));
        scene.idle(25);

        // 4. Destroy Center (Text and Block disappear together)
        scene.world().hideSection(centerSel, Direction.UP);
        scene.effects().emitParticles(util.vector().centerOf(centerPos),
                scene.effects().simpleParticleEmitter(ParticleTypes.LARGE_SMOKE, Vec3.ZERO), 10, 1);
        scene.idle(15);

        // 5. Claim New
        scene.addKeyframe();
        scene.overlay().showText(40).text("createbeyondlimits.ponder." + id + ".text_6")
                .colored(PonderPalette.GREEN).pointAt(util.vector().blockSurface(leftPos, Direction.UP));
        renderPulse(scene, util, leftPos);
        scene.idle(25);

        // 6. Lock demonstration
        scene.overlay().showOutline(PonderPalette.RED, rightPos, rightSel, 40);
        scene.overlay().showText(50).text("createbeyondlimits.ponder." + id + ".text_7")
                .colored(PonderPalette.RED).pointAt(util.vector().blockSurface(rightPos, Direction.WEST));
        scene.effects().emitParticles(util.vector().centerOf(rightPos),
                scene.effects().simpleParticleEmitter(ParticleTypes.DAMAGE_INDICATOR, Vec3.ZERO), 2, 1);
        scene.idle(20);
    }


    public static void aromaDisperserScene(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("aroma_disperser", "Setting up the Aroma Disperser");
        // Using an odd number ensures Ponder centers the scene correctly
        scene.configureBasePlate(0, 0, 9);

        // YOUR ORIGINAL, CORRECT COORDINATES
        BlockPos disperserPos = new BlockPos(4, 3, 4);
        BlockPos motorPos = new BlockPos(6, 0, 8);
        BlockPos stressPos = new BlockPos(2, 2, 3); // Swapped to match NBT State 5
        BlockPos speedPos = new BlockPos(6, 2, 3);  // Swapped to match NBT State 10

        // --- STEP 1: BASE PLATE ---
        scene.addKeyframe();
        // Grab the actual floor at Y=1, but subtract the cogwheel that sits at [5, 1, 9] so it doesn't spawn early
        Selection floor = util.select().layer(1).substract(util.select().position(5, 1, 9));
        scene.world().showSection(floor, Direction.UP);
        scene.idle(15);

        // --- STEP 2: PIECE-BY-PIECE MACHINERY ASSEMBLY ---
        scene.addKeyframe();

        // Show speedometer and stressometer gauges first
        scene.world().showSection(util.select().position(6, 2, 3), Direction.DOWN);
        scene.world().showSection(util.select().position(2, 2, 3), Direction.DOWN);
        scene.idle(8);

        // Show the shafts connecting from the gauges one by one
        scene.world().showSection(util.select().position(5, 2, 3), Direction.SOUTH);
        scene.idle(5);
        scene.world().showSection(util.select().position(3, 2, 3), Direction.SOUTH);
        scene.idle(8);

        // Show the input gearboxes drops
        scene.world().showSection(util.select().position(4, 2, 3), Direction.DOWN);
        scene.world().showSection(util.select().position(4, 2, 4), Direction.DOWN);
        scene.idle(8);

        // Roll out the transmission shaft line block by block towards the back
        for (int z = 5; z <= 9; z++) {
            scene.world().showSection(util.select().position(4, 2, z), Direction.NORTH);
            scene.idle(4);
        }

        // Drop the vertical power connector line blocks down to the motor base
        // Including the cogwheel at [5, 1, 9] and the Y=0 motor pieces
        scene.world().showSection(util.select().position(5, 1, 9), Direction.DOWN);
        scene.world().showSection(util.select().position(6, 0, 9), Direction.DOWN);
        scene.world().showSection(util.select().position(motorPos), Direction.DOWN);
        scene.idle(15);

        // --- STEP 3: PLACE THE MAIN DISPERSER UNIT ---
        scene.addKeyframe();
        scene.world().showSection(util.select().position(disperserPos), Direction.DOWN);
        scene.idle(15);

        // Highlight the disperser
        scene.overlay().showOutline(PonderPalette.BLUE, disperserPos, util.select().position(disperserPos), 50);
        scene.overlay().showText(60)
                .text("The Aroma Disperser uses rotational power to spread potion effects through the air.")
                .pointAt(util.vector().blockSurface(disperserPos, Direction.UP));
        scene.idle(65);

        // --- STEP 4: HOW THE INLET INTAKE WORKS ---
        scene.addKeyframe();
        scene.overlay().showOutline(PonderPalette.BLUE, disperserPos, util.select().position(disperserPos), 50);
        scene.overlay().showText(60)
                .text("Put items into the front slots to act as a filter for your potion clouds.")
                .colored(PonderPalette.BLUE)
                .pointAt(util.vector().blockSurface(disperserPos, Direction.WEST));
        scene.idle(65);

        // --- STEP 5: VISUALIZE FULL 3D RECTANGLE RANGE (8x8x8 CUBE) ---
        scene.addKeyframe();

        // Target an 8x8x8 box volume centered around the unit
        Selection full3DBoxArea = util.select().fromTo(
                disperserPos.getX() - 4, disperserPos.getY() - 4, disperserPos.getZ() - 4,
                disperserPos.getX() + 4, disperserPos.getY() + 4, disperserPos.getZ() + 4
        );

        scene.overlay().showOutline(PonderPalette.GREEN, disperserPos, full3DBoxArea, 80);
        scene.overlay().showText(70)
                .text("At 16 RPM the radius is 8 blocks. At 256 RPM the radius is 128 blocks.")
                .colored(PonderPalette.GREEN)
                .pointAt(util.vector().blockSurface(disperserPos, Direction.NORTH));
        scene.idle(75);

        scene.overlay().showOutline(PonderPalette.RED, stressPos, util.select().position(stressPos), 45);
        scene.overlay().showText(40)
                .text("At 16 RPM the Disperser uses 64 SU. At 256 it uses 1032!")
                .colored(PonderPalette.RED)
                .pointAt(util.vector().blockSurface(stressPos, Direction.SOUTH));
        scene.idle(20);

        scene.overlay().showOutline(PonderPalette.BLUE, speedPos, util.select().position(speedPos), 45);
        scene.overlay().showText(40)
                .text("Optimal RPM: 64")
                .colored(PonderPalette.BLUE)
                .pointAt(util.vector().blockSurface(speedPos, Direction.SOUTH));
        scene.idle(20);
    }
}
```

## Sound

### ModSounds.java
`src/main/java/net/axell/createbeyondlimits/sound/ModSounds.java`
```java
package net.axell.createbeyondlimits.sound;

import net.axell.createbeyondlimits.BeyondLimits;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {

    // 1.21.1 Registry Setup targeting BuiltInRegistries
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, BeyondLimits.MODID);

    // Music disc sound
    public static final DeferredHolder<SoundEvent, SoundEvent> SIGNAL_MASSAGE =
            registerSoundEvent("signal_massage");

    // Custom item consume sound
    public static final DeferredHolder<SoundEvent, SoundEvent> EPIC_CONSUME =
            registerSoundEvent("epic_consume");

    // Aroma block stepping
    public static final DeferredHolder<SoundEvent, SoundEvent> AROMA_STEP =
            registerSoundEvent("aroma_step");

    public static final DeferredHolder<SoundEvent, SoundEvent> AROMA_AURA =
            registerSoundEvent("aroma_aura");

    public static final DeferredHolder<SoundEvent, SoundEvent> AROMA_PLACE =
            registerSoundEvent("aroma_place");

    public static final DeferredHolder<SoundEvent, SoundEvent> AROMA_BREAK =
            registerSoundEvent("aroma_break");

    public static final DeferredHolder<SoundEvent, SoundEvent> AROMA_CORE =
            registerSoundEvent("aroma_core");

    public static final DeferredHolder<SoundEvent, SoundEvent> AROMA_AMBIENT =
            registerSoundEvent("aroma_ambient");

    // Helper registration wrapper updated with 1.21.1 syntax layouts
    private static DeferredHolder<SoundEvent, SoundEvent> registerSoundEvent(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(
                        ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, name)
                ));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
```

## Util

### ModDamageSources.java
`src/main/java/net/axell/createbeyondlimits/util/ModDamageSources.java`
```java
package net.axell.createbeyondlimits.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

public class ModDamageSources {

    public static final ResourceKey<DamageType> PRESSURE_CORE_TYPE =
            ResourceKey.create(
                    Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath("createbeyondlimits", "pressure_core")
            );

    public static DamageSource pressureCore(Level level) {
        return new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(PRESSURE_CORE_TYPE)
        );
    }
}
```

## World

### SoulLinkData.java
`src/main/java/net/axell/createbeyondlimits/world/SoulLinkData.java`
```java
package net.axell.createbeyondlimits.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SoulLinkData extends SavedData {
    // Structure: Player UUID -> Map of (Type -> Position)
    private final Map<UUID, Map<String, BlockPos>> playerLinks = new HashMap<>();

    public SoulLinkData() {}

    // Modern 1.21.1 SavedData Factory Pipeline Definition
    private static final SavedData.Factory<SoulLinkData> FACTORY = new SavedData.Factory<>(
            SoulLinkData::new,
            SoulLinkData::load,
            null // Passes null if no DataFixTypes are needed for data migrations
    );

    public static SoulLinkData get(ServerLevel level) {
        // Modern 1.21.1 level storage API utilizing the defined factory
        return level.getDataStorage().computeIfAbsent(FACTORY, "soullinkdata");
    }

    public boolean isPlayerBoundToType(UUID uuid, String type) {
        return playerLinks.containsKey(uuid) && playerLinks.get(uuid).containsKey(type);
    }

    public BlockPos getBoundPosForType(UUID uuid, String type) {
        if (!playerLinks.containsKey(uuid)) return null;
        return playerLinks.get(uuid).get(type);
    }

    public void addLink(UUID uuid, String type, BlockPos pos) {
        playerLinks.computeIfAbsent(uuid, k -> new HashMap<>()).put(type, pos);
        this.setDirty();
    }

    public void removeLink(UUID uuid, String type) {
        if (playerLinks.containsKey(uuid)) {
            playerLinks.get(uuid).remove(type);
            this.setDirty();
        }
    }

    public void removeLinkAt(BlockPos pos) {
        boolean changed = false;
        for (Map<String, BlockPos> typeMap : playerLinks.values()) {
            if (typeMap.values().removeIf(p -> p.equals(pos))) {
                changed = true;
            }
        }
        if (changed) this.setDirty();
    }

    public Map<String, BlockPos> getAllLinks(UUID uuid) {
        return playerLinks.getOrDefault(uuid, new HashMap<>());
    }

    // 1.21.1 loads take an explicit HolderLookup.Provider for registry awareness if required
    public static SoulLinkData load(CompoundTag nbt, HolderLookup.Provider registries) {
        SoulLinkData data = new SoulLinkData();
        ListTag playerList = nbt.getList("PlayerLinks", Tag.TAG_COMPOUND);
        for (int i = 0; i < playerList.size(); i++) {
            CompoundTag playerEntry = playerList.getCompound(i);
            UUID uuid = playerEntry.getUUID("UUID");
            Map<String, BlockPos> typeMap = new HashMap<>();

            ListTag linkList = playerEntry.getList("Links", Tag.TAG_COMPOUND);
            for (int j = 0; j < linkList.size(); j++) {
                CompoundTag linkEntry = linkList.getCompound(j);
                typeMap.put(linkEntry.getString("Type"), BlockPos.of(linkEntry.getLong("Pos")));
            }
            data.playerLinks.put(uuid, typeMap);
        }
        return data;
    }

    // 1.21.1 save signatures take a HolderLookup.Provider parameters
    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider registries) {
        ListTag playerList = new ListTag();
        for (Map.Entry<UUID, Map<String, BlockPos>> playerEntry : playerLinks.entrySet()) {
            CompoundTag playerTag = new CompoundTag();
            playerTag.putUUID("UUID", playerEntry.getKey());

            ListTag linkList = new ListTag();
            for (Map.Entry<String, BlockPos> linkEntry : playerEntry.getValue().entrySet()) {
                CompoundTag linkTag = new CompoundTag();
                linkTag.putString("Type", linkEntry.getKey());
                linkTag.putLong("Pos", linkEntry.getValue().asLong());
                linkList.add(linkTag);
            }
            playerTag.put("Links", linkList);
            playerList.add(playerTag);
        }
        nbt.put("PlayerLinks", playerList);
        return nbt;
    }
}
```
