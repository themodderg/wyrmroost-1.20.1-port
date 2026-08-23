package com.github.wolfshotz.wyrmroost.registry;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.util.LazyLoadedValue;

import java.util.function.Supplier;

/**
 * Custom armor materials for the mod, ported to the 1.20.1 {@link ArmorMaterial} interface.
 */
public enum WRArmorMaterials implements ArmorMaterial
{
    // Protection values are ordered {boots, legs, chest, helmet} - chestplate must give more
    // defense than leggings.
    BLUE_GEODE("blue_geode",     33, new int[]{3, 5, 7, 3}, 25, SoundEvents.ARMOR_EQUIP_DIAMOND, 1.0f,  0f, () -> Ingredient.of(WRItems.BLUE_GEODE.get())),
    RED_GEODE ("red_geode",      37, new int[]{3, 6, 8, 3}, 25, SoundEvents.ARMOR_EQUIP_DIAMOND, 2.5f,  0f, () -> Ingredient.of(WRItems.RED_GEODE.get())),
    PURPLE_GEODE("purple_geode", 41, new int[]{4, 7, 10, 4}, 28, SoundEvents.ARMOR_EQUIP_DIAMOND, 4.0f, 0f, () -> Ingredient.of(WRItems.PURPLE_GEODE.get())),
    PLATINUM  ("platinum",       15, new int[]{2, 5, 7, 2}, 10, SoundEvents.ARMOR_EQUIP_IRON,    0.1f,  0f, () -> Ingredient.of(WRItems.PLATINUM_INGOT.get())),
    DRAKE     ("drake",           5, new int[]{3, 6, 8, 3},  0, SoundEvents.ARMOR_EQUIP_LEATHER, 1.2f,  0f, () -> Ingredient.of(WRItems.DRAKE_BACKPLATE.get()));

    private static final int[] BASE_DURABILITY = {13, 15, 16, 11}; // vanilla per-type multipliers: boots, legs, chest, helmet

    private final String name;
    private final int durabilityMultiplier;
    private final int[] slotProtections; // order: BOOTS, LEGGINGS, CHESTPLATE, HELMET (matches vanilla ArmorMaterials enum)
    private final int enchantability;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;
    private final LazyLoadedValue<Ingredient> repair;

    WRArmorMaterials(String name, int durabilityMultiplier, int[] slotProtections, int enchantability, SoundEvent equipSound,
                     float toughness, float knockbackResistance, Supplier<Ingredient> repair)
    {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.slotProtections = slotProtections;
        this.enchantability = enchantability;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repair = new LazyLoadedValue<>(repair);
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type)
    {
        return BASE_DURABILITY[type.getSlot().getIndex()] * durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type)
    {
        return slotProtections[type.getSlot().getIndex()];
    }

    @Override
    public int getEnchantmentValue()
    {
        return enchantability;
    }

    @Override
    public SoundEvent getEquipSound()
    {
        return equipSound;
    }

    @Override
    public Ingredient getRepairIngredient()
    {
        return repair.get();
    }

    @Override
    public String getName()
    {
        return Wyrmroost.MOD_ID + ":" + name;
    }

    @Override
    public float getToughness()
    {
        return toughness;
    }

    @Override
    public float getKnockbackResistance()
    {
        return knockbackResistance;
    }
}
