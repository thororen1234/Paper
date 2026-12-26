package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractArrow/tick()/block [9/26]", """
                    if (tickCount > 200) this.tickDespawn(); // Paper - tick despawnCounter regardless after 10 seconds
        """);
        source.insert("before AbstractArrow/shouldFall()", """
            // Paper start
            @Override
            public void preOnHit(HitResult hitResult) {
                super.preOnHit(hitResult);
                if (hitResult instanceof EntityHitResult entityHitResult && this.hitCancelled && this.getPierceLevel() > 0) {
                    if (this.piercingIgnoreEntityIds == null) {
                        this.piercingIgnoreEntityIds = new IntOpenHashSet(5);
                    }
                    this.piercingIgnoreEntityIds.add(entityHitResult.getEntity().getId());
                }
            }
            // Paper end

        """);
        source.replace("before AbstractArrow/tickDespawn()/if", "after AbstractArrow/tickDespawn()/instance_of", """
                if (this.life >= (pickup == Pickup.CREATIVE_ONLY ? level.paperConfig().entities.spawning.creativeArrowDespawnRate.value() : (pickup == Pickup.DISALLOWED ? level.paperConfig().entities.spawning.nonPlayerArrowDespawnRate.value() : ((this instanceof ThrownTrident) ? level.spigotConfig.tridentDespawnRate : level.spigotConfig.arrowDespawnRate)))) { // Spigot // Paper - TODO: Extract this to init?
        """);
        source.insert("before AbstractArrow/onHitEntity(EntityHitResult)/flag", """
                if (this.isCritArrow()) damagesource = damagesource.critical(); // Paper - add critical damage API
        """);
        source.replace("AbstractArrow/onHitEntity(EntityHitResult)/call push", """
                                entityliving.push(vec3d.x, 0.1D, vec3d.z, this); // Paper
        """);
    }
}
