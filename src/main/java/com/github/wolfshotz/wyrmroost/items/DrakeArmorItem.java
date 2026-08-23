package com.github.wolfshotz.wyrmroost.items;

import com.github.wolfshotz.wyrmroost.items.base.ArmorBase;
import com.github.wolfshotz.wyrmroost.registry.WRArmorMaterials;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public class DrakeArmorItem extends ArmorBase
{
    private static final UUID KB_RESISTANCE_ID = UUID.fromString("6c9d1c0b-0d3f-4a53-9c33-9c1e2e7c9f11");
    private static final AttributeModifier KB_RESISTANCE = new AttributeModifier(KB_RESISTANCE_ID, "wyrmroost.drake_set", 10, AttributeModifier.Operation.ADDITION);

    public DrakeArmorItem(Type type, Properties properties) {
        super(WRArmorMaterials.DRAKE, type, properties, 25);
    }

    @Override
    public void applyFullSetBonus(LivingEntity entity, boolean hasFullSet)
    {
        AttributeInstance attribute = entity.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (attribute.getModifier(KB_RESISTANCE_ID) != null) attribute.removeModifier(KB_RESISTANCE_ID);
        if (hasFullSet) attribute.addTransientModifier(KB_RESISTANCE);
    }

    @Override
    protected boolean hasDescription()
    {
        return true;
    }
}
