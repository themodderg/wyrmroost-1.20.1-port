package com.github.wolfshotz.wyrmroost.compat.jade;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.github.wolfshotz.wyrmroost.entities.dragon.AbstractDragonEntity;
import com.github.wolfshotz.wyrmroost.entities.dragon.RoyalRedEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade (WAILA) integration. Auto-discovered via the {@link WailaPlugin} annotation, so this
 * compiles and runs fine whether or not Jade is installed. Adds dragon-specific tooltip info
 * (gender, growth stage, behavior state) on top of Jade's default entity tooltip.
 */
@WailaPlugin
public class WyrmroostJadePlugin implements IWailaPlugin, IEntityComponentProvider {

    private static ResourceLocation id(String path) {
        return Wyrmroost.rl("jade_" + path);
    }

    private static final ResourceLocation UID = id("dragon_info");

    @Override
    public void register(IWailaCommonRegistration registration) {
        // nothing to sync, tooltip fields are already client-side synced entity data
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(this, AbstractDragonEntity.class);
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof AbstractDragonEntity dragon)) return;

        if (dragon.hasGender())
        {
            tooltip.add(Component.translatable("jade.wyrmroost.gender",
                    Component.translatable(dragon.isMale() ? "jade.wyrmroost.gender.male" : "jade.wyrmroost.gender.female")));
        }

        if (dragon.isBaby())
        {
            tooltip.add(Component.translatable("jade.wyrmroost.growing").withStyle(ChatFormatting.GRAY));
        }

        if (dragon instanceof RoyalRedEntity royalRed && royalRed.isKnockedOut())
        {
            // Knockout happens before taming too (it's how Royal Reds are tamed), so this is
            // checked regardless of isTame().
            tooltip.add(Component.translatable("jade.wyrmroost.knocked_out").withStyle(ChatFormatting.RED));
        }
        else if (dragon.isSleeping())
        {
            tooltip.add(Component.translatable("jade.wyrmroost.sleeping").withStyle(ChatFormatting.AQUA));
        }
        else if (dragon.isTame() && dragon.isInSittingPose())
        {
            tooltip.add(Component.translatable("jade.wyrmroost.sitting").withStyle(ChatFormatting.GRAY));
        }

        if (dragon.isTame() && dragon.isInLove())
        {
            tooltip.add(Component.translatable("jade.wyrmroost.in_love").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
