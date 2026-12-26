package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownEnderpearl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrownEnderpearl/onHit(HitResult)/call enderPearl", """
                                        entityplayer1.hurtServer(entityplayer.serverLevel(), this.damageSources().enderPearl().customEventDamager(this), 5.0F); // CraftBukkit // Paper - fix DamageSource API
        """);
        source.replace("ThrownEnderpearl/teleport(TeleportTransition)/use BlockPos", """
                    if (!this.level().paperConfig().misc.legacyEnderPearlBehavior) entity.placePortalTicket(BlockPos.containing(entity.position())); // Paper - Allow using old ender pearl behavior
        """);
    }
}
