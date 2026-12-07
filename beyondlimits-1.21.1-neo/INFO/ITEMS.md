# ITEMS - All Item Related Classes

## Registry

### Moditems.java
`src/main/java/net/axell/createbeyondlimits/item/Moditems.java`
```java
package net.axell.createbeyondlimits.item;

import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.block.ModBlocks;
import net.axell.createbeyondlimits.block.custom.CheeseType;
import net.axell.createbeyondlimits.item.custom.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Moditems {
    // 1.21.1 Registry Target update to use BuiltInRegistries
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(BeyondLimits.MODID);

    private static FoodProperties cheeseFood(int nutrition) {
        return new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(0.6f)
                .alwaysEdible() // 1.21.1 Renamed method
                .build();
    }

    private static FoodProperties kernelFood() {
        return new FoodProperties.Builder()
                .nutrition(2)
                .saturationModifier(0.2f)
                .alwaysEdible() // 1.21.1 Renamed method
                .build();
    }

    // --- Headers ---
    public static final DeferredItem<Item> KINETIC_HEADER = ITEMS.register("kinetic_header",
            () -> new CreativeHeaderItem(new Item.Properties()));

    public static final DeferredItem<Item> CHEESE_HEADER = ITEMS.register("cheese_header",
            () -> new CreativeHeaderItem(new Item.Properties()));

    public static final DeferredItem<Item> NATURE_HEADER = ITEMS.register("nature_header",
            () -> new CreativeHeaderItem(new Item.Properties()));

    public static final DeferredItem<Item> DYSTHEISM_HEADER = ITEMS.register("dystheism_header",
            () -> new CreativeHeaderItem(new Item.Properties()));

    public static final DeferredItem<Item> TOTEM_HEADER = ITEMS.register("totem_header",
            () -> new CreativeHeaderItem(new Item.Properties()));

    public static final DeferredItem<Item> INGREDIENT_HEADER = ITEMS.register("ingredient_header",
            () -> new CreativeHeaderItem(new Item.Properties()));

    // --- Items ---
    public static final DeferredItem<Item> NETHER_STAR_FRAGMENT = ITEMS.register("nether_star_fragment",
            () -> new NetherStarFragmentItem(new Item.Properties()
                    .stacksTo(16)
                    .rarity(Rarity.EPIC)
            ));

    public static final DeferredItem<Item> DRAINED_NETHER_STAR_FRAGMENT = ITEMS.register("drained_nether_star_fragment",
            () -> new Item(new Item.Properties()
                    .stacksTo(16)
                    .rarity(Rarity.RARE)
            ));

    public static final DeferredItem<Item> UNSTABLE_QUARTZ = ITEMS.register("unstable_quartz",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE)));

    public static final DeferredItem<Item> BEYOND_LIMITS = ITEMS.register("beyond_limits",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> INCOMPLETE_FORGED_NETHERITE = ITEMS.register("incomplete_forged_netherite",
            () -> new Item(new Item.Properties()
                    .fireResistant()
            ));

    public static final DeferredItem<Item> PRESSURE_CORE = ITEMS.register("pressure_core",
            () -> new PressureCoreItem(new Item.Properties()
                    .stacksTo(8)
                    .rarity(Rarity.RARE)
                    .fireResistant()
            ));

    public static final DeferredItem<Item> INCOMPLETE_COPPER_PIECE = ITEMS.register("incomplete_copper_piece",
            () -> new Item(new Item.Properties()
                    .stacksTo(16)
                    .rarity(Rarity.UNCOMMON)
            ));

    public static final DeferredItem<Item> FABRICATED_ELYTRA_PIECE = ITEMS.register("fabricated_elytra_piece",
            () -> new Item(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
            ));

    public static final DeferredItem<Item> WING = ITEMS.register("wing",
            () -> new WingItem(new Item.Properties()
                    .stacksTo(64)
                    .rarity(Rarity.COMMON)
            ));

    public static final DeferredItem<Item> TOTEM_REGEN = ITEMS.register("totem_regen",
            () -> new RegenTotemItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .fireResistant()
            ));

    public static final DeferredItem<Item> TOTEM_STRENGTH = ITEMS.register("totem_strength",
            () -> new StrengthTotemItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .fireResistant()
            ));

    public static final DeferredItem<Item> TOTEM_SPEED = ITEMS.register("totem_speed",
            () -> new SpeedTotemItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .fireResistant()
            ));

    public static final DeferredItem<Item> SUNFLOWER_SEEDS = ITEMS.register("sunflower_seed",
            () -> new ItemNameBlockItem(ModBlocks.DOMESTIC_SUNFLOWER.get(), new Item.Properties()));


    public static final DeferredItem<Item> SUNFLOWER_KERNAL = ITEMS.register("sunflower_kernal",
            () -> new Item(new Item.Properties()
                    .food(kernelFood())
            ));

    public static final DeferredItem<Item> SHEETED_BASE = ITEMS.register("sheeted_base",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> SHEETED_PILLAR = ITEMS.register("sheeted_pillar",
            () -> new Item(new Item.Properties()));

    // --- Block Items ---
    public static final DeferredItem<Item> BASE_FRAGRANCE_ITEM = ITEMS.register("fragrance",
            () -> new BlockItem(ModBlocks.BASE_FRAGRANCE.get(), new Item.Properties()));

    public static final DeferredItem<Item> ANCHOR_ITEM = ITEMS.register("anchor",
            () -> new BlockItem(ModBlocks.ANCHOR.get(), new Item.Properties()));

    public static final DeferredItem<Item> SUPERPHOSPHATE = ITEMS.register("superphosphate",
            () -> new SuperphosphateItem(new Item.Properties().stacksTo(64)));

    public static final DeferredItem<Item> RAW_PHOSPHATE = ITEMS.register("raw_phosphate",
            () -> new Item(new Item.Properties().stacksTo(64)));

    public static final DeferredItem<BlockItem> PHOSPHATE_ORE = ITEMS.register("phosphate_ore",
            () -> new BlockItem(ModBlocks.PHOSPHATE_ORE.get(), new Item.Properties().stacksTo(64)));

    public static final DeferredItem<Item> INCOMPLETE_DISPERSER = ITEMS.register("incomplete_disperser",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<BlockItem> AROMA_DISPERSER_ITEM = ITEMS.register("aroma_disperser",
            () -> new BlockItem(ModBlocks.AROMA_DISPERSER_BLOCK.get(), new Item.Properties().stacksTo(64)));

    public static final DeferredItem<BlockItem> SPRINKLER = ITEMS.register("sprinkler",
            () -> new BlockItem(ModBlocks.SPRINKLER_BLOCK.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> ROTARY_ITEM = ITEMS.register("rotary_joint",
            () -> new BlockItem(ModBlocks.ROTARY_JOINT.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> ROTARY_UNION_ITEM = ITEMS.register("rotary_union",
            () -> new BlockItem(ModBlocks.ROTARY_UNION.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> DEEPSLATE_PHOSPHATE_ORE = ITEMS.register("deepslate_phosphate_ore",
            () -> new BlockItem(ModBlocks.DEEPSLATE_PHOSPHATE_ORE.get(), new Item.Properties().stacksTo(64)));

    public static final DeferredItem<Item> BLUE_CHEESE_BLOCK_ITEM = ITEMS.register("blue_cheese_block",
            () -> new BlockItem(ModBlocks.BLUE_CHEESE_BLOCK.get(), new Item.Properties()));

    public static final DeferredItem<Item> CHEESE_BLOCK_ITEM = ITEMS.register("cheese_block",
            () -> new BlockItem(ModBlocks.CHEESE_BLOCK.get(), new Item.Properties()));

    public static final DeferredItem<Item> PARMESAN_CHEESE_BLOCK_ITEM = ITEMS.register("parmesan_cheese_block",
            () -> new BlockItem(ModBlocks.PARMESAN_CHEESE_BLOCK.get(), new Item.Properties()));

    public static final DeferredItem<Item> DOMESTIC_SUNFLOWER_ITEM = ITEMS.register("domestic_sunflower",
            () -> new BlockItem(ModBlocks.DOMESTIC_SUNFLOWER.get(), new Item.Properties()));

    public static final DeferredItem<Item> CHEESE_SLICE = ITEMS.register("cheese_slice",
            () -> new CheeseSliceItem(new Item.Properties().food(cheeseFood(6)), CheeseType.NORMAL));

    public static final DeferredItem<Item> BLUE_CHEESE_SLICE = ITEMS.register("blue_cheese_slice",
            () -> new CheeseSliceItem(new Item.Properties().food(cheeseFood(8)), CheeseType.BLUE));

    public static final DeferredItem<Item> PARMESAN_CHEESE_SLICE = ITEMS.register("parmesan_slice",
            () -> new CheeseSliceItem(new Item.Properties().food(cheeseFood(10)), CheeseType.PARMESAN));

    public static final DeferredItem<Item> FRAGRANCE_CINDER = ITEMS.register("fragrance_cinder",
            () -> new BlockItem(ModBlocks.FRAGRANCE_CINDER.get(), new Item.Properties().rarity(Rarity.RARE).fireResistant()));

    public static final DeferredItem<Item> FRAGRANCE_MALICE = ITEMS.register("fragrance_malice",
            () -> new BlockItem(ModBlocks.FRAGRANCE_MALICE.get(), new Item.Properties().rarity(Rarity.RARE).fireResistant()));

    public static final DeferredItem<Item> FRAGRANCE_BASTION = ITEMS.register("fragrance_bastion",
            () -> new BlockItem(ModBlocks.FRAGRANCE_BASTION.get(), new Item.Properties().rarity(Rarity.RARE).fireResistant()));

    public static final DeferredItem<Item> INTENSIFIED_ANCHOR = ITEMS.register("intensified_anchor",
            () -> new BlockItem(ModBlocks.INTENSIFIED_ANCHOR.get(), new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static void register(IEventBus eventbus) {
        ITEMS.register(eventbus);
    }
}
```

