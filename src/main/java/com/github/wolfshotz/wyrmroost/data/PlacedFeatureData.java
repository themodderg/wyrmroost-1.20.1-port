package com.github.wolfshotz.wyrmroost.data;

import com.github.wolfshotz.wyrmroost.registry.WRWorld;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.List;

// Not a standalone DataProvider anymore - see WorldGenData.
public class PlacedFeatureData {

    // Without a random per-chunk offset, ore veins land on the same chunk-relative coordinate
    // every time, producing a visible grid pattern.
    private static final RandomOffsetPlacement RANDOM_OFFSET_PLACEMENT = RandomOffsetPlacement.of(UniformInt.of(-8, 8), UniformInt.of(-16, 16));

    static void bootstrap(BootstapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(
                WRWorld.PlacedFeatures.PLATINUM_ORE,
                new PlacedFeature(
                        configuredFeatures.getOrThrow(WRWorld.ConfiguredFeatures.PLATINUM_ORE),
                        List.of(
                                HeightRangePlacement.of(UniformHeight.of(VerticalAnchor.absolute(0), VerticalAnchor.absolute(64))),
                                CountPlacement.of(8),
                                BiomeFilter.biome(),
                                RANDOM_OFFSET_PLACEMENT
                        )
                )
        );
        context.register(
                WRWorld.PlacedFeatures.BLUE_GEODE_ORE,
                new PlacedFeature(
                        configuredFeatures.getOrThrow(WRWorld.ConfiguredFeatures.BLUE_GEODE_ORE),
                        List.of(
                                HeightRangePlacement.of(UniformHeight.of(VerticalAnchor.absolute(0), VerticalAnchor.absolute(16))),
                                CountPlacement.of(1),
                                BiomeFilter.biome(),
                                RANDOM_OFFSET_PLACEMENT
                        )
                )
        );

        context.register(
                WRWorld.PlacedFeatures.RED_GEODE_ORE,
                new PlacedFeature(
                        configuredFeatures.getOrThrow(WRWorld.ConfiguredFeatures.RED_GEODE_ORE),
                        List.of(
                                HeightRangePlacement.of(UniformHeight.of(VerticalAnchor.absolute(0), VerticalAnchor.absolute(128))),
                                CountPlacement.of(8),
                                BiomeFilter.biome(),
                                RANDOM_OFFSET_PLACEMENT
                        )
                )
        );

        context.register(
                WRWorld.PlacedFeatures.PURPLE_GEODE_ORE,
                new PlacedFeature(
                        configuredFeatures.getOrThrow(WRWorld.ConfiguredFeatures.PURPLE_GEODE_ORE),
                        List.of(
                                HeightRangePlacement.of(UniformHeight.of(VerticalAnchor.absolute(0), VerticalAnchor.absolute(80))),
                                CountPlacement.of(15),
                                BiomeFilter.biome(),
                                RANDOM_OFFSET_PLACEMENT
                        )
                )
        );
    }
}
