package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.hurtingprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractHurtingProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractHurtingProjectile/accelerationPower", """
            public float bukkitYield = 1; // CraftBukkit
            public boolean isIncendiary = true; // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.replace("AbstractHurtingProjectile/tick()/call hitTargetOrDeflectSelf", """
                            this.preHitTargetOrDeflectSelf(hitResult); // CraftBukkit - projectile hit event
            """);
            source.replace("AbstractHurtingProjectile/tick()/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
            """);
        } else {
            source.replace("AbstractHurtingProjectile/tick()/call discard", """
                            this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
            """);
            source.replace("AbstractHurtingProjectile/tick()/call hitTargetOrDeflectSelf", """
                        this.preHitTargetOrDeflectSelf(hitResult); // CraftBukkit - projectile hit event
            """);
            source.replace("AbstractHurtingProjectile/killFromHeight()/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.OUT_OF_WORLD); // CraftBukkit - add Bukkit remove cause
            """);
        }
    }
}
