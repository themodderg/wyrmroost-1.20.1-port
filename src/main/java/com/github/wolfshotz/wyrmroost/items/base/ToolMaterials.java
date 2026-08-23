package com.github.wolfshotz.wyrmroost.items.base;

import com.github.wolfshotz.wyrmroost.registry.WRItems;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public enum ToolMaterials implements Tier {
    BLUE_GEODE(7.5f, 0.5f, 1732, 3, 20, Ingredient.of(WRItems.BLUE_GEODE.get())),
    RED_GEODE(8.5f, 0.5f, 2031, 3, 20, Ingredient.of(WRItems.RED_GEODE.get())),
    PURPLE_GEODE(10f, 0, 4214, 3, 25, Ingredient.of(WRItems.PURPLE_GEODE.get())),
    PLATINUM(6.5f, 0, 425, 2, 18, Ingredient.of(WRItems.PLATINUM_INGOT.get()));

    private final float efficiency, attackDamage;
    private final int durability, level, enchantibility;
    private final Ingredient repairMaterial;

    ToolMaterials(float efficiency, float attackDmgMod, int durability, int level, int enchantibility, Ingredient repairMaterial)
    {
        this.efficiency = efficiency;
        this.attackDamage = attackDmgMod;
        this.durability = durability;
        this.level = level;
        this.enchantibility = enchantibility;
        this.repairMaterial = repairMaterial;
    }

    @Override
    public int getUses() { return durability; }

    @Override
    public float getSpeed() { return efficiency; }

    @Override
    public float getAttackDamageBonus() { return attackDamage; }

    @Override
    public int getLevel() { return level; }

    @Override
    public int getEnchantmentValue() { return enchantibility; }

    @Override
    public Ingredient getRepairIngredient() { return repairMaterial; }
}
