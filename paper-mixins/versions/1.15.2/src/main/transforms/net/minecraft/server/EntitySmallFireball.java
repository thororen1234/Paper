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
                    isIncendiary = this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING);
                }
                // CraftBukkit end
        """);
        source.replace("before EntitySmallFireball/a(MovingObjectPosition)/int_literal", "before EntitySmallFireball/a(MovingObjectPosition)/flag", """
                            // CraftBukkit start - Entity damage by entity event + combust event
                            if (isIncendiary) {
                                EntityCombustByEntityEvent event = new EntityCombustByEntityEvent((org.bukkit.entity.Projectile) this.getBukkitEntity(), entity.getBukkitEntity(), 5);
                                entity.world.getServer().getPluginManager().callEvent(event);

                                if (!event.isCancelled()) {
                                    entity.setOnFire(event.getDuration(), false);
                                }
                            }
                            // CraftBukkit end
        """);
        source.replace("EntitySmallFireball/a(MovingObjectPosition)/instance_of", """
                    } else if (isIncendiary) { // CraftBukkit
        """);
        source.replace("EntitySmallFireball/a(MovingObjectPosition)/call isEmpty", """
                        if (this.world.isEmpty(blockposition) && !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition, this).isCancelled()) { // CraftBukkit
        """);
    }
}