### ModCreativeModeTabs.java
`src/main/java/net/axell/createbeyondlimits/item/ModCreativeModeTabs.java`
```java
package net.axell.createbeyondlimits.item;

import com.simibubi.create.AllItems;
import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.block.ModBlocks;
import net.mcexpanded.fancytabsections.FancyTabSections;
import net.mcexpanded.fancytabsections.creativetab.ConglomerateOfItems;
import net.mcexpanded.fancytabsections.creativetab.SectionTextured;
import net.mcexpanded.fancytabsections.creativetab.TabLayout;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

@EventBusSubscriber(modid = BeyondLimits.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModCreativeModeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BeyondLimits.MODID);

    // 1.21.1 ResourceLocation Syntax Fix
    public static final ResourceLocation BEYOND_LIMITS_TAB_RL =
            ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "beyond_limits_tab");

    // Replaced RegistryObject with DeferredHolder
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BEYOND_LIMITS_TAB = CREATIVE_MODE_TABS.register("beyond_limits_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(Moditems.BEYOND_LIMITS.get()))
                    .title(Component.translatable("creativetab.beyond_limits_tab"))
                    .displayItems((params, output) -> {
                        // Kinetic
                        output.accept(ModBlocks.AROMA_DISPERSER_BLOCK.get().asItem());
                        output.accept(ModBlocks.SPRINKLER_BLOCK.get().asItem());
                        output.accept(ModBlocks.ROTARY_JOINT.get().asItem());
                        // Dystheism
                        output.accept(Moditems.FRAGRANCE_CINDER.get());
                        output.accept(Moditems.FRAGRANCE_BASTION.get());
                        output.accept(Moditems.FRAGRANCE_MALICE.get());
                        output.accept(Moditems.INTENSIFIED_ANCHOR.get());
                        output.accept(Moditems.BASE_FRAGRANCE_ITEM.get());
                        output.accept(Moditems.ANCHOR_ITEM.get());
                        // Nature
                        output.accept(Moditems.SUNFLOWER_SEEDS.get());
                        output.accept(Moditems.SUNFLOWER_KERNAL.get());
                        output.accept(ModBlocks.PHOSPHATE_ORE.get().asItem());
                        output.accept(ModBlocks.DEEPSLATE_PHOSPHATE_ORE.get().asItem());
                        output.accept(Moditems.RAW_PHOSPHATE.get());
                        output.accept(Moditems.SUPERPHOSPHATE.get());
                        // Cheese
                        output.accept(Moditems.CHEESE_SLICE.get());
                        output.accept(Moditems.BLUE_CHEESE_SLICE.get());
                        output.accept(Moditems.PARMESAN_CHEESE_SLICE.get());
                        output.accept(Moditems.CHEESE_BLOCK_ITEM.get());
                        output.accept(Moditems.BLUE_CHEESE_BLOCK_ITEM.get());
                        output.accept(Moditems.PARMESAN_CHEESE_BLOCK_ITEM.get());
                        // Totems
                        output.accept(Moditems.TOTEM_SPEED.get());
                        output.accept(Moditems.TOTEM_REGEN.get());
                        output.accept(Moditems.TOTEM_STRENGTH.get());
                        // Ingredients
                        output.accept(Moditems.NETHER_STAR_FRAGMENT.get());
                        output.accept(Moditems.DRAINED_NETHER_STAR_FRAGMENT.get());
                        output.accept(Moditems.UNSTABLE_QUARTZ.get());
                        output.accept(Moditems.INCOMPLETE_FORGED_NETHERITE.get());
                        output.accept(Moditems.PRESSURE_CORE.get());
                        output.accept(Moditems.INCOMPLETE_COPPER_PIECE.get());
                        output.accept(Moditems.FABRICATED_ELYTRA_PIECE.get());
                        output.accept(Moditems.WING.get());
                        output.accept(Moditems.SHEETED_BASE.get());
                        output.accept(Moditems.SHEETED_PILLAR.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            FancyTabSections.addSection(BEYOND_LIMITS_TAB_RL, SectionTextured.of(
                    ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "kinetic"),
                    Component.translatable("creativetab.beyond_limits.kinetic"),
                    0xFFFFFF,
                    ConglomerateOfItems.create()
                            .add(ModBlocks.AROMA_DISPERSER_BLOCK.get())
                            .add(ModBlocks.SPRINKLER_BLOCK.get())
                            .add(ModBlocks.ROTARY_JOINT.get())
            ));

            FancyTabSections.addSection(BEYOND_LIMITS_TAB_RL, SectionTextured.of(
                    ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "dystheism"),
                    Component.translatable("creativetab.beyond_limits.dystheism"),
                    0xFFFFFF,
                    ConglomerateOfItems.create()
                            .add(Moditems.FRAGRANCE_CINDER)
                            .add(Moditems.FRAGRANCE_BASTION)
                            .add(Moditems.FRAGRANCE_MALICE)
                            .add(Moditems.INTENSIFIED_ANCHOR)
                            .add(Moditems.BASE_FRAGRANCE_ITEM)
                            .add(Moditems.ANCHOR_ITEM)
            ));

            FancyTabSections.addSection(BEYOND_LIMITS_TAB_RL, SectionTextured.of(
                    ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "nature"),
                    Component.translatable("creativetab.beyond_limits.nature"),
                    0xFFFFFF,
                    ConglomerateOfItems.create()
                            .add(Moditems.SUNFLOWER_SEEDS)
                            .add(Moditems.SUNFLOWER_KERNAL)
                            .add(ModBlocks.PHOSPHATE_ORE.get())
                            .add(ModBlocks.DEEPSLATE_PHOSPHATE_ORE.get())
                            .add(Moditems.RAW_PHOSPHATE)
                            .add(Moditems.SUPERPHOSPHATE)
            ));

            FancyTabSections.addSection(BEYOND_LIMITS_TAB_RL, SectionTextured.of(
                    ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "cheese"),
                    Component.translatable("creativetab.beyond_limits.cheese"),
                    0xFFFFFF,
                    ConglomerateOfItems.create()
                            .add(Moditems.CHEESE_SLICE)
                            .add(Moditems.BLUE_CHEESE_SLICE)
                            .add(Moditems.PARMESAN_CHEESE_SLICE)
                            .add(Moditems.CHEESE_BLOCK_ITEM)
                            .add(Moditems.BLUE_CHEESE_BLOCK_ITEM)
                            .add(Moditems.PARMESAN_CHEESE_BLOCK_ITEM)
            ));

            FancyTabSections.addSection(BEYOND_LIMITS_TAB_RL, SectionTextured.of(
                    ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "totem"),
                    Component.translatable("creativetab.beyond_limits.totem"),
                    0xFFFFFF,
                    ConglomerateOfItems.create()
                            .add(Moditems.TOTEM_SPEED)
                            .add(Moditems.TOTEM_REGEN)
                            .add(Moditems.TOTEM_STRENGTH)
            ));

            FancyTabSections.addSection(BEYOND_LIMITS_TAB_RL, SectionTextured.of(
                    ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "ingredient"),
                    Component.translatable("creativetab.beyond_limits.ingredient"),
                    0xFFFFFF,
                    ConglomerateOfItems.create()
                            .add(Moditems.NETHER_STAR_FRAGMENT)
                            .add(Moditems.DRAINED_NETHER_STAR_FRAGMENT)
                            .add(Moditems.PRESSURE_CORE)
                            .add(Moditems.FABRICATED_ELYTRA_PIECE)
                            .add(Moditems.WING)
                            .add(Moditems.SHEETED_BASE)
                            .add(Moditems.SHEETED_PILLAR)
            ));

            TabLayout.build();
        });
    }

    @SubscribeEvent
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModBlocks.PHOSPHATE_ORE.get());
            event.accept(ModBlocks.DEEPSLATE_PHOSPHATE_ORE.get());
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(Moditems.RAW_PHOSPHATE.get());
            event.accept(Moditems.SUPERPHOSPHATE.get());
            event.accept(Moditems.NETHER_STAR_FRAGMENT.get());
            event.accept(Moditems.DRAINED_NETHER_STAR_FRAGMENT.get());
            event.accept(Moditems.PRESSURE_CORE.get());
            event.accept(Moditems.FABRICATED_ELYTRA_PIECE.get());
            event.accept(Moditems.WING.get());
            event.accept(Moditems.SUNFLOWER_SEEDS.get());
            event.accept(Moditems.BASE_FRAGRANCE_ITEM.get());
            event.accept(Moditems.SHEETED_BASE.get());
            event.accept(Moditems.SHEETED_PILLAR.get());
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModBlocks.CHEESE_BLOCK.get());
            event.accept(ModBlocks.BLUE_CHEESE_BLOCK.get());
            event.accept(ModBlocks.PARMESAN_CHEESE_BLOCK.get());
            event.accept(Moditems.CHEESE_SLICE.get());
            event.accept(Moditems.BLUE_CHEESE_SLICE.get());
            event.accept(Moditems.PARMESAN_CHEESE_SLICE.get());
            event.accept(Moditems.SUNFLOWER_KERNAL.get());
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(Moditems.TOTEM_SPEED.get());
            event.accept(Moditems.TOTEM_REGEN.get());
            event.accept(Moditems.TOTEM_STRENGTH.get());
        }
    }
}
```

