package com.github.wolfshotz.wyrmroost.data;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.github.wolfshotz.wyrmroost.registry.WRBlocks;
import com.github.wolfshotz.wyrmroost.registry.WRItems;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

class RecipeData extends RecipeProvider {
    RecipeData(PackOutput output) {
        super(output);
    }

    private ShapedRecipeBuilder shaped(RecipeCategory category, ItemLike result, int count)
    {
        return ShapedRecipeBuilder.shaped(category, result, count);
    }

    private ShapedRecipeBuilder shaped(RecipeCategory category, ItemLike result) {
        return shaped(category, result, 1);
    }

    private ShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike result, int count) {
        return ShapelessRecipeBuilder.shapeless(category, result, count);
    }

    private ShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike result) {
        return shapeless(category, result, 1);
    }

    /**
     * @param ingredients first element is used for criterion, design accordingly.
     */
    private void shapeless(RecipeCategory category, Consumer<FinishedRecipe> output, ItemLike result, @Nonnull ShapelessPair... ingredients)
    {
        final ShapelessRecipeBuilder builder = shapeless(category, result);
        for (ShapelessPair ingredient : ingredients) builder.requires(ingredient.item, ingredient.count);
        ItemLike firstIngredient = ingredients[0].item;
        builder.unlockedBy("has_" + firstIngredient.asItem().builtInRegistryHolder().key().location().getPath(), has(firstIngredient)).save(output);
    }

    private void armorSet(Consumer<FinishedRecipe> output, ItemLike material, ItemLike helmet, ItemLike chest, ItemLike legs, ItemLike boots) {
        shaped(RecipeCategory.COMBAT, helmet).define('X', material).pattern("XXX").pattern("X X").unlockedBy("has_material", has(material)).save(output);
        shaped(RecipeCategory.COMBAT, chest).define('X', material).pattern("X X").pattern("XXX").unlockedBy("has_material", has(material)).pattern("XXX").save(output);
        shaped(RecipeCategory.COMBAT, legs).define('X', material).pattern("XXX").pattern("X X").unlockedBy("has_material", has(material)).pattern("X X").save(output);
        shaped(RecipeCategory.COMBAT, boots).define('X', material).pattern("X X").pattern("X X").unlockedBy("has_material", has(material)).save(output);
    }

    private void armorSet(Consumer<FinishedRecipe> output, TagKey<Item> materials, ItemLike helmet, ItemLike chest, ItemLike legs, ItemLike boots)
    {
        shaped(RecipeCategory.COMBAT, helmet).define('X', materials).pattern("XXX").pattern("X X").unlockedBy("has_material", has(materials)).save(output);
        shaped(RecipeCategory.COMBAT, chest).define('X', materials).pattern("X X").pattern("XXX").unlockedBy("has_material", has(materials)).pattern("XXX").save(output);
        shaped(RecipeCategory.COMBAT, legs).define('X', materials).pattern("XXX").pattern("X X").unlockedBy("has_material", has(materials)).pattern("X X").save(output);
        shaped(RecipeCategory.COMBAT, boots).define('X', materials).pattern("X X").pattern("X X").unlockedBy("has_material", has(materials)).save(output);
    }

    private void toolSet(Consumer<FinishedRecipe> output, ItemLike material, ItemLike sword, ItemLike pick, ItemLike axe, ItemLike shovel, ItemLike hoe)
    {
        shaped(RecipeCategory.COMBAT, sword).define('X', material).define('|', Items.STICK).pattern("X").pattern("X").pattern("|").unlockedBy("has_material", has(material)).save(output);
        shaped(RecipeCategory.TOOLS, pick).define('X', material).define('|', Items.STICK).pattern("XXX").pattern(" | ").pattern(" | ").unlockedBy("has_material", has(material)).save(output);
        shaped(RecipeCategory.TOOLS, axe).define('X', material).define('|', Items.STICK).pattern("XX").pattern("X|").pattern(" |").unlockedBy("has_material", has(material)).save(output);
        shaped(RecipeCategory.TOOLS, shovel).define('X', material).define('|', Items.STICK).pattern("X").pattern("|").pattern("|").unlockedBy("has_material", has(material)).save(output);
        shaped(RecipeCategory.TOOLS, hoe).define('X', material).define('|', Items.STICK).pattern("XX").pattern(" |").pattern(" |").unlockedBy("has_material", has(material)).save(output);
    }

    private void toolSet(Consumer<FinishedRecipe> output, TagKey<Item> materials, ItemLike sword, ItemLike pick, ItemLike axe, ItemLike shovel, ItemLike hoe)
    {
        shaped(RecipeCategory.COMBAT,sword).define('X', materials).define('|', Items.STICK).pattern("X").pattern("X").pattern("|").unlockedBy("has_material", has(materials)).save(output);
        shaped(RecipeCategory.TOOLS, pick).define('X', materials).define('|', Items.STICK).pattern("XXX").pattern(" | ").pattern(" | ").unlockedBy("has_material", has(materials)).save(output);
        shaped(RecipeCategory.TOOLS, axe).define('X', materials).define('|', Items.STICK).pattern("XX").pattern("X|").pattern(" |").unlockedBy("has_material", has(materials)).save(output);
        shaped(RecipeCategory.TOOLS, shovel).define('X', materials).define('|', Items.STICK).pattern("X").pattern("|").pattern("|").unlockedBy("has_material", has(materials)).save(output);
        shaped(RecipeCategory.TOOLS, hoe).define('X', materials).define('|', Items.STICK).pattern("XX").pattern(" |").pattern(" |").unlockedBy("has_material", has(materials)).save(output);
    }

    private void storageBlock(Consumer<FinishedRecipe> output, ItemLike material, ItemLike block)
    {
        shaped(RecipeCategory.MISC, block).define('X', material).pattern("XXX").pattern("XXX").pattern("XXX").unlockedBy("has_" + material.asItem().builtInRegistryHolder().key().location().getPath(), has(material)).save(output);
        shapeless(RecipeCategory.MISC, material, 9).requires(block).unlockedBy("has_" + block.asItem().builtInRegistryHolder().key().location().getPath(), has(block)).save(output);
    }

    private void smelt(Consumer<FinishedRecipe> output, ItemLike ingredient, ItemLike result, float experience, int time, boolean food)
    {
        String id = result.asItem().builtInRegistryHolder().key().location().getPath();
        String criterion = "has_" + ingredient.asItem().builtInRegistryHolder().key().location().getPath();

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ingredient), food ? RecipeCategory.FOOD : RecipeCategory.MISC, result, experience, time).unlockedBy(criterion, has(ingredient)).save(output, Wyrmroost.rl((id + "_from_smelting")));
        if (food)
        {
            SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ingredient), RecipeCategory.FOOD, result, experience, time + 500).unlockedBy(criterion, has(ingredient)).save(output, Wyrmroost.rl(id + "_from_campfire"));
            SimpleCookingRecipeBuilder.smoking(Ingredient.of(ingredient), RecipeCategory.FOOD, result, experience, time - 100).unlockedBy(criterion, has(ingredient)).save(output, Wyrmroost.rl(id + "_from_smoking"));
        }
        else
            SimpleCookingRecipeBuilder.blasting(Ingredient.of(ingredient), RecipeCategory.MISC, result, experience, time - 100).unlockedBy(criterion, has(ingredient)).save(output, Wyrmroost.rl(id + "_from_blasting"));
    }

    private void smelt(Consumer<FinishedRecipe> output, ItemLike ingredient, ItemLike result, float experience, int time) { smelt(output, ingredient, result, experience, time, false); }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> output) {
        // Misc stuff
        shaped(RecipeCategory.MISC, WRItems.SOUL_CRYSTAL.get()).define('X', WRItems.BLUE_GEODE.get()).define('#', Items.ENDER_EYE).pattern(" X ").pattern("X#X").pattern(" X ").unlockedBy("has_eye", has(Items.ENDER_EYE)).save(output);
        shaped(RecipeCategory.MISC, WRItems.DRAGON_STAFF.get()).define('X', WRItems.RED_GEODE.get()).define('|', Items.BLAZE_ROD).pattern("X").pattern("|").unlockedBy("has_geode", has(WRItems.RED_GEODE.get())).save(output);

        shaped(RecipeCategory.COMBAT, WRItems.BLUE_GEODE_ARROW.get(), 8).define('G', WRItems.BLUE_GEODE.get()).define('|', Items.STICK).define('F', Items.FEATHER).pattern("G").pattern("|").pattern("F").unlockedBy("has_geode", has(WRItems.BLUE_GEODE.get())).save(output);
        shaped(RecipeCategory.COMBAT, WRItems.RED_GEODE_ARROW.get(), 8).define('G', WRItems.RED_GEODE.get()).define('|', Items.STICK).define('F', Items.FEATHER).pattern("G").pattern("|").pattern("F").unlockedBy("has_geode", has(WRItems.RED_GEODE.get())).save(output);
        shaped(RecipeCategory.COMBAT, WRItems.PURPLE_GEODE_ARROW.get(), 8).define('G', WRItems.PURPLE_GEODE.get()).define('|', Items.STICK).define('F', Items.FEATHER).pattern("G").pattern("|").pattern("F").unlockedBy("has_geode", has(WRItems.PURPLE_GEODE.get())).save(output);

        // Materials
        storageBlock(output, WRItems.BLUE_GEODE.get(), WRBlocks.BLUE_GEODE_BLOCK.get());
        smelt(output, WRBlocks.BLUE_GEODE_ORE.get(), WRItems.BLUE_GEODE.get(), 1f, 200);
        storageBlock(output, WRItems.RED_GEODE.get(), WRBlocks.RED_GEODE_BLOCK.get());
        smelt(output, WRBlocks.RED_GEODE_ORE.get(), WRItems.RED_GEODE.get(), 1.5f, 200);
        storageBlock(output, WRItems.PURPLE_GEODE.get(), WRBlocks.PURPLE_GEODE_BLOCK.get());
        smelt(output, WRBlocks.PURPLE_GEODE_ORE.get(), WRItems.PURPLE_GEODE.get(), 2f, 200);

        shaped(RecipeCategory.MISC, WRBlocks.PLATINUM_BLOCK.get()).define('X', WRItems.Tags.PLATINUM_INGOTS).pattern("XXX").pattern("XXX").pattern("XXX").unlockedBy("has_platinum", has(WRItems.PLATINUM_INGOT.get())).save(output);
        shapeless(RecipeCategory.MISC, WRItems.PLATINUM_INGOT.get(), 9).requires(WRBlocks.PLATINUM_BLOCK.get()).unlockedBy("has_platinum", has(WRBlocks.PLATINUM_BLOCK.get())).save(output);
        smelt(output, WRBlocks.PLATINUM_ORE.get(), WRItems.PLATINUM_INGOT.get(), 0.7f, 200);

        // Tools
        toolSet(output, WRItems.BLUE_GEODE.get(), WRItems.BLUE_GEODE_SWORD.get(), WRItems.BLUE_GEODE_PICKAXE.get(), WRItems.BLUE_GEODE_AXE.get(), WRItems.BLUE_GEODE_SHOVEL.get(), WRItems.BLUE_GEODE_HOE.get());
        toolSet(output, WRItems.RED_GEODE.get(), WRItems.RED_GEODE_SWORD.get(), WRItems.RED_GEODE_PICKAXE.get(), WRItems.RED_GEODE_AXE.get(), WRItems.RED_GEODE_SHOVEL.get(), WRItems.RED_GEODE_HOE.get());
        toolSet(output, WRItems.PURPLE_GEODE.get(), WRItems.PURPLE_GEODE_SWORD.get(), WRItems.PURPLE_GEODE_PICKAXE.get(), WRItems.PURPLE_GEODE_AXE.get(), WRItems.PURPLE_GEODE_SHOVEL.get(), WRItems.PURPLE_GEODE_HOE.get());
        toolSet(output, WRItems.Tags.PLATINUM_INGOTS, WRItems.PLATINUM_SWORD.get(), WRItems.PLATINUM_PICKAXE.get(), WRItems.PLATINUM_AXE.get(), WRItems.PLATINUM_SHOVEL.get(), WRItems.PLATINUM_HOE.get());

        armorSet(output, WRItems.BLUE_GEODE.get(), WRItems.BLUE_GEODE_HELMET.get(), WRItems.BLUE_GEODE_CHESTPLATE.get(), WRItems.BLUE_GEODE_LEGGINGS.get(), WRItems.BLUE_GEODE_BOOTS.get());
        armorSet(output, WRItems.RED_GEODE.get(), WRItems.RED_GEODE_HELMET.get(), WRItems.RED_GEODE_CHESTPLATE.get(), WRItems.RED_GEODE_LEGGINGS.get(), WRItems.RED_GEODE_BOOTS.get());
        armorSet(output, WRItems.PURPLE_GEODE.get(), WRItems.PURPLE_GEODE_HELMET.get(), WRItems.PURPLE_GEODE_CHESTPLATE.get(), WRItems.PURPLE_GEODE_LEGGINGS.get(), WRItems.PURPLE_GEODE_BOOTS.get());
        armorSet(output, WRItems.Tags.PLATINUM_INGOTS, WRItems.PLATINUM_HELMET.get(), WRItems.PLATINUM_CHESTPLATE.get(), WRItems.PLATINUM_LEGGINGS.get(), WRItems.PLATINUM_BOOTS.get());

        shapeless(RecipeCategory.COMBAT, output, WRItems.DRAKE_HELMET.get(), new ShapelessPair(WRItems.DRAKE_BACKPLATE.get(), 3), new ShapelessPair(WRItems.PLATINUM_HELMET.get()));
        shapeless(RecipeCategory.COMBAT, output, WRItems.DRAKE_CHESTPLATE.get(), new ShapelessPair(WRItems.DRAKE_BACKPLATE.get(), 6), new ShapelessPair(WRItems.PLATINUM_CHESTPLATE.get()));
        shapeless(RecipeCategory.COMBAT, output, WRItems.DRAKE_LEGGINGS.get(), new ShapelessPair(WRItems.DRAKE_BACKPLATE.get(), 5), new ShapelessPair(WRItems.PLATINUM_LEGGINGS.get()));
        shapeless(RecipeCategory.COMBAT, output, WRItems.DRAKE_BOOTS.get(), new ShapelessPair(WRItems.DRAKE_BACKPLATE.get(), 2), new ShapelessPair(WRItems.PLATINUM_BOOTS.get()));

        // Food
        smelt(output, WRItems.LDWYRM.get(), WRItems.COOKED_MINUTUS.get(), 0.35f, 200, true);
        smelt(output, WRItems.RAW_LOWTIER_MEAT.get(), WRItems.COOKED_LOWTIER_MEAT.get(), 0.35f, 150, true);
        smelt(output, WRItems.RAW_COMMON_MEAT.get(), WRItems.COOKED_COMMON_MEAT.get(), 0.35f, 200, true);
        smelt(output, WRItems.RAW_APEX_MEAT.get(), WRItems.COOKED_APEX_MEAT.get(), 0.35f, 200, true);
        smelt(output, WRItems.RAW_BEHEMOTH_MEAT.get(), WRItems.COOKED_BEHEMOTH_MEAT.get(), 0.5f, 250, true);
        shaped(RecipeCategory.FOOD, WRItems.JEWELLED_APPLE.get()).define('A', Items.APPLE).define('G', WRItems.Tags.GEODES).pattern(" G ").pattern("GAG").pattern(" G ").unlockedBy("has_geode", has(WRItems.BLUE_GEODE.get())).save(output);

        // Dragon armor
        shaped(RecipeCategory.COMBAT, WRItems.DRAGON_ARMOR_IRON.get()).define('X', Items.IRON_INGOT).define('#', Items.IRON_BLOCK).pattern("X# ").pattern("X #").pattern(" X ").unlockedBy("has_iron", has(Items.IRON_INGOT)).save(output);
        shaped(RecipeCategory.COMBAT, WRItems.DRAGON_ARMOR_GOLD.get()).define('X', Items.GOLD_INGOT).define('#', Items.GOLD_BLOCK).pattern("X# ").pattern("X #").pattern(" X ").unlockedBy("has_gold", has(Items.GOLD_INGOT)).save(output);
        shaped(RecipeCategory.COMBAT, WRItems.DRAGON_ARMOR_DIAMOND.get()).define('X', Items.DIAMOND).define('#', Items.DIAMOND_BLOCK).pattern("X# ").pattern("X #").pattern(" X ").unlockedBy("has_diamond", has(Items.DIAMOND)).save(output);
        shaped(RecipeCategory.COMBAT, WRItems.DRAGON_ARMOR_PLATINUM.get()).define('X', WRItems.PLATINUM_INGOT.get()).define('#', WRBlocks.PLATINUM_BLOCK.get()).pattern("X# ").pattern("X #").pattern(" X ").unlockedBy("has_platinum", has(WRItems.PLATINUM_INGOT.get())).save(output);
        shaped(RecipeCategory.COMBAT, WRItems.DRAGON_ARMOR_BLUE_GEODE.get()).define('X', WRItems.BLUE_GEODE.get()).define('#', WRBlocks.BLUE_GEODE_BLOCK.get()).pattern("X# ").pattern("X #").pattern(" X ").unlockedBy("has_blue_geode", has(WRItems.BLUE_GEODE.get())).save(output);
        shaped(RecipeCategory.COMBAT, WRItems.DRAGON_ARMOR_RED_GEODE.get()).define('X', WRItems.RED_GEODE.get()).define('#', WRBlocks.RED_GEODE_BLOCK.get()).pattern("X# ").pattern("X #").pattern(" X ").unlockedBy("has_red_geode", has(WRItems.RED_GEODE.get())).save(output);
        shaped(RecipeCategory.COMBAT, WRItems.DRAGON_ARMOR_PURPLE_GEODE.get()).define('X', WRItems.PURPLE_GEODE.get()).define('#', WRBlocks.PURPLE_GEODE_BLOCK.get()).pattern("X# ").pattern("X #").pattern(" X ").unlockedBy("has_purple_geode", has(WRItems.PURPLE_GEODE.get())).save(output);
        shaped(RecipeCategory.COMBAT, WRItems.DRAGON_ARMOR_NETHERITE.get()).define('X', Items.NETHERITE_INGOT).define('#', Items.NETHERITE_BLOCK).pattern("X# ").pattern("X #").pattern(" X ").unlockedBy("has_netherite", has(Items.NETHERITE_INGOT)).save(output);
    }

    private static class ShapelessPair
    {
        ItemLike item;
        int count;

        public ShapelessPair(ItemLike item, int count)
        {
            this.item = item;
            this.count = count;
        }

        public ShapelessPair(ItemLike item)
        {
            this.item = item;
            this.count = 1;
        }
    }
}
