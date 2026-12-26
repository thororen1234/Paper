package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySmallFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntitySmallFireball", """
        import org.bukkit.event.entity.EntityCombustByEntityEvent; // CraftBukkit

        """);
        source.insert("tail EntitySmallFireball/<init>(World, EntityLiving, double, double, double)", """
                // CraftBukkit start
                if (this.getShooter() != null && this.getShooter() instanceof EntityInsentient) {
                    isIncendiary = this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING);
                }
                // CraftBukkit end
        """);
        source.replace("before EntitySmallFireball/a(MovingObjectPositionEntity)/int_literal", "before EntitySmallFireball/a(MovingObjectPositionEntity)/flag", """
                        // CraftBukkit start - Entity damage by entity event + combust event
                        EntityCombustByEntityEvent event = new EntityCombustByEntityEvent((org.bukkit.entity.Projectile) this.getBukkitEntity(), entity.getBukkitEntity(), 5);
                        entity.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entity.setOnFire(event.getDuration(), false);
                        }
                        // CraftBukkit end
        """);
        source.replace("EntitySmallFireball/a(MovingObjectPositionBlock)/equal_to", """
                    if (isIncendiary) { // CraftBukkit
        """);
        source.replace("before EntitySmallFireball/a(MovingObjectPositionBlock)/call isEmpty", "before EntitySmallFireball/a(MovingObjectPositionBlock)/type_cast", """
                        if (this.world.isEmpty(blockposition) && !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition, this).isCancelled()) { // CraftBukkit
        """);
    }
}
