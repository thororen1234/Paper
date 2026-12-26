package org.spigotmc.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
//? if >= 1.20.4 {
import org.jetbrains.annotations.ApiStatus;
//?}
import org.jetbrains.annotations.NotNull;

//? if >= 1.20.4 {
/**
 * Called when an entity attempts to ride another entity.
 *
 * @deprecated replaced by {@link org.bukkit.event.entity.EntityMountEvent}.
 * This event will never be called directly and instead will be dynamically
 * replaced by {@link org.bukkit.event.entity.EntityMountEvent}.
 */
@Deprecated
@ApiStatus.ScheduledForRemoval
//?} else {
/*/^*
 * Called when an entity attempts to ride another entity.
 ^/
*///?}
public class EntityMountEvent extends EntityEvent implements Cancellable {

    private static final HandlerList handlers = new HandlerList();
    private boolean cancelled;
    private final Entity mount;

    public EntityMountEvent(@NotNull Entity what, @NotNull Entity mount) {
        super(what);
        this.mount = mount;
    }

    @NotNull
    public Entity getMount() {
        return mount;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return handlers;
    }
}
