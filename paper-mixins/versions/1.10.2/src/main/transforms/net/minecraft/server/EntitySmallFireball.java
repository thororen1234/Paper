package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySmallFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.entity.EntityCombustByEntityEvent; // CraftBukkit
        """);
        source.replace("EntitySmallFireball/a(MovingObjectPosition)/int_literal", """
                                // CraftBukkit start - Entity damage by entity event + combust event
                                EntityCombustByEntityEvent event = new EntityCombustByEntityEvent((org.bukkit.entity.Projectile) this.getBukkitEntity(), movingobjectposition.entity.getBukkitEntity(), 5);
                                movingobjectposition.entity.world.getServer().getPluginManager().callEvent(event);

                                if (!event.isCancelled()) {
                                    movingobjectposition.entity.setOnFire(event.getDuration());
                                }
                                // CraftBukkit end
        """);
        source.replace("after EntitySmallFireball/a(MovingObjectPosition)/call isEmpty", "after EntitySmallFireball/a(MovingObjectPosition)/call getBlockData", """
                                // CraftBukkit start
                                if (isIncendiary && !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this).isCancelled()) {
                                    this.world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                                }
                                // CraftBukkit end
        """);
    }
}
