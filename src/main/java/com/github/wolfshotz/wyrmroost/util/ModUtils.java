package com.github.wolfshotz.wyrmroost.util;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.google.common.collect.ImmutableSet;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ChestLidController;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.DeferredRegister;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.Set;

/**
 * Created by WolfShotz 7/9/19 - 00:31
 */
public final class ModUtils
{
    private ModUtils() {} // NU CONSTRUCTOR

    public static final boolean DECK_THE_HALLS;

    static
    {
        Calendar calendar = Calendar.getInstance();
        DECK_THE_HALLS = calendar.get(Calendar.MONTH) == Calendar.DECEMBER && calendar.get(Calendar.DAY_OF_MONTH) >= 19;
    }

    /**
     * @param registry the DeferredRegistry instance holding the objects
     * @param <T>      the type of registry
     * @return An Immutable Set that contains all entries of the provided DeferredRegister
     */
    public static <T> Set<T> getRegistryEntries(DeferredRegister<T> registry)
    {
        ImmutableSet.Builder<T> entries = ImmutableSet.builder();
        registry.getEntries().forEach(o -> entries.add(o.get()));
        return entries.build();
    }

    /**
     * Checks both hands of the passed player for an item that is instance of itemClass.
     * If one hand has one, return that ItemStack, else return the main hands stack.
     *
     * @param player the player
     * @param item   the item were trying to get
     * @return An ItemStack if it conatains the specified item, null otherwise
     */
    @Nullable
    public static ItemStack getHeldStack(Player player, Item item)
    {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        return item == main.getItem()? main : item == off.getItem()? off : null;
    }

    /**
     * Get an entity type by a string "key"
     */
    @Nullable
    @SuppressWarnings("unchecked")
    public static <T extends Entity> EntityType<T> getEntityTypeByKey(@Nonnull String key)
    {
        return (EntityType<T>) EntityType.byString(key).orElse(null);
    }