### ModTabSection.java
`src/main/java/net/axell/createbeyondlimits/item/ModTabSection.java`
```java
package net.axell.createbeyondlimits.item;

import net.mcexpanded.fancytabsections.creativetab.ConglomerateOfItems;
import net.mcexpanded.fancytabsections.creativetab.Section;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;

public class ModTabSection implements Section {
    private final ResourceLocation id;
    private final Component title;
    private final int textColor;
    private final List<Item> items;

    public ModTabSection(ResourceLocation id, Component title, int textColor) {
        this.id = id;
        this.title = title;
        this.textColor = textColor;
        this.items = new ArrayList<>();
    }

    public ModTabSection add(Item item) {
        this.items.add(item);
        return this;
    }

    @Override
    public ResourceLocation id() { return this.id; }

    @Override
    public Component title() { return this.title; }

    @Override
    public int textColor() { return this.textColor; }

    @Override
    public ConglomerateOfItems items() { return (ConglomerateOfItems) this.items; }
}
```

## Custom Items

### CheeseSliceItem.java
`src/main/java/net/axell/createbeyondlimits/item/custom/CheeseSliceItem.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.axell.createbeyondlimits.block.custom.CheeseType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CheeseSliceItem extends Item {

    private final CheeseType cheeseType;

    public CheeseSliceItem(Properties properties, CheeseType cheeseType) {
        super(properties);
        this.cheeseType = cheeseType;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player player) {

            // Saturation (effect, not food stat)
            player.addEffect(new MobEffectInstance(
                    MobEffects.SATURATION,
                    200,
                    cheeseType.getSaturationLevel() - 1,
                    false,
                    true
            ));

            // Resistance if applicable
            if (cheeseType.getResistanceLevel() > 0) {
                player.addEffect(new MobEffectInstance(
                        MobEffects.DAMAGE_RESISTANCE,
                        200,
                        cheeseType.getResistanceLevel() - 1,
                        false,
                        true
                ));
            }
        }

        return super.finishUsingItem(stack, level, entity);
    }
}
```

