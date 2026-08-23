package com.github.wolfshotz.wyrmroost.data;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.github.wolfshotz.wyrmroost.registry.WRBiomes;
import com.github.wolfshotz.wyrmroost.registry.WREntities;
import com.github.wolfshotz.wyrmroost.registry.WRWorld;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;

// Honestly, I like Neo's way of making injections in stuff to existing biomes more than Fabric's
// One of things they did actually correctly. And the rest is a pile of unmaintained garbage - Nord

// UPD: whoever at Neo or Forge decided to name weight as minCount and minCount as maxCount for SpawnerData - screw you
// Although I probably should've suspected that it was too smooth of a ride. Forge is not Forge if something is not broken

// Not a standalone DataProvider anymore - see WorldGenData.
public class BiomeModifiersData {

    // Shared baked-in spawn weight for every dragon; relative rarity is instead controlled via
    // WRConfig.Server.spawnRateMultipliers (see SPAWN_RATE_DEFAULTS), each dragon's original
    // weight / MAX_SPAWN_WEIGHT, so the config's 0.0-1.0 range is a direct rarity dial per dragon.
    public static final int MAX_SPAWN_WEIGHT = 35;

    static void bootstrap(BootstapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> features = context.lookup(Registries.PLACED_FEATURE);

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("alpine_spawn")),
                ForgeBiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        biomes.getOrThrow(WRBiomes.Tags.ALPINE_CAN_SPAWN),
                        new MobSpawnSettings.SpawnerData(
                                WREntities.ALPINE.get(),
                                MAX_SPAWN_WEIGHT, 1, 4
                        )
                )
        );

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("butterfly_leviathan_spawn")),
                ForgeBiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        biomes.getOrThrow(WRBiomes.Tags.BUTTERFLY_LEVIATHAN_CAN_SPAWN),
                        new MobSpawnSettings.SpawnerData(
                                WREntities.BUTTERFLY_LEVIATHAN.get(),
                                MAX_SPAWN_WEIGHT, 1, 1
                        )
                )
        );

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("canari_wyvern_spawn")),
                ForgeBiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        biomes.getOrThrow(WRBiomes.Tags.CANARI_WYVERN_CAN_SPAWN),
                        new MobSpawnSettings.SpawnerData(
                                WREntities.CANARI_WYVERN.get(),
                                MAX_SPAWN_WEIGHT, 2, 5
                        )
                )
        );

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("dragon_fruit_drake_spawn")),
                ForgeBiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        biomes.getOrThrow(WRBiomes.Tags.DRAGON_FRUIT_DRAKE_CAN_SPAWN),
                        new MobSpawnSettings.SpawnerData(
                                WREntities.DRAGON_FRUIT_DRAKE.get(),
                                MAX_SPAWN_WEIGHT, 4, 5
                        )
                )
        );

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("lesser_desert_wyrm_spawn")),
                ForgeBiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        biomes.getOrThrow(WRBiomes.Tags.LESSER_DESERT_WYRM_CAN_SPAWN),
                        new MobSpawnSettings.SpawnerData(
                                WREntities.LESSER_DESERTWYRM.get(),
                                MAX_SPAWN_WEIGHT, 1, 3
                        )
                )
        );

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("overworld_drake_spawn")),
                ForgeBiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        biomes.getOrThrow(WRBiomes.Tags.OVERWORLD_DRAKE_CAN_SPAWN),
                        new MobSpawnSettings.SpawnerData(
                                WREntities.OVERWORLD_DRAKE.get(),
                                MAX_SPAWN_WEIGHT, 1, 3
                        )
                )
        );

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("roost_stalker_spawn")),
                ForgeBiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        biomes.getOrThrow(WRBiomes.Tags.ROOST_STALKER_CAN_SPAWN),
                        new MobSpawnSettings.SpawnerData(
                                WREntities.ROOSTSTALKER.get(),
                                MAX_SPAWN_WEIGHT, 2, 9
                        )
                )
        );

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("royal_red_spawn")),
                ForgeBiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        biomes.getOrThrow(WRBiomes.Tags.ROYAL_RED_CAN_SPAWN),
                        new MobSpawnSettings.SpawnerData(
                                WREntities.ROYAL_RED.get(),
                                MAX_SPAWN_WEIGHT, 1, 1
                        )
                )
        );


        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("silver_glider_spawn")),
                ForgeBiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        biomes.getOrThrow(WRBiomes.Tags.SILVER_GLIDER_CAN_SPAWN),
                        new MobSpawnSettings.SpawnerData(
                                WREntities.SILVER_GLIDER.get(),
                                MAX_SPAWN_WEIGHT, 1, 4
                        )
                )
        );


        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("platinum_ore")),
                new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(features.getOrThrow(WRWorld.PlacedFeatures.PLATINUM_ORE)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("blue_geode_ore")),
                new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(features.getOrThrow(WRWorld.PlacedFeatures.BLUE_GEODE_ORE)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("red_geode_ore")),
                new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_NETHER),
                        HolderSet.direct(features.getOrThrow(WRWorld.PlacedFeatures.RED_GEODE_ORE)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Wyrmroost.rl("purple_geode_ore")),
                new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_END),
                        HolderSet.direct(features.getOrThrow(WRWorld.PlacedFeatures.PURPLE_GEODE_ORE)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );
    }
}
