package com.github.wolfshotz.wyrmroost.data;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

// Shared RegistrySetBuilder for configured features, placed features, and biome modifiers.
public class WorldGenData extends DatapackBuiltinEntriesProvider {

    public WorldGenData(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, new RegistrySetBuilder()
                .add(Registries.CONFIGURED_FEATURE, ConfiguredFeatureData::bootstrap)
                .add(Registries.PLACED_FEATURE, PlacedFeatureData::bootstrap)
                .add(ForgeRegistries.Keys.BIOME_MODIFIERS, BiomeModifiersData::bootstrap),
                Set.of(Wyrmroost.MOD_ID));
    }

    @Override
    public String getName() {
        return "Wyrmroost World Generation (Configured/Placed Features, Biome Modifiers)";
    }
}