### CreativeHeaderItem.java
`src/main/java/net/axell/createbeyondlimits/item/custom/CreativeHeaderItem.java`
```java
package net.axell.createbeyondlimits.item.custom;


import net.minecraft.world.item.Item;


public class CreativeHeaderItem extends Item {
    public CreativeHeaderItem(Properties properties) {
        super(properties);
    }
}
```

### CustomEffectTotemItem.java
`src/main/java/net/axell/createbeyondlimits/item/custom/CustomEffectTotemItem.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.axell.createbeyondlimits.networking.ModNetworking;
import net.axell.createbeyondlimits.networking.TotemActivatePacket;
import net.minecraft.world.entity.item.ItemEntity;

public abstract class CustomEffectTotemItem extends Item {

    public CustomEffectTotemItem(Properties properties) {
        super(properties);
    }

    // Each subclass defines its effect
    public abstract MobEffectInstance getEffect();

    // Each subclass defines particle color
    public abstract float[] getParticleColor();

    @Override
    public boolean isFoil(ItemStack stack) {
        return true; // enchanted glint
    }

    // When dropped: orbiting particles
    public boolean onEntityItemUpdate(ItemEntity entity) {
        Level level = entity.level();
        if (level.isClientSide) {
            if (level.getGameTime() / 4.0 == 0) {
                double tick = level.getGameTime() / 4.0;
                double radius = 0.25;

                double x = entity.getX() + Math.cos(tick) * radius;
                double z = entity.getZ() + Math.sin(tick) * radius;
                double y = entity.getY() + 0.15;

                float[] c = getParticleColor();

                level.addParticle(
                        new net.minecraft.core.particles.DustParticleOptions(
                                new org.joml.Vector3f(c[0], c[1], c[2]),
                                1.0f
                        ),
                        x, y, z,
                        0, 0.01, 0
                );
            }
        }
        return false;
    }

    // Activate the totem (prevents death, plays sound, applies effect, triggers particles)
    public void activate(Player player, ItemStack stack) {
        Level level = player.level();

        // Play vanilla totem sound
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1f, 1f);

        // Apply effect
        player.addEffect(getEffect());

        // Send packet to spawn particle burst on client
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            ModNetworking.send(sp, new TotemActivatePacket(this, player.getX(), player.getY(), player.getZ()));
        }

        // Consume the totem
        stack.shrink(1);
    }
}
```

