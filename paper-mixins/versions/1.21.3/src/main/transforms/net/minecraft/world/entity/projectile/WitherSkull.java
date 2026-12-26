package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherSkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WitherSkull/onHitEntity(EntityHitResult)/call magic", """
                        flag = entity.hurtServer(worldserver, this.damageSources().magic().customEventDamager(this), 5.0F); // Paper - Fire EntityDamageByEntityEvent for unowned wither skulls // Paper - fix DamageSource API
        """);
    }
}
