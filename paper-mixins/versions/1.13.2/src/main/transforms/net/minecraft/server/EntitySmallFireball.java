package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySmallFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.entity.EntityCombustByEntityEvent; // CraftBukkit
        """);
        source.insert("tail EntitySmallFireball/<init>(World, EntityLiving, double, double, double)", """
                // CraftBukkit start
                if (this.shooter != null && this.shooter instanceof EntityInsentient) {
                    isIncendiary = this.world.getGameRules().getBoolean("mobGriefing");
                }
                // CraftBukkit end
        """);
        source.replace("EntitySmallFireball/a(MovingObjectPosition)/int_literal", """
                            // CraftBukkit start - Entity damage by entity event + combust event
                            if (isIncendiary) {
                                EntityCombustByEntityEvent event = new EntityCombustByEntityEvent((org.bukkit.entity.Projectile) this.getBukkitEntity(), movingobjectposition.entity.getBukkitEntity(), 5);
                                movingobjectposition.entity.world.getServer().getPluginManager().callEvent(event);

                                if (!event.isCancelled()) {
                                    movingobjectposition.entity.setOnFire(event.getDuration(), false);
                                }
                            }
                            // CraftBukkit end
        """);
        source.replace("before EntitySmallFireball/a(MovingObjectPosition)/if [6/7]", "before EntitySmallFireball/a(MovingObjectPosition)/call shift", """
                        // CraftBukkit start
                        if (isIncendiary) {
        """);
        source.replace("after EntitySmallFireball/a(MovingObjectPosition)/call isEmpty", "after EntitySmallFireball/a(MovingObjectPosition)/call getBlockData", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition, this).isCancelled()) {
                                    this.world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                                }
                                // CraftBukkit end
        """);
    }
}