### CustomTotemHandler.java
`src/main/java/net/axell/createbeyondlimits/item/custom/CustomTotemHandler.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.networking.TotemActivatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Updated for NeoForge Event Bus Mapping
@EventBusSubscriber(modid = BeyondLimits.MODID, bus = EventBusSubscriber.Bus.GAME)
public class CustomTotemHandler {

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();

        ItemStack stack = entity.getMainHandItem();
        if (!(stack.getItem() instanceof CustomEffectTotemItem totem)) return;

        // Prevent death mechanics
        event.setCanceled(true);
        entity.setHealth(1.0F);

        // Clear lethal status effects before applying new ones if needed
        entity.removeAllEffects();

        // Play totem activation sound
        entity.level().playSound(null, entity.blockPosition(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);

        // Apply your custom totem's specific active status effect
        entity.addEffect(totem.getEffect());

        // Trigger particle burst for the client
        if (entity instanceof Player player) {
            float[] color = totem.getParticleColor();
            TotemParticles.spawnAt(player.getX(), player.getY(), player.getZ(), color[0], color[1], color[2]);
        }

        if (entity instanceof ServerPlayer sp) {
            // Fulfills your precise PacketDistributor method structure
            PacketDistributor.sendToPlayer(
                    sp,
                    new TotemActivatePacket(stack.getItem(), entity.getX(), entity.getY(), entity.getZ())
            );
        }

        // Consume the totem structure
        stack.shrink(1);
    }
}
```

