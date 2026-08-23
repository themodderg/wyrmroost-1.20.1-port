package com.github.wolfshotz.wyrmroost.entities.projectile.arrow;

import com.github.wolfshotz.wyrmroost.items.arrow.GeodeTippedArrowItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;

public abstract class GeodeTippedArrowEntity extends AbstractArrow implements IEntityAdditionalSpawnData {
    private ItemStack pickupItem = ItemStack.EMPTY;

    public GeodeTippedArrowEntity(EntityType<? extends AbstractArrow> type, Level worldIn) {
        super(type, worldIn);
    }

    public GeodeTippedArrowEntity(EntityType<? extends AbstractArrow> entityType, double x, double y, double z, Level level, ItemStack pickupStack) {
        super(entityType, x, y, z, level);
        this.pickupItem = pickupStack;
    }

    public GeodeTippedArrowEntity(EntityType<? extends AbstractArrow> entityType, LivingEntity shooter, Level level, ItemStack pickupStack) {
        super(entityType, shooter, level);
        this.pickupItem = pickupStack;
    }

    public abstract GeodeTippedArrowItem getItem();

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getAddEntityPacket()
    {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }

    public void writeSpawnData(FriendlyByteBuf buf) {
        Entity shooter = getOwner();
        buf.writeInt(shooter == null? 0 : shooter.getId());
        buf.writeVarInt(Item.getId(getItem()));
    }

    @Override
    public void readSpawnData(FriendlyByteBuf registryFriendlyByteBuf) {

    }

    @Override
    protected ItemStack getPickupItem() {
        return pickupItem.isEmpty() ? new ItemStack(getItem()) : pickupItem.copy();
    }
}
