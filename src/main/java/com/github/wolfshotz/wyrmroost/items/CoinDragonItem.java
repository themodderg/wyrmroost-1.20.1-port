package com.github.wolfshotz.wyrmroost.items;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.github.wolfshotz.wyrmroost.client.ClientEvents;
import com.github.wolfshotz.wyrmroost.entities.dragon.CoinDragonEntity;
import com.github.wolfshotz.wyrmroost.registry.WREntities;
import com.github.wolfshotz.wyrmroost.registry.WRItems;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.entries.EntryGroup;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetNbtFunction;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLLoader;

public class CoinDragonItem extends Item
{
    public static final String DATA_ENTITY = "CoinDragonData";
    public static final ResourceLocation VARIANT_OVERRIDE = Wyrmroost.rl("variant");

    public CoinDragonItem()
    {
        super(WRItems.builder().stacksTo(1));
        if (FMLLoader.getDist() == Dist.CLIENT) {
            ClientEvents.CALLBACKS.add(() -> {
                ItemProperties.register(this, VARIANT_OVERRIDE, (s, w, p, seed) -> {
                    if (!s.hasTag() || !s.getTag().contains("dragon_tag")) return 0;
                    return s.getTag().getCompound("dragon_tag").getInt(CoinDragonEntity.DATA_VARIANT);
                });
            });
        }
    }

    @Override
    @SuppressWarnings("ConstantConditions")
    public InteractionResult useOn(UseOnContext context)
    {
        Level world = context.getLevel();
        CoinDragonEntity entity = (CoinDragonEntity) WREntities.COIN_DRAGON.get().create(context.getLevel());
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();

        boolean hasDragonTag = stack.hasTag() && stack.getTag().contains("dragon_tag");
        if (!hasDragonTag) {
            // use world.getRandom() - entity.random needs the AT to work reliably
            entity.setVariant(world.getRandom().nextInt(5));
        }

        if (!world.isClientSide() && hasDragonTag) {
            CompoundTag tag = stack.getTag().getCompound("dragon_tag");
            entity.readAdditionalSaveData(tag);
            if (stack.hasCustomHoverName()) entity.setCustomName(stack.getDisplayName()); // set entity name from stack name
        }

        entity.setPos(pos.getCenter());
        if (!world.noCollision(entity)) {
            if (world.isClientSide()) player.sendSystemMessage(Component.translatable("item.wyrmroost.soul_crystal.fail").withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }

        if (!player.isCreative() || hasDragonTag)
            player.setItemInHand(context.getHand(), ItemStack.EMPTY);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.setYRot(entity.yHeadRot = player.yHeadRot + 180);
        world.addFreshEntity(entity);
        return InteractionResult.SUCCESS;
    }

    public static LootPoolEntryContainer.Builder<?> getLootEntry() { //idk how to fix this in prettier manner
        return EntryGroup.list(
                LootItem.lootTableItem(WRItems.COIN_DRAGON.get()).apply(SetNbtFunction.setTag(dragonTagWithVariant(0))),
                LootItem.lootTableItem(WRItems.COIN_DRAGON.get()).apply(SetNbtFunction.setTag(dragonTagWithVariant(1))),
                LootItem.lootTableItem(WRItems.COIN_DRAGON.get()).apply(SetNbtFunction.setTag(dragonTagWithVariant(2))),
                LootItem.lootTableItem(WRItems.COIN_DRAGON.get()).apply(SetNbtFunction.setTag(dragonTagWithVariant(3))),
                LootItem.lootTableItem(WRItems.COIN_DRAGON.get()).apply(SetNbtFunction.setTag(dragonTagWithVariant(4)))
        );
    }

    private static CompoundTag dragonTagWithVariant(int variant) {
        CompoundTag stackTag = new CompoundTag();
        stackTag.put("dragon_tag", Util.make(new CompoundTag(), tag -> tag.putInt(CoinDragonEntity.DATA_VARIANT, variant)));
        return stackTag;
    }
}
