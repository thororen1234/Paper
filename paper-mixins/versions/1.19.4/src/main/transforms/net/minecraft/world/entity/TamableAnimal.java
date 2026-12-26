package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TamableAnimal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after TamableAnimal/readAdditionalSaveData(CompoundTag)/call getBoolean", "tail TamableAnimal/readAdditionalSaveData(CompoundTag)", """
                this.setInSittingPose(this.orderedToSit, false); // Paper - Don't fire event
        """);
        source.insert("head TamableAnimal/setInSittingPose(boolean)", """
            // Paper start
                this.setInSittingPose(inSittingPose, true);
            }
            public void setInSittingPose(boolean inSittingPose, boolean callEvent) {
            // Paper end
                if (callEvent && !new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), inSittingPose).callEvent()) return; // Paper start - call EntityToggleSitEvent
        """);
        source.replace("after TamableAnimal/die(DamageSource)/instance_of", "after TamableAnimal/die(DamageSource)/call getDeathMessage", """
                    // Paper start - TameableDeathMessageEvent
                    io.papermc.paper.event.entity.TameableDeathMessageEvent event = new io.papermc.paper.event.entity.TameableDeathMessageEvent((org.bukkit.entity.Tameable) getBukkitEntity(), io.papermc.paper.adventure.PaperAdventure.asAdventure(this.getCombatTracker().getDeathMessage()));
                    if (event.callEvent()) {
                        this.getOwner().sendSystemMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.deathMessage()));
                    }
                    // Paper end - TameableDeathMessageEvent
        """);
    }
}