    /**
     * Play a sound on the local client.
     *
     * @param world  :thinking:
     * @param pos    the pos to play it at (I haven't seen this change anything tho...)
     * @param sound  again, :thinking:
     * @param volume so help me god
     * @param pitch  the pitch of the sound. lower values = sulfur hexafloride, higher values = dying chipmunk
     */
    public static void playLocalSound(Level world, BlockPos pos, SoundEvent sound, float volume, float pitch)
    {
        world.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), sound, SoundSource.NEUTRAL, volume, pitch, false);
    }

    /**
     * Get all (approximate) {@link BlockPos}'s in an {@link net.minecraft.world.phys.AABB}
     * <p>
     * Iterable Version - for statements ftw
     *
     * @param aabb please tell me your not asking what this is for
     */
    public static Iterable<BlockPos> getBlockPosesInAABB(AABB aabb)
    {
        return BlockPos.betweenClosed(
                Mth.floor(aabb.minX),
                Mth.floor(aabb.minY),
                Mth.floor(aabb.minZ),
                Mth.ceil(aabb.maxX),
                Mth.ceil(aabb.maxY),
                Mth.ceil(aabb.maxZ));
    }

    @SafeVarargs
    public static <T> boolean equalsAny(T comparator, T... comparing)
    {
        for (T t : comparing) if (comparator.equals(t)) return true;
        return false;
    }

    // Reflective handles for ServerGamePacketListenerImpl's floating-kick flags.
    private static Field clientVehicleIsFloatingField;
    private static Field clientIsFloatingField;
    private static boolean floatingReflectionFailed = false;

    private static Field resolveFloatingField(String name)
    {
        try
        {
            Field field = ServerGamePacketListenerImpl.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            floatingReflectionFailed = true;
            Wyrmroost.LOG.warn("Couldn't get access to ServerGamePacketListenerImpl#{} via reflection; " +
                    "players riding/gliding on our dragons may occasionally get kicked for 'floating' in some modpacks.", name, e);
            return null;
        }
    }

    /**
     * Resets the "is this player's vehicle floating" anti-cheat flag, so riding a flying dragon
     * doesn't eventually trigger a floating-kick.
     */
    public static void resetClientVehicleIsFloating(ServerPlayer player)
    {
        if (floatingReflectionFailed) return;
        if (clientVehicleIsFloatingField == null) clientVehicleIsFloatingField = resolveFloatingField("clientVehicleIsFloating");
        if (clientVehicleIsFloatingField == null) return;
        try
        {
            clientVehicleIsFloatingField.setBoolean(player.connection, false);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            floatingReflectionFailed = true;
            Wyrmroost.LOG.warn("Couldn't reset ServerGamePacketListenerImpl#clientVehicleIsFloating via reflection.", e);
        }
    }

    /**
     * Resets the "is this player floating" anti-cheat flag, so gliding doesn't eventually
     * trigger a floating-kick.
     */
    public static void resetClientIsFloating(ServerPlayer player)
    {
        if (floatingReflectionFailed) return;
        if (clientIsFloatingField == null) clientIsFloatingField = resolveFloatingField("clientIsFloating");
        if (clientIsFloatingField == null) return;
        try
        {
            clientIsFloatingField.setBoolean(player.connection, false);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            floatingReflectionFailed = true;
            Wyrmroost.LOG.warn("Couldn't reset ServerGamePacketListenerImpl#clientIsFloating via reflection.", e);
        }
    }

    // Reflective handle for LivingEntity#jumping.
    private static Field jumpingField;
    private static boolean jumpingReflectionFailed = false;

    public static boolean isJumping(net.minecraft.world.entity.LivingEntity entity)
    {
        if (jumpingReflectionFailed) return false;
        if (jumpingField == null)
        {
            try
            {
                jumpingField = net.minecraft.world.entity.LivingEntity.class.getDeclaredField("jumping");
                jumpingField.setAccessible(true);
            }
            catch (ReflectiveOperationException | RuntimeException e)
            {
                jumpingReflectionFailed = true;
                Wyrmroost.LOG.warn("Couldn't get access to LivingEntity#jumping via reflection; " +
                        "dragon flight take-off and glider gliding may not respond to jump input in some modpacks.", e);
                return false;
            }
        }
        try
        {
            return jumpingField.getBoolean(entity);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            jumpingReflectionFailed = true;
            Wyrmroost.LOG.warn("Couldn't read LivingEntity#jumping via reflection.", e);
            return false;
        }
    }

    // Reflective handle for Camera#move(double, double, double).
    private static Method cameraMoveMethod;
    private static boolean cameraMoveReflectionFailed = false;

    public static void moveCamera(Camera camera, double dx, double dy, double dz)
    {
        if (cameraMoveReflectionFailed) return;
        if (cameraMoveMethod == null)
        {
            try
            {
                cameraMoveMethod = Camera.class.getDeclaredMethod("move", double.class, double.class, double.class);
                cameraMoveMethod.setAccessible(true);
            }
            catch (ReflectiveOperationException | RuntimeException e)
            {
                cameraMoveReflectionFailed = true;
                Wyrmroost.LOG.warn("Couldn't get access to Camera#move via reflection; " +
                        "the over-the-shoulder ride camera offset won't apply in some modpacks.", e);
                return;
            }
        }
        try
        {
            cameraMoveMethod.invoke(camera, dx, dy, dz);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            cameraMoveReflectionFailed = true;
            Wyrmroost.LOG.warn("Couldn't invoke Camera#move via reflection.", e);
        }
    }

    // Reflective handle for LivingEntity#addEatEffect(ItemStack, Level, LivingEntity).
    private static Method addEatEffectMethod;
    private static boolean addEatEffectReflectionFailed = false;

    public static void addEatEffect(LivingEntity self, ItemStack stack, Level level, LivingEntity eater)
    {
        if (addEatEffectReflectionFailed) return;
        if (addEatEffectMethod == null)
        {
            try
            {
                addEatEffectMethod = LivingEntity.class.getDeclaredMethod("addEatEffect", ItemStack.class, Level.class, LivingEntity.class);
                addEatEffectMethod.setAccessible(true);
            }
            catch (ReflectiveOperationException | RuntimeException e)
            {
                addEatEffectReflectionFailed = true;
                Wyrmroost.LOG.warn("Couldn't get access to LivingEntity#addEatEffect via reflection; " +
                        "eating won't trigger vanilla food effects (e.g. poison from rotten flesh) in some modpacks.", e);
                return;
            }
        }
        try
        {
            addEatEffectMethod.invoke(self, stack, level, eater);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            addEatEffectReflectionFailed = true;
            Wyrmroost.LOG.warn("Couldn't invoke LivingEntity#addEatEffect via reflection.", e);
        }
    }

    // Reflective handles for ChestBlockEntity's lid/opener-count bookkeeping.
    private static Field chestLidControllerField;
    private static Field chestOpenersCounterField;
    private static Field containerOpenCountField;
    private static Method chestPlaySoundMethod;
    private static boolean chestReflectionFailed = false;

    @Nullable
    public static ChestLidController getChestLidController(ChestBlockEntity chest)
    {
        if (chestReflectionFailed) return null;
        try
        {
            if (chestLidControllerField == null)
            {
                chestLidControllerField = ChestBlockEntity.class.getDeclaredField("chestLidController");
                chestLidControllerField.setAccessible(true);
            }
            return (ChestLidController) chestLidControllerField.get(chest);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            chestReflectionFailed = true;
            Wyrmroost.LOG.warn("Couldn't get access to ChestBlockEntity#chestLidController via reflection; " +
                    "chests won't visually open for the roost stalker in some modpacks.", e);
            return null;
        }
    }

    @Nullable
    public static ContainerOpenersCounter getChestOpenersCounter(ChestBlockEntity chest)
    {
        if (chestReflectionFailed) return null;
        try
        {
            if (chestOpenersCounterField == null)
            {
                chestOpenersCounterField = ChestBlockEntity.class.getDeclaredField("openersCounter");
                chestOpenersCounterField.setAccessible(true);
            }
            return (ContainerOpenersCounter) chestOpenersCounterField.get(chest);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            chestReflectionFailed = true;
            Wyrmroost.LOG.warn("Couldn't get access to ChestBlockEntity#openersCounter via reflection.", e);
            return null;
        }
    }

    /** Reads then increments/decrements ContainerOpenersCounter#openCount by {@code delta}, returning the value before the change, or -1 on failure. */
    public static int adjustChestOpenCount(ContainerOpenersCounter counter, int delta)
    {
        if (chestReflectionFailed || counter == null) return -1;
        try
        {
            if (containerOpenCountField == null)
            {
                containerOpenCountField = ContainerOpenersCounter.class.getDeclaredField("openCount");
                containerOpenCountField.setAccessible(true);
            }
            int before = containerOpenCountField.getInt(counter);
            containerOpenCountField.setInt(counter, before + delta);
            return before;
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            chestReflectionFailed = true;
            Wyrmroost.LOG.warn("Couldn't adjust ContainerOpenersCounter#openCount via reflection.", e);
            return -1;
        }
    }

    public static void playChestSound(Level level, BlockPos pos, BlockState state, SoundEvent sound)
    {
        if (chestReflectionFailed) return;
        try
        {
            if (chestPlaySoundMethod == null)
            {
                chestPlaySoundMethod = ChestBlockEntity.class.getDeclaredMethod("playSound", Level.class, BlockPos.class, BlockState.class, SoundEvent.class);
                chestPlaySoundMethod.setAccessible(true);
            }
            chestPlaySoundMethod.invoke(null, level, pos, state, sound);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            chestReflectionFailed = true;
            Wyrmroost.LOG.warn("Couldn't invoke ChestBlockEntity#playSound via reflection.", e);
        }
    }
}
