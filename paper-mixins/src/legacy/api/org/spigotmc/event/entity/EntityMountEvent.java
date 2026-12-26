package org.spigotmc.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
//? if >= 1.13.2 {
import org.jetbrains.annotations.NotNull;
//?}

/**
 * Called when an entity attempts to ride another entity.
 *
 */
public class EntityMountEvent extends EntityEvent implements Cancellable
{

    private static final HandlerList handlers = new HandlerList();
    private boolean cancelled;
    private final Entity mount;

    //? if >= 1.13.2 {
    public EntityMountEvent(@NotNull Entity what, @NotNull Entity mount)
    //?} else {
    /*public EntityMountEvent(Entity what, Entity mount)
    *///?}
    {
        super( what );
        this.mount = mount;
    }

    //? if >= 1.13.2 {
    @NotNull
    //?}
    public Entity getMount()
    {
        return mount;
    }

    @Override
    public boolean isCancelled()
    {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel)
    {
        this.cancelled = cancel;
    }

    //? if >= 1.13.2 {
    @NotNull
    //?}
    @Override
    public HandlerList getHandlers()
    {
        return handlers;
    }

    //? if >= 1.13.2 {
    @NotNull
    //?}
    public static HandlerList getHandlerList()
    {
        return handlers;
    }
}
