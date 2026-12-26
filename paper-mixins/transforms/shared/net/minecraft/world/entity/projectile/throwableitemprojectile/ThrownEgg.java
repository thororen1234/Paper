package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.throwableitemprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrownEgg/onHit(HitResult)/call nextInt [1/2]", """
                    // CraftBukkit start
                    boolean hatching = this.random.nextInt(8) == 0;
                    if (true) {
                        // CraftBukkit end
        """);
        source.insert("after ThrownEgg/onHit(HitResult)/if [3/5]", """
                        // CraftBukkit start
                        if (!hatching) {
                            count = 0;
                        }

                        net.minecraft.world.entity.Entity shooter = this.getOwner();
                        org.bukkit.entity.EntityType hatchingType = org.bukkit.entity.EntityType.CHICKEN;
                        if (shooter instanceof net.minecraft.server.level.ServerPlayer) {
                            org.bukkit.event.player.PlayerEggThrowEvent event = new org.bukkit.event.player.PlayerEggThrowEvent((org.bukkit.entity.Player) shooter.getBukkitEntity(), (org.bukkit.entity.Egg) this.getBukkitEntity(), hatching, (byte) count, hatchingType);
                            event.callEvent();

                            hatching = event.isHatching();
                            count = hatching ? event.getNumHatches() : 0; // If hatching is set to false, ensure child count is 0
                            hatchingType = event.getHatchingType();
                        }
                        // CraftBukkit end
                        // Paper start - Add ThrownEggHatchEvent
                        com.destroystokyo.paper.event.entity.ThrownEggHatchEvent event = new com.destroystokyo.paper.event.entity.ThrownEggHatchEvent((org.bukkit.entity.Egg) getBukkitEntity(), hatching, (byte) count, hatchingType);
                        event.callEvent();
                        hatching = event.isHatching();
                        count = hatching ? event.getNumHatches() : 0; // If hatching is set to false, ensure child count is 0
                        hatchingType = event.getHatchingType();
                        EntityType<?> newEntityType = org.bukkit.craftbukkit.entity.CraftEntityType.bukkitToMinecraft(hatchingType);
                        // Paper end - Add ThrownEggHatchEvent
        """);
        source.replace("ThrownEgg/onHit(HitResult)/call create", """
                            net.minecraft.world.entity.Entity chicken = newEntityType.create(this.level(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED); // CraftBukkit
        """);
        source.replace("ThrownEgg/onHit(HitResult)/call setAge", """
                                // CraftBukkit start
                                if (chicken.getBukkitEntity() instanceof org.bukkit.entity.Ageable ageable) {
                                    ageable.setBaby();
                                }
                                // CraftBukkit end
        """);
        source.replace("ThrownEgg/onHit(HitResult)/call get", """
                                // CraftBukkit start
                                if (chicken instanceof Chicken realChicken) {
                                    Optional.ofNullable(this.getItem().get(DataComponents.CHICKEN_VARIANT)).ifPresent(realChicken::setVariant);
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