### DroppedTotemParticles.java
`src/main/java/net/axell/createbeyondlimits/item/custom/DroppedTotemParticles.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.axell.createbeyondlimits.BeyondLimits;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Vector3f;

// Updated to use the NeoForge EventBusSubscriber annotation targeting the GAME bus
@EventBusSubscriber(modid = BeyondLimits.MODID, bus = EventBusSubscriber.Bus.GAME)
public class DroppedTotemParticles {

    // 1.21.1 uses LevelTickEvent.Post or LevelTickEvent.Pre instead of a single TickEvent with phases
    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        Level level = event.getLevel();

        // Particle processing must run only on the client side environment
        if (level.isClientSide) {
            AABB box = new AABB(-1000, -1000, -1000, 1000, 256, 1000);

            for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, box)) {
                ItemStack stack = entity.getItem();
                if (!(stack.getItem() instanceof CustomEffectTotemItem totem)) continue;

                if (level.getGameTime() % 4 != 0) continue; // Performance optimizer throttle

                double tick = level.getGameTime() / 4.0;
                double radius = 0.25;

                double x = entity.getX() + Math.cos(tick) * radius;
                double z = entity.getZ() + Math.sin(tick) * radius;
                double y = entity.getY() + 0.15;

                float[] c = totem.getParticleColor();

                // Spawns vanilla redstone dust options with color modifiers
                level.addParticle(
                        new DustParticleOptions(
                                new Vector3f(c[0], c[1], c[2]),
                                1.0f
                        ),
                        x, y, z,
                        0, 0.01, 0
                );
            }
        }
    }
}
```

