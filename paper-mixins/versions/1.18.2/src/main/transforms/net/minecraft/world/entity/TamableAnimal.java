package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TamableAnimal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after TamableAnimal/die(DamageSource)/instance_of", "after TamableAnimal/die(DamageSource)/call sendMessage", """
                    // Paper start - TameableDeathMessageEvent
                    io.papermc.paper.event.entity.TameableDeathMessageEvent event = new io.papermc.paper.event.entity.TameableDeathMessageEvent((org.bukkit.entity.Tameable) getBukkitEntity(), io.papermc.paper.adventure.PaperAdventure.asAdventure(this.getCombatTracker().getDeathMessage()));
                    if (event.callEvent()) {
                        this.getOwner().sendMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.deathMessage()), Util.NIL_UUID);
                    } // Paper end - TameableDeathMessageEvent
        """);
    }
}
