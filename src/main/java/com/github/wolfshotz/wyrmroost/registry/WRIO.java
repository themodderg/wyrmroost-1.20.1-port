package com.github.wolfshotz.wyrmroost.registry;

import com.github.wolfshotz.wyrmroost.Wyrmroost;
import com.github.wolfshotz.wyrmroost.client.ClientEvents;
import com.github.wolfshotz.wyrmroost.containers.DragonInvContainer;
import com.github.wolfshotz.wyrmroost.entities.dragon.AbstractDragonEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class WRIO
{
    public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, Wyrmroost.MOD_ID);

    public static final RegistryObject<MenuType<DragonInvContainer>> DRAGON_INVENTORY = REGISTRY.register("dragon_inventory", () -> getDragonInvContainer());

    private static MenuType<DragonInvContainer> getDragonInvContainer()
    {
        return IForgeMenuType.create(((windowId, inv, data) ->
        {
            Entity entity = ClientEvents.getLevel().getEntity(data.readInt());
            // entity can be null (open-menu packet raced ahead of the dragon's own spawn packet)
            // or, in principle, not a dragon at all - never trust a network-supplied entity ID blindly.
            if (!(entity instanceof AbstractDragonEntity dragon))
            {
                Wyrmroost.LOG.warn("Tried to open a dragon inventory for an entity that isn't a loaded dragon (id lookup failed or raced spawn packet)");
                return null;
            }
            return new DragonInvContainer(dragon.getInvHandler(), inv, windowId);
        }));
    }
}