### NetherStarFragmentItem.java
`src/main/java/net/axell/createbeyondlimits/item/custom/NetherStarFragmentItem.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.axell.createbeyondlimits.item.Moditems;
import net.axell.createbeyondlimits.sound.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class NetherStarFragmentItem extends Item {

    public NetherStarFragmentItem(Properties pProperties) {
        // Keeps the 5 uses setup via standard durability properties configuration
        super(pProperties.durability(5));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            // Apply God Apple status effect suite
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 6000, 0));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 6000, 0));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 3));

            // Execute custom sound engine tracking
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.EPIC_CONSUME.get(), SoundSource.PLAYERS, 1.0F, 1.0F);

            // Add cooldown (5 seconds = 100 ticks)
            player.getCooldowns().addCooldown(this, 100);
        }

        EquipmentSlot slot = (hand == InteractionHand.MAIN_HAND) ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        stack.hurtAndBreak(1, player, slot);

        // If durability is fully exhausted and item breaks, return the Drained Fragment variant
        if (stack.isEmpty()) {
            return InteractionResultHolder.success(new ItemStack(Moditems.DRAINED_NETHER_STAR_FRAGMENT.get()));
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
```

### PressureCoreItem.java
`src/main/java/net/axell/createbeyondlimits/item/custom/PressureCoreItem.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.axell.createbeyondlimits.util.ModDamageSources;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PressureCoreItem extends Item {

    public PressureCoreItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean isSelected) {
        if (level.isClientSide) return; // only on server

        if (!(entity instanceof Player player)) return;

        boolean isHeld = player.getMainHandItem().equals(stack); // main hand check
        if (!isHeld) return;

        // Apply Speed I effect while held (duration refreshed every tick)
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0, true, false, true));

        // Optional: Apply periodic direct damage using custom DamageSource every second
        int tick = player.tickCount;
        if (tick % 20 == 0) {
            // This will trigger a death message if the player dies
            player.hurt(ModDamageSources.pressureCore(level), 2.0F); // 1 heart per second
        }
    }
}
```

### RegenTotemItem.java
`src/main/java/net/axell/createbeyondlimits/item/custom/RegenTotemItem.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class RegenTotemItem extends CustomEffectTotemItem {
    public RegenTotemItem(Properties p) { super(p); }

    @Override
    public MobEffectInstance getEffect() {
        return new MobEffectInstance(MobEffects.REGENERATION, 200, 1);

    }
    @Override
    public float[] getParticleColor() {
        return new float[]{1.0f, 0.3f, 0.8f};
    }

}
```

