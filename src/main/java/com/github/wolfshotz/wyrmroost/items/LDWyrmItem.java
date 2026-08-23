package com.github.wolfshotz.wyrmroost.items;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.github.wolfshotz.wyrmroost.client.ClientEvents;
import com.github.wolfshotz.wyrmroost.entities.dragon.LDWyrmEntity;
import com.github.wolfshotz.wyrmroost.registry.WREntities;
import com.github.wolfshotz.wyrmroost.registry.WRItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLLoader;

public class LDWyrmItem extends Item {
    public static final String DATA_CONTENTS = "DesertWyrm"; // Should ALWAYS be a compound. If it throws a cast class exception SOMETHING fucked up.

    public LDWyrmItem() {
        super(WRItems.builder());
        if (FMLLoader.getDist() == Dist.CLIENT) {
            ClientEvents.CALLBACKS.add(() -> ItemProperties.register(this, Wyrmroost.rl("is_alive"), (stack, world, player, seed) -> {
                if (stack.hasTag() && stack.getTag().contains("dragon_tag")) return 1f;
                return 0f;
            }));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        if (stack.hasTag() && stack.getTag().contains("dragon_tag")) {
            Level world = context.getLevel();
            if (!world.isClientSide()) {
                BlockPos pos = context.getClickedPos().offset(context.getClickedFace().getNormal());
                CompoundTag contents = stack.getTag().getCompound("dragon_tag");
                LDWyrmEntity entity = (LDWyrmEntity) WREntities.LESSER_DESERTWYRM.get().create(world);

                entity.load(contents);
                if (stack.hasCustomHoverName())
                    entity.setCustomName(stack.getHoverName()); // Item name takes priority
                entity.setPos(pos.getX(), pos.getY(), pos.getZ());
                world.addFreshEntity(entity);
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}

