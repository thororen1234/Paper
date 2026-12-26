package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ThrownEgg/onHit(HitResult)/access isClientSide", "before ThrownEgg/onHit(HitResult)/i", """
                    // CraftBukkit start
                    boolean hatching = this.random.nextInt(8) == 0;
                    if (true) {
                    // CraftBukkit end
        """);
        source.insert("after ThrownEgg/onHit(HitResult)/if [3/5]", """
                        // CraftBukkit start
                        org.bukkit.entity.EntityType hatchingType = org.bukkit.entity.EntityType.CHICKEN;

                        net.minecraft.world.entity.Entity shooter = this.getOwner();
                        if (!hatching) {
                            i = 0;
                        }
                        if (shooter instanceof net.minecraft.server.level.ServerPlayer) {
                            org.bukkit.event.player.PlayerEggThrowEvent event = new org.bukkit.event.player.PlayerEggThrowEvent((org.bukkit.entity.Player) shooter.getBukkitEntity(), (org.bukkit.entity.Egg) this.getBukkitEntity(), hatching, (byte) i, hatchingType);
                            this.level().getCraftServer().getPluginManager().callEvent(event);

                            i = event.getNumHatches();
                            hatching = event.isHatching();
                            hatchingType = event.getHatchingType();
                            // If hatching is set to false, ensure child count is 0
                            if (!hatching) {
                                i = 0;
                            }
                        }
                        // CraftBukkit end
                        // Paper start - Add ThrownEggHatchEvent
                        com.destroystokyo.paper.event.entity.ThrownEggHatchEvent event = new com.destroystokyo.paper.event.entity.ThrownEggHatchEvent((org.bukkit.entity.Egg) getBukkitEntity(), hatching, (byte) i, hatchingType);
                        event.callEvent();
                        hatching = event.isHatching();
                        i = hatching ? event.getNumHatches() : 0; // If hatching is set to false, ensure child count is 0
                        hatchingType = event.getHatchingType();
                        // Paper end - Add ThrownEggHatchEvent
        """);
        source.replace("ThrownEgg/onHit(HitResult)/chicken", """
                            net.minecraft.world.entity.Entity chicken = this.level().getWorld().makeEntity(new org.bukkit.Location(this.level().getWorld(), this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F), hatchingType.getEntityClass()); // CraftBukkit
        """);
        source.replace("ThrownEgg/onHit(HitResult)/call setAge", """
                                // CraftBukkit start
                                if (chicken.getBukkitEntity() instanceof org.bukkit.entity.Ageable ageable) {
                                    ageable.setBaby();
                                }
                                // CraftBukkit end
        """);
        source.replace("ThrownEgg/onHit(HitResult)/call addFreshEntity", """
                                this.level().addFreshEntity(chicken, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EGG); // CraftBukkit
        """);
        source.replace("ThrownEgg/onHit(HitResult)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
