package io.papermc.paper.event.entity;

import io.papermc.paper.event.block.CompostItemEvent;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.inventory.ItemStack;
//? if >= 1.20.4 {
import org.jetbrains.annotations.ApiStatus;
//?}
import org.jetbrains.annotations.NotNull;

/**
 * Called when an item is about to be composted by an entity.
 */
public class EntityCompostItemEvent extends CompostItemEvent implements Cancellable {

    //? if >= 1.20.4 {
    private final Entity entity;
    //?} else {
    /*private final Entity who;
    *///?}
    private boolean cancelled;

    //? if >= 1.20.4 {
    @ApiStatus.Internal
    public EntityCompostItemEvent(@NotNull Entity entity, @NotNull Block composter, @NotNull ItemStack item, boolean willRaiseLevel) {
    //?} else {
    /*public EntityCompostItemEvent(@NotNull Entity who, @NotNull Block composter, @NotNull ItemStack item, boolean willRaiseLevel) {
    *///?}
        super(composter, item, willRaiseLevel);
        //? if >= 1.20.4 {
        this.entity = entity;
        //?} else {
        /*this.who = who;
        *///?}
    }

    /**
     * Gets the entity that interacted with the composter.
     *
     * @return the entity that composted an item.
     */
    @NotNull
    public Entity getEntity() {
        //? if >= 1.20.4 {
        return this.entity;
        //?} else {
        /*return this.who;
        *///?}
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

}
