package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access nbt", """
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("before IProjectile", """
        // CraftBukkit start
        import org.bukkit.projectiles.ProjectileSource;
        // CraftBukkit end

        """);
        source.insert("after IProjectile/d", """

            // CraftBukkit start
            private boolean hitCancelled = false;
            // CraftBukkit end
        """);
        source.insert("after IProjectile/setShooter(Entity)/if", """
                this.projectileSource = (entity != null && entity.getBukkitEntity() instanceof ProjectileSource) ? (ProjectileSource) entity.getBukkitEntity() : null; // CraftBukkit
        """);
        source.replace("head IProjectile/getShooter()/block", "tail IProjectile/getShooter()", """
                // Paper start - MC-50319 - shooter might be in another world (arrows through portals)
                Entity entity = this.shooter != null && this.world instanceof WorldServer ? ((WorldServer) this.world).getEntity(this.shooter) : (this.c != 0 ? this.world.getEntity(this.c) : null);
                if (entity == null) {
                    for (WorldServer world : world.getMinecraftServer().getWorlds()) {
                        entity = world.getEntity(this.shooter);
                        if (entity != null) {
                            break;
                        }
                    }
                }
                return entity;
                // Paper end
        """);
        source.insert("after IProjectile/loadData(NBTTagCompound)/call a", """
                    if (this instanceof EntityEnderPearl && this.world != null && this.world.paperConfig.disableEnderpearlExploit) { this.shooter = null; } // Paper - Don't store shooter name for pearls to block enderpearl travel exploit
        """);
        source.replace("before IProjectile/a(Entity, float, float, float, float, float)/call add", "tail IProjectile/a(Entity, float, float, float, float, float)", """
                if (!entity.world.paperConfig.disableRelativeProjectileVelocity) this.setMot(this.getMot().add(vec3d.x, entity.isOnGround() ? 0.0D : vec3d.y, vec3d.z)); // Paper - allow disabling relative velocity
        """);
        source.insert("after IProjectile/a(Entity, float, float, float, float, float)", """

            // CraftBukkit start - call projectile hit event
            protected void preOnHit(MovingObjectPosition movingobjectposition) {
                org.bukkit.event.entity.ProjectileHitEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition);
                this.hitCancelled = event != null && event.isCancelled();
                if (movingobjectposition.getType() == MovingObjectPosition.EnumMovingObjectType.BLOCK || !this.hitCancelled) {
                    this.a(movingobjectposition); // PAIL rename onHit
                }
            }
            // CraftBukkit end
        """);
        source.insert("head IProjectile/a(MovingObjectPositionBlock)", """
                // CraftBukkit start - cancellable hit event
                if (hitCancelled) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("after IProjectile/a(Entity)/entity1", "before IProjectile/a(Entity)/equal_to", """
                    // Paper start - Cancel hit for vanished players
                    if (entity1 instanceof EntityPlayer && entity instanceof EntityPlayer) {
                        org.bukkit.entity.Player collided = (org.bukkit.entity.Player) entity.getBukkitEntity();
                        org.bukkit.entity.Player shooter = (org.bukkit.entity.Player) entity1.getBukkitEntity();
                        if (!shooter.canSee(collided)) return false;
                    }
        """);
        source.insert("after IProjectile/a(Entity)/equal_to", """
                    // Paper end
        """);
    }
}
