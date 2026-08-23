package com.github.wolfshotz.wyrmroost;

import com.github.wolfshotz.wyrmroost.client.screen.DebugScreen;
import com.github.wolfshotz.wyrmroost.data.DataGatherer;
import com.github.wolfshotz.wyrmroost.entities.dragon.AbstractDragonEntity;
import com.github.wolfshotz.wyrmroost.items.CoinDragonItem;
import com.github.wolfshotz.wyrmroost.items.base.ArmorBase;
import com.github.wolfshotz.wyrmroost.registry.WREntities;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Reflection is shit and we shouldn't use it
 * - Some communist coding wyrmroost 2020
 * <p>
 * Manually add listeners
 */
@Mod.EventBusSubscriber(modid = com.github.wolfshotz.wyrmroost.Wyrmroost.MOD_ID)
public class CommonEvents
{
    public static final List<Runnable> CALLBACKS = new ArrayList<>();

    public static void load(IEventBus bus) {
        bus.addListener(CommonEvents::commonSetup);
        bus.addListener(WRConfig::configLoad);
        bus.addListener(DataGatherer::gather);
        bus.addListener(CommonEvents::entityAttributes);
    }

    // ====================
    //       Mod Bus
    // ====================

    public static void commonSetup(final FMLCommonSetupEvent event)
    {
        event.enqueueWork(() ->
        {
            CALLBACKS.forEach(Runnable::run);
            CALLBACKS.clear();
            registerSpawnPlacements();
        });
        //WRWorld.Features.init();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerSpawnPlacements()
    {
        WREntities.SPAWN_PREDICATES.forEach(pair ->
        {
            EntityType<?> type = EntityType.byString(pair.getFirst().toString()).orElseThrow();
            WREntities.SpawnEntry entry = pair.getSecond();
            SpawnPlacements.register((EntityType<Mob>) type, entry.type(), entry.heightmap(), entry.predicate());
        });
    }

    // =====================
    //      Forge Bus
    // =====================

    @SubscribeEvent
    public static void debugStick(PlayerInteractEvent.EntityInteract evt)
    {
        if (!WRConfig.debugMode) return;
        Player player = evt.getEntity();
        ItemStack stack = player.getItemInHand(evt.getHand());
        if (stack.getItem() != Items.STICK || !stack.getDisplayName().getString().equals("Debug Stick"))
            return;

        evt.setCanceled(true);
        evt.setCancellationResult(InteractionResult.SUCCESS);

        Entity entity = evt.getTarget();
        entity.refreshDimensions();

        if (!(entity instanceof AbstractDragonEntity)) return;
        AbstractDragonEntity dragon = (AbstractDragonEntity) entity;

        if (player.isShiftKeyDown()) dragon.tame(true, player);
        else
        {
            if (dragon.level().isClientSide()) DebugScreen.open(dragon);
            else Wyrmroost.LOG.info(dragon.getNavigation().getPath() == null? "null" : dragon.getNavigation().getPath().getTarget().toString());
        }
    }

    @SubscribeEvent
    public static void onChangeEquipment(LivingEquipmentChangeEvent evt)
    {
        ArmorBase initial;
        if (evt.getTo().getItem() instanceof ArmorBase) initial = (ArmorBase) evt.getTo().getItem();
        else if (evt.getFrom().getItem() instanceof ArmorBase) initial = (ArmorBase) evt.getFrom().getItem();
        else return;

        LivingEntity entity = evt.getEntity();
        initial.applyFullSetBonus(entity, ArmorBase.hasFullSet(entity));
    }

    @SubscribeEvent
    public static void loadLoot(LootTableLoadEvent evt) {
        if (evt.getName().equals(BuiltInLootTables.ABANDONED_MINESHAFT))
            evt.getTable().addPool(LootPool.lootPool()
                    .name("coin_dragon_inject")
                    .add(CoinDragonItem.getLootEntry())
                    .build());
    }

    // Applies WRConfig.spawnRateMultipliers to natural spawns. Worldgen spawn weight is inflated
    // 4x over original so this per-attempt cancel-probability has range in both directions.
    // Only applies to world-driven spawns (NATURAL / CHUNK_GENERATION); spawn eggs, breeding,
    // structures, and commands are unaffected.
    @SubscribeEvent
    public static void throttleSpawnRate(MobSpawnEvent.FinalizeSpawn evt)
    {
        if (evt.getSpawnType() != MobSpawnType.NATURAL && evt.getSpawnType() != MobSpawnType.CHUNK_GENERATION) return;

        Mob entity = evt.getEntity();
        if (!(entity instanceof AbstractDragonEntity)) return;

        double multiplier = WRConfig.getSpawnRateMultiplier(entity.getType());
        if (multiplier >= 1.0) return;
        if (multiplier <= 0.0 || entity.getRandom().nextDouble() >= multiplier) evt.setSpawnCancelled(true);
    }

    public static void entityAttributes(EntityAttributeCreationEvent event) {
        WREntities.ATTRIBUTES.forEach(pair -> event.put((EntityType<? extends LivingEntity>) EntityType.byString(pair.getFirst().toString()).orElseThrow(), pair.getSecond().get().build()));
    }

}
