package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Shulker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Shulker/stopRiding()/primitive_type", "after Shulker/stopRiding()/call stopRiding", """
            // Paper start - Force entity dismount during teleportation
            public void stopRiding(boolean suppressCancellation) {
                super.stopRiding(suppressCancellation);
                // Paper end - Force entity dismount during teleportation
        """);
        source.insert("before Shulker/teleportSomewhere()/call unRide", """
                                // CraftBukkit start
                                org.bukkit.event.entity.EntityTeleportEvent teleportEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTeleportEvent(this, target.getX(), target.getY(), target.getZ());
                                if (teleportEvent.isCancelled() || teleportEvent.getTo() == null) { // Paper
                                    return false;
                                } else {
                                    target = org.bukkit.craftbukkit.util.CraftLocation.toBlockPos(teleportEvent.getTo());
                                }
                                // CraftBukkit end
        """);
        source.replace("Shulker/hitByShulkerBullet()/call addFreshEntity", """
                            // Paper start - Call ShulkerDuplicateEvent
                            if (!new io.papermc.paper.event.entity.ShulkerDuplicateEvent((org.bukkit.entity.Shulker) baby.getBukkitEntity(), (org.bukkit.entity.Shulker) this.getBukkitEntity()).callEvent()) {
                                return;
                            }
                            // Paper end - Call ShulkerDuplicateEvent
                            this.level().addFreshEntity(baby, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - the mysteries of life
        """);
    }
}
