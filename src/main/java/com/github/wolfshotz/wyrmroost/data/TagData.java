package com.github.wolfshotz.wyrmroost.data;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.github.wolfshotz.wyrmroost.registry.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.data.tags.DamageTypeTagsProvider;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class TagData
{
    // note block tags need to run before item tags
    static void provide(DataGenerator gen, boolean add, ExistingFileHelper fileHelper, PackOutput output, CompletableFuture<HolderLookup.Provider> provider)
    {
        BlockData blockGen = new BlockData(output, provider, fileHelper);
        gen.addProvider(add, blockGen);
        gen.addProvider(add, new ItemData(output, provider, blockGen.contentsGetter(), fileHelper));
        gen.addProvider(add, new EntityData(output, provider, fileHelper));
        gen.addProvider(add, new DamageTypeData(output, provider, fileHelper));
        gen.addProvider(add, new BiomeData(output, provider, fileHelper));
    }

    private static class ItemData extends ItemTagsProvider
    {
        public ItemData(PackOutput output, CompletableFuture<HolderLookup.Provider> provider,
                        CompletableFuture<TagLookup<Block>> blockData, ExistingFileHelper fileHelper)
        {
            super(output, provider, blockData, Wyrmroost.MOD_ID, fileHelper );
        }

        @Override
        protected void addTags(HolderLookup.Provider var1) {
            WRBlocks.Tags.ITEM_BLOCK_TAGS.forEach(this::copy);

            tag(Tags.Items.EGGS).add(WRItems.DRAGON_EGG.get());

            tag(ItemTags.PIGLIN_LOVED).add(WRItems.DRAGON_ARMOR_GOLD.get()); // PIGLIN_LOVED

            tag(Tags.Items.GEMS).addTag(WRItems.Tags.GEODES);
            tag(WRItems.Tags.GEODES).add(WRItems.BLUE_GEODE.get(), WRItems.RED_GEODE.get(), WRItems.PURPLE_GEODE.get());

            tag(WRItems.Tags.DRAGON_MEATS).add(WRItems.RAW_LOWTIER_MEAT.get(), WRItems.COOKED_LOWTIER_MEAT.get(), WRItems.RAW_COMMON_MEAT.get(), WRItems.COOKED_COMMON_MEAT.get(), WRItems.RAW_APEX_MEAT.get(), WRItems.COOKED_APEX_MEAT.get(), WRItems.RAW_BEHEMOTH_MEAT.get(), WRItems.COOKED_BEHEMOTH_MEAT.get());
            // FOODS_RAW_MEAT / FOODS_COOKED_MEAT tags are 1.20.5+ (Forge) — dropped on 1.20.1 port.
            // WRItems.Tags.DRAGON_MEATS above still groups all meats for the mod's own use.

            tag(Tags.Items.INGOTS).addTag(WRItems.Tags.PLATINUM_INGOTS);
            tag(WRItems.Tags.PLATINUM_INGOTS).add(WRItems.PLATINUM_INGOT.get());

            tag(WRItems.Tags.GEODE_TIPPED_ARROWS).add(WRItems.BLUE_GEODE_ARROW.get(), WRItems.RED_GEODE_ARROW.get(), WRItems.PURPLE_GEODE_ARROW.get());
            tag(ItemTags.ARROWS).addTag(WRItems.Tags.GEODE_TIPPED_ARROWS);

            tag(ItemTags.BEACON_PAYMENT_ITEMS).addTag(WRItems.Tags.GEODES);

            tag(WRItems.Tags.ALPINE_FOOD)
                    .add(Items.HONEYCOMB)
                    .add(Items.HONEY_BOTTLE)
            ;
            tag(WRItems.Tags.BUTTERFLY_LEVIATHAN_FOOD)
                    .addTag(WRItems.Tags.DRAGON_MEATS)
            ;
            tag(WRItems.Tags.CANARI_WYVERN_FOOD).add(Items.SWEET_BERRIES);
            tag(WRItems.Tags.DRAGON_FRUIT_DRAKE_FOOD).add(Items.APPLE);
            tag(WRItems.Tags.OVERWORLD_DRAKE_FOOD).addTag(Tags.Items.CROPS_WHEAT);
            tag(WRItems.Tags.ROOST_STALKER_FOOD)
                    .addTag(WRItems.Tags.DRAGON_MEATS)
            ;
            tag(WRItems.Tags.ROYAL_RED_FOOD)
                    .addTag(WRItems.Tags.DRAGON_MEATS)
            ;
            tag(WRItems.Tags.SILVER_GLIDER_FOOD)
                    .addTag(ItemTags.FISHES)
            ;

            tag(WRItems.Tags.ALPINE_BREEDING_ITEMS).addTag(WRItems.Tags.ALPINE_FOOD);
            tag(WRItems.Tags.BUTTERFLY_LEVIATHAN_BREEDING_ITEMS).add(Items.KELP);
            tag(WRItems.Tags.CANARI_WYVERN_BREEDING_ITEMS).addTag(WRItems.Tags.CANARI_WYVERN_FOOD);
            tag(WRItems.Tags.DRAGON_FRUIT_DRAKE_BREEDING_ITEMS).addTag(WRItems.Tags.DRAGON_FRUIT_DRAKE_FOOD);
            tag(WRItems.Tags.OVERWORLD_DRAKE_BREEDING_ITEMS).addTag(WRItems.Tags.OVERWORLD_DRAKE_FOOD);
            tag(WRItems.Tags.ROOST_STALKER_BREEDING_ITEMS).addTag(Tags.Items.NUGGETS_GOLD);
            tag(WRItems.Tags.ROYAL_RED_BREEDING_ITEMS).addTag(WRItems.Tags.ROYAL_RED_FOOD);
            tag(WRItems.Tags.SILVER_GLIDER_BREEDING_ITEMS).addTag(WRItems.Tags.SILVER_GLIDER_FOOD);

            tag(WRItems.Tags.ACTIVATES_DRAGON_FRUIT_DRAKE_CROPS_GROWTH).add(Items.GLISTERING_MELON_SLICE);
            tag(WRItems.Tags.ROOST_STALKER_TAMING_ITEMS)
                    .addTag(Tags.Items.EGGS);

            tag(ItemTags.PICKAXES)
                    .add(WRItems.BLUE_GEODE_PICKAXE.get())
                    .add(WRItems.RED_GEODE_PICKAXE.get())
                    .add(WRItems.PURPLE_GEODE_PICKAXE.get())
                    .add(WRItems.PLATINUM_PICKAXE.get())
            ;

            tag(ItemTags.SHOVELS)
                    .add(WRItems.BLUE_GEODE_SHOVEL.get())
                    .add(WRItems.RED_GEODE_SHOVEL.get())
                    .add(WRItems.PURPLE_GEODE_SHOVEL.get())
                    .add(WRItems.PLATINUM_SHOVEL.get())
            ;

            tag(ItemTags.SWORDS)
                    .add(WRItems.BLUE_GEODE_SWORD.get())
                    .add(WRItems.RED_GEODE_SWORD.get())
                    .add(WRItems.PURPLE_GEODE_SWORD.get())
                    .add(WRItems.PLATINUM_SWORD.get())
            ;

            tag(ItemTags.HOES)
                    .add(WRItems.BLUE_GEODE_HOE.get())
                    .add(WRItems.RED_GEODE_HOE.get())
                    .add(WRItems.PURPLE_GEODE_HOE.get())
                    .add(WRItems.PLATINUM_HOE.get())
            ;

            tag(ItemTags.AXES)
                    .add(WRItems.BLUE_GEODE_AXE.get())
                    .add(WRItems.RED_GEODE_AXE.get())
                    .add(WRItems.PURPLE_GEODE_AXE.get())
                    .add(WRItems.PLATINUM_AXE.get())
            ;

            tag(Tags.Items.ARMORS_HELMETS)
                    .add(WRItems.BLUE_GEODE_HELMET.get())
                    .add(WRItems.RED_GEODE_HELMET.get())
                    .add(WRItems.PURPLE_GEODE_HELMET.get())
                    .add(WRItems.PLATINUM_HELMET.get())
                    .add(WRItems.DRAKE_HELMET.get())
            ;

            tag(Tags.Items.ARMORS_CHESTPLATES)
                    .add(WRItems.BLUE_GEODE_CHESTPLATE.get())
                    .add(WRItems.RED_GEODE_CHESTPLATE.get())
                    .add(WRItems.PURPLE_GEODE_CHESTPLATE.get())
                    .add(WRItems.PLATINUM_CHESTPLATE.get())
                    .add(WRItems.DRAKE_CHESTPLATE.get())
            ;

            tag(Tags.Items.ARMORS_LEGGINGS)
                    .add(WRItems.BLUE_GEODE_LEGGINGS.get())
                    .add(WRItems.RED_GEODE_LEGGINGS.get())
                    .add(WRItems.PURPLE_GEODE_LEGGINGS.get())
                    .add(WRItems.PLATINUM_LEGGINGS.get())
                    .add(WRItems.DRAKE_LEGGINGS.get())
            ;

            tag(Tags.Items.ARMORS_BOOTS)
                    .add(WRItems.BLUE_GEODE_BOOTS.get())
                    .add(WRItems.RED_GEODE_BOOTS.get())
                    .add(WRItems.PURPLE_GEODE_BOOTS.get())
                    .add(WRItems.PLATINUM_BOOTS.get())
                    .add(WRItems.DRAKE_BOOTS.get())
            ;
        }
    }

    private static class BlockData extends BlockTagsProvider
    {
        public BlockData(PackOutput output, CompletableFuture<HolderLookup.Provider> provider, ExistingFileHelper existingFileHelper)
        {
            super(output, provider, Wyrmroost.MOD_ID, existingFileHelper);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected void addTags(HolderLookup.Provider var1) {
            tag(BlockTags.BEACON_BASE_BLOCKS).addTag(WRBlocks.Tags.STORAGE_BLOCKS_GEODE);

            tag(Tags.Blocks.ORES).addTag(WRBlocks.Tags.ORES_GEODE).addTag(WRBlocks.Tags.ORES_PLATINUM);
            tag(WRBlocks.Tags.ORES_GEODE).add(WRBlocks.BLUE_GEODE_ORE.get(), WRBlocks.RED_GEODE_ORE.get(), WRBlocks.PURPLE_GEODE_ORE.get());
            tag(WRBlocks.Tags.ORES_PLATINUM).add(WRBlocks.PLATINUM_ORE.get());
            tag(Tags.Blocks.ORES_IN_GROUND_NETHERRACK).add(WRBlocks.RED_GEODE_ORE.get());
            tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(WRBlocks.BLUE_GEODE_ORE.get(), WRBlocks.PLATINUM_ORE.get());

            tag(Tags.Blocks.STORAGE_BLOCKS).addTags(WRBlocks.Tags.STORAGE_BLOCKS_GEODE, WRBlocks.Tags.STORAGE_BLOCKS_PLATINUM);
            tag(WRBlocks.Tags.STORAGE_BLOCKS_GEODE);
            tag(WRBlocks.Tags.STORAGE_BLOCKS_PLATINUM).add(WRBlocks.PLATINUM_BLOCK.get());

            tag(BlockTags.DRAGON_IMMUNE).add(WRBlocks.PURPLE_GEODE_ORE.get());

            tag(WRBlocks.Tags.DRAGON_FRUIT_DRAKE_CAN_SPAWN_ON).add(Blocks.JUNGLE_LEAVES);

            tag(WRBlocks.Tags.LESSER_DESERT_WYRM_CAN_BURROW_IN).addTag(Tags.Blocks.SAND);

            tag(BlockTags.NEEDS_STONE_TOOL)
                    .add(WRBlocks.PLATINUM_ORE.get())
                    .add(WRBlocks.PLATINUM_BLOCK.get())
            ;

            tag(BlockTags.NEEDS_IRON_TOOL)
                    .add(WRBlocks.BLUE_GEODE_ORE.get(), WRBlocks.RED_GEODE_ORE.get(), WRBlocks.PURPLE_GEODE_ORE.get())
                    .add(WRBlocks.BLUE_GEODE_BLOCK.get(), WRBlocks.RED_GEODE_BLOCK.get(), WRBlocks.PURPLE_GEODE_BLOCK.get())
            ;

            tag(BlockTags.MINEABLE_WITH_PICKAXE)
                    .add(WRBlocks.PLATINUM_ORE.get())
                    .add(WRBlocks.PLATINUM_BLOCK.get())
                    .add(WRBlocks.BLUE_GEODE_ORE.get(), WRBlocks.RED_GEODE_ORE.get(), WRBlocks.PURPLE_GEODE_ORE.get())
                    .add(WRBlocks.BLUE_GEODE_BLOCK.get(), WRBlocks.RED_GEODE_BLOCK.get(), WRBlocks.PURPLE_GEODE_BLOCK.get())
            ;
        }
    }

    private static class EntityData extends EntityTypeTagsProvider
    {
        private EntityData(PackOutput output, CompletableFuture<HolderLookup.Provider> provider, ExistingFileHelper existingFileHelper) {
            super(output, provider, Wyrmroost.MOD_ID, existingFileHelper);
        }

        @Override
        protected void addTags(HolderLookup.Provider var1) {
            tag(WREntities.Tags.GEODE_ARROWS)
                    .add(WREntities.BLUE_GEODE_TIPPED_ARROW.get())
                    .add(WREntities.RED_GEODE_TIPPED_ARROW.get())
                    .add(WREntities.PURPLE_GEODE_TIPPED_ARROW.get())
            ;
            tag(EntityTypeTags.ARROWS).addTag(WREntities.Tags.GEODE_ARROWS);
            tag(EntityTypeTags.DISMOUNTS_UNDERWATER)
                    .add(WREntities.ALPINE.get())
                    .add(WREntities.ROYAL_RED.get())
                    .add(WREntities.OVERWORLD_DRAKE.get())
            ;

            tag(WREntities.Tags.DRAGONS)
                    .add(WREntities.ALPINE.get())
                    .add(WREntities.BUTTERFLY_LEVIATHAN.get())
                    .add(WREntities.CANARI_WYVERN.get())
                    .add(WREntities.COIN_DRAGON.get())
                    .add(WREntities.DRAGON_FRUIT_DRAKE.get())
                    .add(WREntities.LESSER_DESERTWYRM.get())
                    .add(WREntities.OVERWORLD_DRAKE.get())
                    .add(WREntities.ROOSTSTALKER.get())
                    .add(WREntities.ROYAL_RED.get())
                    .add(WREntities.SILVER_GLIDER.get())
            ;

            tag(WREntities.Tags.SOUL_CRYSTAL_CAN_FIT)
                    .addTag(WREntities.Tags.DRAGONS)
                    .addOptional(ResourceLocation.fromNamespaceAndPath("iceandfire", "fire_dragon"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("iceandfire", "lightning_dragon"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("iceandfire", "ice_dragon"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("iceandfire", "amphithere"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("dmr", "dragon"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("uselessreptile", "wyvern"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("uselessreptile", "moleclaw"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("uselessreptile", "river_pikehorn"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("uselessreptile", "lightning_chaser"))
            ;

            // No UNDEAD/ILLAGER/ARTHROPOD tags in 1.20.1; RAIDERS covers illagers, add the rest by hand
            tag(WREntities.Tags.HOME_DEFENDER_ATTACKABLE)
                    .addTag(EntityTypeTags.RAIDERS)
                    .add(EntityType.ZOMBIE)
                    .add(EntityType.ZOMBIE_VILLAGER)
                    .add(EntityType.HUSK)
                    .add(EntityType.DROWNED)
                    .add(EntityType.ZOMBIFIED_PIGLIN)
                    .add(EntityType.ZOGLIN)
                    .add(EntityType.SKELETON)
                    .add(EntityType.STRAY)
                    .add(EntityType.WITHER_SKELETON)
                    .add(EntityType.WITHER)
                    .add(EntityType.PHANTOM)
                    .add(EntityType.SPIDER)
                    .add(EntityType.CAVE_SPIDER)
                    .add(EntityType.SILVERFISH)
                    .add(EntityType.ENDERMITE)
                    .remove(EntityType.SKELETON_HORSE)
                    .remove(EntityType.ZOMBIE_HORSE)
            ;

            // No vanilla AQUATIC tag in 1.20.1 either - just the two aquatic hostiles worth zapping.
            tag(WREntities.Tags.BUTTERFLY_LEVIATHAN_CONDUIT_TARGETS)
                    .addTag(WREntities.Tags.HOME_DEFENDER_ATTACKABLE)
                    .add(EntityType.GUARDIAN)
                    .add(EntityType.ELDER_GUARDIAN)
            ;
        }
    }

    private static class DamageTypeData extends DamageTypeTagsProvider {

        public DamageTypeData(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
            super(output, lookupProvider, Wyrmroost.MOD_ID, existingFileHelper);
        }

        @Override
        protected void addTags(HolderLookup.Provider p_270108_) {
            tag(DamageTypeTags.IS_FIRE)
                    .addOptional(WRDamageTypes.FIRE_BREATH_0.location())
                    .addOptional(WRDamageTypes.FIRE_BREATH_1.location())
            ;
            tag(DamageTypeTags.IS_PROJECTILE)
                    .addOptional(WRDamageTypes.FIRE_BREATH_0.location())
                    .addOptional(WRDamageTypes.FIRE_BREATH_1.location())
                    .addOptional(WRDamageTypes.WIND_GUST.location())
            ;
        }
    }

    private static class BiomeData extends BiomeTagsProvider {

        public BiomeData(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
            super(output, lookupProvider, Wyrmroost.MOD_ID, existingFileHelper);
        }

        @Override
        protected void addTags(HolderLookup.Provider p_270108_) {
            tag(WRBiomes.Tags.ALPINE_CAN_SPAWN)
                    .add(Biomes.MEADOW)
            ;

            tag(WRBiomes.Tags.BUTTERFLY_LEVIATHAN_CAN_SPAWN)
                    .addTag(BiomeTags.IS_OCEAN);

            tag(WRBiomes.Tags.CANARI_WYVERN_CAN_SPAWN)
                    .addTag(Tags.Biomes.IS_SWAMP);

            tag(WRBiomes.Tags.DRAGON_FRUIT_DRAKE_CAN_SPAWN)
                    .addTag(BiomeTags.IS_JUNGLE);

            tag(WRBiomes.Tags.LESSER_DESERT_WYRM_CAN_SPAWN)
                    .addTag(Tags.Biomes.IS_DESERT);

            tag(WRBiomes.Tags.OVERWORLD_DRAKE_CAN_SPAWN)
                    .addTag(Tags.Biomes.IS_PLAINS)
                    .addTag(BiomeTags.IS_SAVANNA)
            ;

            tag(WRBiomes.Tags.ROOST_STALKER_CAN_SPAWN)
                    .addTag(Tags.Biomes.IS_PLAINS)
                    .addTag(BiomeTags.IS_FOREST)
            ;

            tag(WRBiomes.Tags.ROYAL_RED_CAN_SPAWN).addTag(BiomeTags.IS_MOUNTAIN);

            tag(WRBiomes.Tags.SILVER_GLIDER_CAN_SPAWN)
                    .addTag(BiomeTags.IS_OCEAN)
                    .addTag(BiomeTags.IS_BEACH);
        }
    }
}