package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.hurtingprojectile.windcharge;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractWindCharge implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractWindCharge/push(double, double, double)/xa", """
            public void push(final double xa, final double ya, final double za, @Nullable Entity pushingEntity) { // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.replace("AbstractWindCharge/onHitBlock(BlockHitResult)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("AbstractWindCharge/onHit(HitResult)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        if (source.version().equals("26.3")) {
            source.replace("AbstractWindCharge/tick()/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.OUT_OF_WORLD); // CraftBukkit - add Bukkit remove cause
            """);
        }
    }
}
