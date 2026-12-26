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
        source.replace("before EntitySmallFireball/a(MovingObjectPosition)/call fireball", "head EntitySmallFireball/a(MovingObjectPosition)/block [5/9]", """
                            // CraftBukkit start - Entity damage by entity event + combust event
                            isIncendiary = movingobjectposition.entity.damageEntity(DamageSource.fireball(this, this.shooter), 5.0F);
                            if (isIncendiary) {
        """);
        source.replace("EntitySmallFireball/a(MovingObjectPosition)/int_literal", """
                                EntityCombustByEntityEvent event = new EntityCombustByEntityEvent((org.bukkit.entity.Projectile) this.getBukkitEntity(), movingobjectposition.entity.getBukkitEntity(), 5);
                                movingobjectposition.entity.world.getServer().getPluginManager().callEvent(event);

                                if (!event.isCancelled()) {
                                    movingobjectposition.entity.setOnFire(event.getDuration());
                                }
                                // CraftBukkit end
        """);
        source.replace("before EntitySmallFireball/a(MovingObjectPosition)/if [6/7]", "before EntitySmallFireball/a(MovingObjectPosition)/call shift", """
                        // CraftBukkit start
                        if (isIncendiary) {
        """);
        source.replace("after EntitySmallFireball/a(MovingObjectPosition)/call isEmpty", "after EntitySmallFireball/a(MovingObjectPosition)/call getBlockData", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this).isCancelled()) {
                                    this.world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                                }
                                // CraftBukkit end
        """);
    }
}