### SpeedTotemItem.java
`src/main/java/net/axell/createbeyondlimits/item/custom/SpeedTotemItem.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class SpeedTotemItem extends CustomEffectTotemItem {
    public SpeedTotemItem(Properties p) { super(p); }

    @Override
    public MobEffectInstance getEffect() {
        return new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 1);// 20s Speed II
    }
    @Override
    public float[] getParticleColor() {
        return new float[]{0.3f, 0.7f, 1.0f};
    }

}
```

### StrengthTotemItem.java
`src/main/java/net/axell/createbeyondlimits/item/custom/StrengthTotemItem.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class StrengthTotemItem extends CustomEffectTotemItem {
    public StrengthTotemItem(Properties p) { super(p); }

    @Override
    public MobEffectInstance getEffect() {
        return new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, 1); // 20s Strength II
    }
    @Override
    public float[] getParticleColor() {
        return new float[]{1.0f, 0.2f, 0.2f};
    }

}
```

### SuperphosphateItem.java
`src/main/java/net/axell/createbeyondlimits/item/custom/SuperphosphateItem.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public class SuperphosphateItem extends BoneMealItem {
    public SuperphosphateItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack itemStack = context.getItemInHand();
        
        if (!itemStack.isEmpty()) {
            InteractionResult result = super.useOn(context);
            
            if (context.getLevel() != null && context.getLevel().random.nextDouble() < 0.5) {
                super.useOn(context);
            }
            
            if (context.getPlayer() != null && !context.getPlayer().isCreative()) {
                itemStack.shrink(1);
            }
            
            return result.consumesAction() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        
        return InteractionResult.PASS;
    }
}
```

### TotemParticles.java
`src/main/java/net/axell/createbeyondlimits/item/custom/TotemParticles.java`
```java
package net.axell.createbeyondlimits.item.custom;

import org.joml.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;

public class TotemParticles {

    // Spawn a wider, splattering spiral burst at a specific position
    public static void spawnAt(double px, double py, double pz, float r, float g, float b) {
        Level level = Minecraft.getInstance().level;
        if (level == null || !level.isClientSide) return;

        int particleCount = 75;      // fewer particles
        double maxRadius = 3.0;      // wider spread
        double maxHeight = 1.5;      // slightly taller rise

        for (int i = 0; i < particleCount; i++) {
            double angle = Math.random() * 2 * Math.PI;
            double radius = Math.random() * maxRadius;
            double height = Math.random() * maxHeight;

            double x = px + Math.cos(angle) * radius;
            double y = py + height;
            double z = pz + Math.sin(angle) * radius;

            // Add slight randomness to motion
            double dx = (Math.cos(angle) * 0.02) + (Math.random() - 0.5) * 0.01;
            double dz = (Math.sin(angle) * 0.02) + (Math.random() - 0.5) * 0.01;
            double dy = 0.03 + Math.random() * 0.03;

            // Main colored particle
            level.addParticle(new DustParticleOptions(new Vector3f(r, g, b), 1f), x, y, z, dx, dy, dz);

            // Sparkle particles for majesty
            level.addParticle(ParticleTypes.END_ROD, x, y, z, dx / 2, dy / 2, dz / 2);
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, dx / 3, dy / 3, dz / 3);
            level.addParticle(ParticleTypes.ENCHANT, x, y, z, dx / 3, dy / 4, dz / 2);
        }
    }
}
```

### WingItem.java
`src/main/java/net/axell/createbeyondlimits/item/custom/WingItem.java`
```java
package net.axell.createbeyondlimits.item.custom;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class WingItem extends Item {

    public WingItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean isSelected) {
        if (level.isClientSide) return; // only on server

        if (!(entity instanceof Player player)) return;

        boolean isHeld = player.getMainHandItem().equals(stack); // main hand check
        if (!isHeld) return;

        // Apply Speed I effect while held (duration refreshed every tick)
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 2, true, false, true));
    }
}
```
