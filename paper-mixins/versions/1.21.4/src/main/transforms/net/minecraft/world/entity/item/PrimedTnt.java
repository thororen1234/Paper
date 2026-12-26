package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PrimedTnt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PrimedTnt", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityRemoveEvent;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end

        """);
        source.insert("after PrimedTnt/explosionPower", """
            public boolean isIncendiary = false; // CraftBukkit - add field
        """);
        source.replace("PrimedTnt/<init>(Level, double, double, double, LivingEntity)/d", """
                double d = this.random.nextDouble() * (float) (Math.PI * 2); // Paper - Don't use level random in entity constructors
        """);
        source.insert("before PrimedTnt/tick()/call handlePortal", """
                if (this.level().spigotConfig.maxTntTicksPerTick > 0 && ++this.level().spigotConfig.currentPrimedTnt > this.level().spigotConfig.maxTntTicksPerTick) { return; } // Spigot
        """);
        source.insert("before PrimedTnt/tick()/call scale", """
                // Paper start - Configurable TNT height nerf
                if (this.level().paperConfig().fixes.tntEntityHeightNerf.test(v -> this.getY() > v)) {
                    this.discard(EntityRemoveEvent.Cause.OUT_OF_WORLD);
                    return;
                }
                // Paper end - Configurable TNT height nerf
        """);
        source.replace("PrimedTnt/tick()/call discard", """
                    // CraftBukkit start - Need to reverse the order of the explosion and the entity death so we have a location for the event
                    //this.discard();
        """);
        source.insert("tail PrimedTnt/tick()/block [3/6]", """
                    this.discard(EntityRemoveEvent.Cause.EXPLODE); // CraftBukkit - add Bukkit remove cause
                    // CraftBukkit end
        """);
        source.insert("tail PrimedTnt/tick()", """
                // Paper start - Option to prevent TNT from moving in water
                if (!this.isRemoved() && this.wasTouchingWater && this.level().paperConfig().fixes.preventTntFromMovingInWater) {
                    /*
                     * Author: Jedediah Smith <jedediah@silencegreys.com>
                     */
                    // Send position and velocity updates to nearby players on every tick while the TNT is in water.
                    // This does pretty well at keeping their clients in sync with the server.
                    net.minecraft.server.level.ChunkMap.TrackedEntity ete = ((net.minecraft.server.level.ServerLevel) this.level()).getChunkSource().chunkMap.entityMap.get(this.getId());
                    if (ete != null) {
                        net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket velocityPacket = new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(this);
                        net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket positionPacket = net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket.teleport(this.getId(), net.minecraft.world.entity.PositionMoveRotation.of(this), java.util.Set.of(), this.onGround);

                        ete.seenBy.stream()
                            .filter(viewer -> (viewer.getPlayer().getX() - this.getX()) * (viewer.getPlayer().getY() - this.getY()) * (viewer.getPlayer().getZ() - this.getZ()) < 16 * 16)
                            .forEach(viewer -> {
                                viewer.send(velocityPacket);
                                viewer.send(positionPacket);
                            });
                    }
                }
                // Paper end - Option to prevent TNT from moving in water
        """);
        source.insert("head PrimedTnt/explode()", """
                // CraftBukkit start
                ExplosionPrimeEvent event = CraftEventFactory.callExplosionPrimeEvent((org.bukkit.entity.Explosive) this.getBukkitEntity());
                if (event.isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("before PrimedTnt/explode()/access explosionPower", "after PrimedTnt/explode()/boolean_literal", """
                        event.getRadius(), // CraftBukkit
                        event.getFire(), // CraftBukkit
        """);
        source.insert("tail PrimedTnt", """

            // Paper start - Option to prevent TNT from moving in water
            @Override
            public boolean isPushedByFluid() {
                return !this.level().paperConfig().fixes.preventTntFromMovingInWater && super.isPushedByFluid();
            }
            // Paper end - Option to prevent TNT from moving in water
        """);
    }
}
