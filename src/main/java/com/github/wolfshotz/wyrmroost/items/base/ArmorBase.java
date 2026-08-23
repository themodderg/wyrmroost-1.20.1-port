package com.github.wolfshotz.wyrmroost.items.base;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;

import java.util.List;

/**
 * Helper class used to help register playerArmor items
 */
public class ArmorBase extends ArmorItem
{

    public ArmorBase(ArmorMaterial armorMaterial, Type type, Properties properties, int durability) {
        super(armorMaterial, type, properties.stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level level, List<Component> lines, TooltipFlag flags) {
        super.appendHoverText(stack, level, lines, flags);
        lines.add(Component.translatable("item.wyrmroost.armors.set", Component.translatable("item.wyrmroost.armors." + getMaterialName(getMaterial())).withStyle(stack.getRarity().getStyleModifier())));

        if (hasDescription())
        {
            lines.add(Component.empty());
            lines.add(Component.translatable(String.format("item.wyrmroost.armors.%s.desc", getMaterialName(getMaterial()))));
        }
    }

    protected boolean hasDescription()
    {
        return false;
    }

    public void applyFullSetBonus(LivingEntity entity, boolean hasFullSet) {}

    public static boolean hasFullSet(LivingEntity entity) {
        Item prev = null;
        for (ItemStack itemStack : entity.getArmorSlots()) {

            Item item = itemStack.getItem();
            if (prev == null || item.getClass() == prev.getClass()) prev = item;
            else return false;
        }
        return true;
    }

    private String getMaterialName(ArmorMaterial material) {
        String name = material.getName();
        int colon = name.indexOf(':');
        return colon >= 0 ? name.substring(colon + 1) : name;
    }
}
