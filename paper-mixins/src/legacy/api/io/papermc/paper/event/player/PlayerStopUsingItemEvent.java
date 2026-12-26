package io.papermc.paper.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Called when the server detects a player stopping using an item.
 * Examples of this are letting go of the interact button when holding a bow, an edible item, or a spyglass.
 */
public class PlayerStopUsingItemEvent extends PlayerEvent {
    //? if >= 1.20.4 {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    //?} else {
    /*private static final HandlerList handlers = new HandlerList();
    *///?}
    @NotNull private final ItemStack item;
    private final int ticksHeldFor;

    public PlayerStopUsingItemEvent(@NotNull final Player player, @NotNull final ItemStack item, final int ticksHeldFor) {
        super(player);
        this.item = item;
        this.ticksHeldFor = ticksHeldFor;
    }

    /**
     * Gets the exact item the player is releasing
     *
     * @return ItemStack the exact item the player released
     */
    @NotNull
    public ItemStack getItem() {
        //? if >= 1.20.4 {
        return this.item;
        //?} else {
        /*return item;
        *///?}
    }

    /**
     * Gets the number of ticks the item was held for
     *
     * @return int the number of ticks the item was held for
     */
    public int getTicksHeldFor() {
        //? if >= 1.20.4 {
        return this.ticksHeldFor;
        //?} else {
        /*return ticksHeldFor;
        *///?}
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        //? if >= 1.20.4 {
        return HANDLER_LIST;
        //?} else {
        /*return handlers;
        *///?}
    }

    @NotNull
    public static HandlerList getHandlerList() {
        //? if >= 1.20.4 {
        return HANDLER_LIST;
        //?} else {
        /*return handlers;
        *///?}
    }
}
