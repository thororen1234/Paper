package org.bukkit.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a player animation event
 * <br>Use {@link io.papermc.paper.event.player.PlayerArmSwingEvent} for determining which arm was swung.
 */
public class PlayerAnimationEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList handlers = new HandlerList();
    private final PlayerAnimationType animationType;
    private boolean isCancelled = false;

    //? if >= 1.19.4 {
    @Deprecated
    //?} else {
    /*/^*
     * Construct a new PlayerAnimation event
     *
     * @param player The player instance
     ^/
    @Deprecated // Paper
    *///?}
    public PlayerAnimationEvent(@NotNull final Player player) {
        //? if >= 1.19.4 {
        this(player, PlayerAnimationType.ARM_SWING);
        //?} else {
        /*super(player);

        // Only supported animation type for now:
        animationType = PlayerAnimationType.ARM_SWING;
        *///?}
    }
    //? if >= 1.19.4 {
    /**
     * Construct a new PlayerAnimation event
     *
     * @param player The player instance
     * @param playerAnimationType The animation type
     */
    public PlayerAnimationEvent(@NotNull final Player player, @NotNull final PlayerAnimationType playerAnimationType) {
    //?} else {
    /*// Paper start
    public PlayerAnimationEvent(@NotNull final Player player, @NotNull PlayerAnimationType animationType) {
    *///?}
        super(player);
        //? if >= 1.19.4 {
        animationType = playerAnimationType;
        //?} else {
        /*this.animationType = animationType;
        *///?}
    }
    //? if < 1.19.4 {
    /*// Paper end
    *///?}

    /**
     * Get the type of this animation event
     *
     * @return the animation type
     */
    @NotNull
    public PlayerAnimationType getAnimationType() {
        return animationType;
    }

    @Override
    public boolean isCancelled() {
        return this.isCancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.isCancelled = cancel;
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
