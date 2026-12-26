package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.hurtingprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before DragonFireball/onHit(HitResult)/call isSilent", """
                            if (new com.destroystokyo.paper.event.entity.EnderDragonFireballHitEvent((org.bukkit.entity.DragonFireball) this.getBukkitEntity(), entitiesOfClass.stream().map(LivingEntity::getBukkitEntity).collect(java.util.stream.Collectors.toList()), (org.bukkit.entity.AreaEffectCloud) cloud.getBukkitEntity()).callEvent()) { // Paper - EnderDragon Events
            """);
            source.replace("before DragonFireball/onHit(HitResult)/call addFreshEntity", "after DragonFireball/onHit(HitResult)/call discard", """
                            this.level().addFreshEntity(cloud, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EXPLOSION); // Paper - use correct spawn reason
                            } else cloud.discard(null); // Paper - EnderDragon Events
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
            """);
        } else {
            source.insert("before DragonFireball/onHit(HitResult)/call isSilent", """
                        if (new com.destroystokyo.paper.event.entity.EnderDragonFireballHitEvent((org.bukkit.entity.DragonFireball) this.getBukkitEntity(), entitiesOfClass.stream().map(LivingEntity::getBukkitEntity).collect(java.util.stream.Collectors.toList()), (org.bukkit.entity.AreaEffectCloud) cloud.getBukkitEntity()).callEvent()) { // Paper - EnderDragon Events
            """);
            source.replace("before DragonFireball/onHit(HitResult)/call addFreshEntity", "after DragonFireball/onHit(HitResult)/call discard", """
                        this.level().addFreshEntity(cloud, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EXPLOSION); // Paper - use correct spawn reason
                        } else cloud.discard(null); // Paper - EnderDragon Events
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
            """);
        }
    }
}
