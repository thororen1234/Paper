package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHanging implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use org", """

        // CraftBukkit start
        import org.bukkit.entity.Hanging;
        import org.bukkit.entity.Painting;
        import org.bukkit.event.hanging.HangingBreakEvent;
        import org.bukkit.event.painting.PaintingBreakEvent;
        // CraftBukkit end
        """);
        source.replace("before EntityHanging/updateBoundingBox()", "after EntityHanging/updateBoundingBox()/d2", """
            /* CraftBukkit start - bounding box calculation made static (for spawn usage)

                l is from function l()
                m is from function m()

                Placing here as it's more likely to be noticed as something which needs to be updated
                then something in a CraftBukkit file.
             */
            public static AxisAlignedBB calculateBoundingBox(BlockPosition blockPosition, EnumDirection direction, int width, int height) {
                    double d0 = (double) blockPosition.getX() + 0.5D;
                    double d1 = (double) blockPosition.getY() + 0.5D;
                    double d2 = (double) blockPosition.getZ() + 0.5D;
        """);
        source.replace("after EntityHanging/updateBoundingBox()/d3", "after EntityHanging/updateBoundingBox()/d5", """
                    double d4 = width % 32 == 0 ? 0.5D : 0.0D;
                    double d5 = height % 32 == 0 ? 0.5D : 0.0D;
        """);
        source.replace("before EntityHanging/updateBoundingBox()/multiply [1/4]", "before EntityHanging/updateBoundingBox()/use d5", """
                    d0 -= (double) direction.getAdjacentX() * 0.46875D;
                    d2 -= (double) direction.getAdjacentZ() * 0.46875D;
        """);
        source.replace("EntityHanging/updateBoundingBox()/call f", """
                    EnumDirection enumdirection = direction.f();
        """);
        source.replace("before EntityHanging/updateBoundingBox()/access locX", "after EntityHanging/updateBoundingBox()/d8", """
                    double d6 = (double) width;
                    double d7 = (double) height;
                    double d8 = (double) width;
        """);
        source.replace("EntityHanging/updateBoundingBox()/call k", """
                    if (direction.k() == EnumDirection.EnumAxis.Z) {
        """);
        source.replace("EntityHanging/updateBoundingBox()/minus", """
                    return new AxisAlignedBB(d0 - d6, d1 - d7, d2 - d8, d0 + d6, d1 + d7, d2 + d8);
            }

            private void updateBoundingBox() {
                if (this.direction != null) {
                    // CraftBukkit start code moved in to calculateBoundingBox
                    AxisAlignedBB bb = calculateBoundingBox(this.blockPosition, this.direction, this.l(), this.m());
                    this.locX = (bb.a + bb.d) / 2.0D;
                    this.locY = (bb.b + bb.e) / 2.0D;
                    this.locZ = (bb.c + bb.f) / 2.0D;
                    this.a(bb);
                    // CraftBukkit end
        """);
        source.replace("EntityHanging/t_()/equal_to", """
                if (this.c++ == this.world.spigotConfig.hangingTickFrequency && !this.world.isClientSide) {
        """);
        source.insert("before EntityHanging/t_()/call die", """
                        // CraftBukkit start - fire break events
                        Material material = this.world.getType(new BlockPosition(this)).getBlock().getMaterial();
                        HangingBreakEvent.RemoveCause cause;

                        if (!material.equals(Material.AIR)) {
                            // TODO: This feels insufficient to catch 100% of suffocation cases
                            cause = HangingBreakEvent.RemoveCause.OBSTRUCTION;
                        } else {
                            cause = HangingBreakEvent.RemoveCause.PHYSICS;
                        }

                        HangingBreakEvent event = new HangingBreakEvent((Hanging) this.getBukkitEntity(), cause);
                        this.world.getServer().getPluginManager().callEvent(event);

                        PaintingBreakEvent paintingEvent = null;
                        if (this instanceof EntityPainting) {
                            // Fire old painting event until it can be removed
                            paintingEvent = new PaintingBreakEvent((Painting) this.getBukkitEntity(), PaintingBreakEvent.RemoveCause.valueOf(cause.name()));
                            paintingEvent.setCancelled(event.isCancelled());
                            this.world.getServer().getPluginManager().callEvent(paintingEvent);
                        }

                        if (dead || event.isCancelled() || (paintingEvent != null && paintingEvent.isCancelled())) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityHanging/damageEntity(DamageSource, float)/call die", """
                        // CraftBukkit start - fire break events
                        HangingBreakEvent event = new HangingBreakEvent((Hanging) this.getBukkitEntity(), HangingBreakEvent.RemoveCause.DEFAULT);
                        PaintingBreakEvent paintingEvent = null;
                        if (damagesource.getEntity() != null) {
                            event = new org.bukkit.event.hanging.HangingBreakByEntityEvent((Hanging) this.getBukkitEntity(), damagesource.getEntity() == null ? null : damagesource.getEntity().getBukkitEntity());

                            if (this instanceof EntityPainting) {
                                // Fire old painting event until it can be removed
                                paintingEvent = new org.bukkit.event.painting.PaintingBreakByEntityEvent((Painting) this.getBukkitEntity(), damagesource.getEntity() == null ? null : damagesource.getEntity().getBukkitEntity());
                            }
                        } else if (damagesource.isExplosion()) {
                            event = new HangingBreakEvent((Hanging) this.getBukkitEntity(), HangingBreakEvent.RemoveCause.EXPLOSION);
                        }

                        this.world.getServer().getPluginManager().callEvent(event);

                        if (paintingEvent != null) {
                            paintingEvent.setCancelled(event.isCancelled());
                            this.world.getServer().getPluginManager().callEvent(paintingEvent);
                        }

                        if (this.dead || event.isCancelled() || (paintingEvent != null && paintingEvent.isCancelled())) {
                            return true;
                        }
                        // CraftBukkit end

        """);
        source.insert("after EntityHanging/move(double, double, double)/plus", """
                    if (this.dead) return; // CraftBukkit

                    // CraftBukkit start - fire break events
                    // TODO - Does this need its own cause? Seems to only be triggered by pistons
                    HangingBreakEvent event = new HangingBreakEvent((Hanging) this.getBukkitEntity(), HangingBreakEvent.RemoveCause.PHYSICS);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (this.dead || event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end

        """);
        source.replace("head EntityHanging/g(double, double, double)", "after EntityHanging/g(double, double, double)/plus", """
                if (false && !this.world.isClientSide && !this.dead && d0 * d0 + d1 * d1 + d2 * d2 > 0.0D) { // CraftBukkit - not needed
        """);
    }
}
