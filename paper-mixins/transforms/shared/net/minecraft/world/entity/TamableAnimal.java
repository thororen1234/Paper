package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TamableAnimal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TamableAnimal/readAdditionalSaveData(ValueInput)/call setInSittingPose", """
                this.setInSittingPose(this.orderedToSit, false); // Paper - Add EntityToggleSitEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("TamableAnimal/feed(Player, InteractionHand, ItemStack, float, float)/call heal", """
                    this.heal(foodProperties != null ? healingFactor * foodProperties.nutrition() : defaultHeal, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper - Add missing regain reason
            """);
        } else {
            source.replace("TamableAnimal/feed(Player, InteractionHand, ItemStack, float, float)/call nutrition", """
                    this.healNaturally(foodProperties != null ? healingFactor * foodProperties.nutrition() : defaultHeal, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper - Add missing regain reason
            """);
        }
        source.insert("before TamableAnimal/setInSittingPose(boolean)/call get", """
                // Paper start - Add EntityToggleSitEvent
                this.setInSittingPose(value, true);
            }

            public void setInSittingPose(boolean value, boolean callEvent) {
                if (callEvent && !new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), value).callEvent()) return;
                // Paper end - Add EntityToggleSitEvent
        """);
        source.replace("TamableAnimal/die(DamageSource)/call getDeathMessage", """
                    // Paper start - Add TameableDeathMessageEvent
                    io.papermc.paper.event.entity.TameableDeathMessageEvent event = new io.papermc.paper.event.entity.TameableDeathMessageEvent((org.bukkit.entity.Tameable) getBukkitEntity(), io.papermc.paper.adventure.PaperAdventure.asAdventure(this.getCombatTracker().getDeathMessage()));
                    if (event.callEvent()) {
                        serverPlayer.sendSystemMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.deathMessage()));
                    }
                    // Paper end - Add TameableDeathMessageEvent
        """);
        source.replace("TamableAnimal/maybeTeleportTo(int, int, int)/call snapTo", """
                // CraftBukkit start
                org.bukkit.event.entity.EntityTeleportEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTeleportEvent(this, x + 0.5, y, z + 0.5);
                if (event.isCancelled() || event.getTo() == null) {
                    return false;
                }
                org.bukkit.Location to = event.getTo();
                this.snapTo(to.getX(), to.getY(), to.getZ(), to.getYaw(), to.getPitch());
                // CraftBukkit end
        """);
    }
}
