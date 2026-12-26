package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownEnderpearl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrownEnderpearl/onHit(HitResult)/call hurt", """
                                    entity.hurt(this.damageSources().fall().customEventDamager(this), 5.0F); // CraftBukkit // Paper - fix DamageSource API
        """);
    }
}
