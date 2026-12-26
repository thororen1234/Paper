package io.papermc.paper.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.inventory.EquipmentSlot;
//? if >= 1.20.4 {
import org.jetbrains.annotations.ApiStatus;
//?}
import org.jetbrains.annotations.NotNull;

public class PlayerArmSwingEvent extends PlayerAnimationEvent {

    private final EquipmentSlot equipmentSlot;

    //? if >= 1.20.4 {
    @ApiStatus.Internal
    //?}
    public PlayerArmSwingEvent(@NotNull Player player, @NotNull EquipmentSlot equipmentSlot) {
        //? if >= 1.19.4 {
        super(player, equipmentSlot == EquipmentSlot.HAND ? PlayerAnimationType.ARM_SWING : PlayerAnimationType.OFF_ARM_SWING);
        //?} else {
        /*super(player, PlayerAnimationType.ARM_SWING);
        *///?}
        this.equipmentSlot = equipmentSlot;
    }

    /**
     * Returns the hand of the arm swing.
     *
     * @return the hand
     */
    @NotNull
    public EquipmentSlot getHand() {
        return this.equipmentSlot;
    }
}
