package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TamableAnimal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TamableAnimal/readAdditionalSaveData(CompoundTag)/call setInSittingPose", "tail TamableAnimal/readAdditionalSaveData(CompoundTag)", """
                this.setInSittingPose(this.orderedToSit, false); // Paper - Add EntityToggleSitEvent
        """);
        source.replace("before TamableAnimal/handleLeashAtDistance(Entity, float)/greater_than", "after TamableAnimal/handleLeashAtDistance(Entity, float)/call dropLeash", """
                    if (distance > (float) this.level().paperConfig().misc.maxLeashDistance.or(Leashable.LEASH_TOO_FAR_DIST)) { // Paper - Configurable max leash distance
                        // Paper start - Expand EntityUnleashEvent
                        org.bukkit.event.entity.EntityUnleashEvent event = new org.bukkit.event.entity.EntityUnleashEvent(this.getBukkitEntity(), org.bukkit.event.entity.EntityUnleashEvent.UnleashReason.DISTANCE, true);
                        if (!event.callEvent()) return false;
                        if (event.isDropLeash()) {
                            this.dropLeash();
                        } else {
                            this.removeLeash();
                        }
                        // Paper end - Expand EntityUnleashEvent
        """);
        source.insert("head TamableAnimal/setInSittingPose(boolean)", """
                // Paper start - Add EntityToggleSitEvent
                this.setInSittingPose(sitting, true);
            }
            public void setInSittingPose(boolean sitting, boolean callEvent) {
                if (callEvent && !new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), sitting).callEvent()) return;
                // Paper end - Add EntityToggleSitEvent
        """);
        source.replace("TamableAnimal/die(DamageSource)/use serverPlayer", """
                    // Paper start - Add TameableDeathMessageEvent
                    io.papermc.paper.event.entity.TameableDeathMessageEvent event = new io.papermc.paper.event.entity.TameableDeathMessageEvent((org.bukkit.entity.Tameable) getBukkitEntity(), io.papermc.paper.adventure.PaperAdventure.asAdventure(this.getCombatTracker().getDeathMessage()));
                    if (event.callEvent()) {
                        serverPlayer.sendSystemMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.deathMessage()));
                    }
                    // Paper end - Add TameableDeathMessageEvent
        """);
        source.replace("TamableAnimal/maybeTeleportTo(int, int, int)/plus", """
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityTeleportEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTeleportEvent(this, x + 0.5, y, z + 0.5);
                    if (event.isCancelled() || event.getTo() == null) { // Paper - prevent NP on null event to location
                        return false;
                    }
                    org.bukkit.Location to = event.getTo();
                    this.moveTo(to.getX(), to.getY(), to.getZ(), to.getYaw(), to.getPitch());
                    // CraftBukkit end
        """);
    }
}
