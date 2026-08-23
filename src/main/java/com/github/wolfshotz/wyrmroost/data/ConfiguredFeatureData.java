package com.github.wolfshotz.wyrmroost.data;

import com.github.wolfshotz.wyrmroost.registry.WRBlocks;
import com.github.wolfshotz.wyrmroost.registry.WRWorld;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraftforge.common.Tags;

import java.util.List;

// Not a standalone DataProvider anymore - bootstrap() is registered into WorldGenData's shared
// RegistrySetBuilder (see there for why).
public class ConfiguredFeatureData {

    static void bootstrap(BootstapContext<ConfiguredFeature<?, ?>> context) {
        context.register(
                WRWorld.ConfiguredFeatures.PLATINUM_ORE,
                new ConfiguredFeature<>(
                        Feature.ORE,
                        new OreConfiguration(
                                List.of(
                                        OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), WRBlocks.PLATINUM_ORE.get().defaultBlockState())
                                ),
                                10
                        )
                )
        );

        context.register(
                WRWorld.ConfiguredFeatures.BLUE_GEODE_ORE,
                new ConfiguredFeature<>(
                        Feature.ORE,
                        new OreConfiguration(
                                List.of(OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), WRBlocks.BLUE_GEODE_ORE.get().defaultBlockState())),
                                9
                        )
                )
        );

        context.register(
                WRWorld.ConfiguredFeatures.RED_GEODE_ORE,
                new ConfiguredFeature<>(
                        Feature.ORE,
                        new OreConfiguration(
                                List.of(
                                        // Needs the host-rock tag, not ORES_IN_GROUND_NETHERRACK (that's for
                                        // ores found in netherrack, not a target filter - nothing generates
                                        // otherwise since there's nothing to replace).
                                        OreConfiguration.target(new TagMatchTest(Tags.Blocks.ORE_BEARING_GROUND_NETHERRACK), WRBlocks.RED_GEODE_ORE.get().defaultBlockState())
                                ),
                                4
                        )
                )
        );

        context.register(
                WRWorld.ConfiguredFeatures.PURPLE_GEODE_ORE,
                new ConfiguredFeature<>(
                        Feature.ORE,
                        new OreConfiguration(
                                List.of(
                                        OreConfiguration.target(new TagMatchTest(Tags.Blocks.END_STONES), WRBlocks.PURPLE_GEODE_ORE.get().defaultBlockState())
                                ),
                                4,
                                1
                        )
                )
        );
    }
}
