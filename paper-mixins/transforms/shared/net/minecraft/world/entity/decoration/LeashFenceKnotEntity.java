package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LeashFenceKnotEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LeashFenceKnotEntity/interact(Player, InteractionHand, Vec3)/call canHaveALeashAttachedTo [1/2]", """
                    if (leashable.canHaveALeashAttachedTo(this) && org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerLeashEntityEvent(leashable, this, player, hand)) { // Paper - leash event
        """);
        source.replace("LeashFenceKnotEntity/interact(Player, InteractionHand, Vec3)/call canHaveALeashAttachedTo [2/2]", """
                        if (mob.canHaveALeashAttachedTo(player) && org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerLeashEntityEvent(mob, player, player, hand)) { // Paper - leash event
        """);
        source.replace("LeashFenceKnotEntity/notifyLeasheeRemoved(Leashable)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
