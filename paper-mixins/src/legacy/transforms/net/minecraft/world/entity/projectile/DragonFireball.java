package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DragonFireball/onHit(HitResult)/call isSilent", """
                        if (new com.destroystokyo.paper.event.entity.EnderDragonFireballHitEvent((org.bukkit.entity.DragonFireball) this.getBukkitEntity(), list.stream().map(LivingEntity::getBukkitLivingEntity).collect(java.util.stream.Collectors.toList()), (org.bukkit.entity.AreaEffectCloud) entityareaeffectcloud.getBukkitEntity()).callEvent()) { // Paper - EnderDragon Events
        """);
        source.replace(
            //? if >= 1.21.3 {
            "DragonFireball/onHit(HitResult)/call addFreshEntity",
            //?} else {
            /*"after DragonFireball/onHit(HitResult)/call isSilent", "before DragonFireball/onHit(HitResult)/call discard",
            *///?}
            """
                        this.level().addFreshEntity(entityareaeffectcloud, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EXPLOSION); // Paper - use correct spawn reason
                        } else entityareaeffectcloud.discard(null); // Paper - EnderDragon Events
        """);
    }
}
