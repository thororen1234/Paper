package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHanging implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityHanging", """
        // CraftBukkit start
        import org.bukkit.entity.Hanging;
        import org.bukkit.event.hanging.HangingBreakByEntityEvent;
        import org.bukkit.event.hanging.HangingBreakEvent;
        // CraftBukkit end

        """);
        source.replace("after EntityHanging/b", "after EntityHanging/e", """
            private int e; { this.e = this.getId() % this.world.spigotConfig.hangingTickFrequency; } // Paper
        """);
        source.replace("before EntityHanging/updateBoundingBox()/d0", "after EntityHanging/updateBoundingBox()/d2", """
                    // CraftBukkit start code moved in to calculateBoundingBox
                    this.a(calculateBoundingBox(this, this.blockPosition, this.direction, this.getHangingWidth(), this.getHangingHeight()));
                    // CraftBukkit end
                }
            }

            // CraftBukkit start - break out BB calc into own method
            public static AxisAlignedBB calculateBoundingBox(@Nullable Entity entity, BlockPosition blockPosition, EnumDirection direction, int width, int height) {
                {
                    double d0 = (double) blockPosition.getX() + 0.5D;
                    double d1 = (double) blockPosition.getY() + 0.5D;
                    double d2 = (double) blockPosition.getZ() + 0.5D;
        """);
        source.replace("after EntityHanging/updateBoundingBox()/d3", "after EntityHanging/updateBoundingBox()/d5", """
                    double d4 = a(width);
                    double d5 = a(height);
        """);
        source.replace("before EntityHanging/updateBoundingBox()/multiply [1/4]", "before EntityHanging/updateBoundingBox()/use d5", """
                    d0 -= (double) direction.getAdjacentX() * 0.46875D;
                    d2 -= (double) direction.getAdjacentZ() * 0.46875D;
        """);
        //? if >= 1.15.2 {
        source.replace("EntityHanging/updateBoundingBox()/call g", """
                    EnumDirection enumdirection = direction.g();
        """);
        source.replace("before EntityHanging/updateBoundingBox()/call setPositionRaw", "after EntityHanging/updateBoundingBox()/d8", """
                    if (entity != null) {
                        entity.setPositionRaw(d0, d1, d2);
                    }
                    double d6 = (double) width;
                    double d7 = (double) height;
                    double d8 = (double) width;
        """);
        source.replace("EntityHanging/updateBoundingBox()/call m", """
                    if (direction.m() == EnumDirection.EnumAxis.Z) {
        """);
        //?} else {
        /*source.replace("EntityHanging/updateBoundingBox()/call f", """
                    EnumDirection enumdirection = direction.f();
        """);
        source.replace("before EntityHanging/updateBoundingBox()/access locX", "after EntityHanging/updateBoundingBox()/d8", """
                    if (entity != null) {
                        entity.locX = d0;
                        entity.locY = d1;
                        entity.locZ = d2;
                    }
                    double d6 = (double) width;
                    double d7 = (double) height;
                    double d8 = (double) width;
        """);
        source.replace("EntityHanging/updateBoundingBox()/call k", """
                    if (direction.k() == EnumDirection.EnumAxis.Z) {
        """);
        *///?}
        source.replace("EntityHanging/updateBoundingBox()/minus", """
                    return new AxisAlignedBB(d0 - d6, d1 - d7, d2 - d8, d0 + d6, d1 + d7, d2 + d8);
        """);
        source.insert("after EntityHanging/updateBoundingBox()", """
            // CraftBukkit end
        """);
        source.replace("before EntityHanging/a(int)", "head EntityHanging/a(int)", """
            private static double a(int i) { // CraftBukkit - static
        """);
        source.replace(
            //? if >= 1.15.2 {
            "after EntityHanging/tick()/modifiers", "after EntityHanging/tick()/equal_to",
            //?} else {
            /*"EntityHanging/tick()/equal_to",
            *///?}
            """
                if (this.e++ == this.world.spigotConfig.hangingTickFrequency && !this.world.isClientSide) { // Spigot
        """);
        source.insert("before EntityHanging/tick()/call die", """
                        // CraftBukkit start - fire break events
                        Material material = this.world.getType(new BlockPosition(this)).getMaterial();
                        HangingBreakEvent.RemoveCause cause;

                        if (!material.equals(Material.AIR)) {
                            // TODO: This feels insufficient to catch 100% of suffocation cases
                            cause = HangingBreakEvent.RemoveCause.OBSTRUCTION;
                        } else {
                            cause = HangingBreakEvent.RemoveCause.PHYSICS;
                        }

                        HangingBreakEvent event = new HangingBreakEvent((Hanging) this.getBukkitEntity(), cause);
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (dead || event.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityHanging/damageEntity(DamageSource, float)/call die", """
                        // CraftBukkit start - fire break events
                        Entity damager = (damagesource instanceof EntityDamageSourceIndirect) ? ((EntityDamageSourceIndirect) damagesource).getProximateDamageSource() : damagesource.getEntity();
                        HangingBreakEvent event;
                        if (damager != null) {
                            event = new HangingBreakByEntityEvent((Hanging) this.getBukkitEntity(), damager.getBukkitEntity(), damagesource.isExplosion() ? HangingBreakEvent.RemoveCause.EXPLOSION : HangingBreakEvent.RemoveCause.ENTITY);
                        } else {
                            event = new HangingBreakEvent((Hanging) this.getBukkitEntity(), damagesource.isExplosion() ? HangingBreakEvent.RemoveCause.EXPLOSION : HangingBreakEvent.RemoveCause.DEFAULT);
                        }

                        this.world.getServer().getPluginManager().callEvent(event);

                        if (this.dead || event.isCancelled()) {
                            return true;
                        }
                        // CraftBukkit end

        """);
        source.insert("after EntityHanging/move(EnumMoveType, Vec3D)/call g", """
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
        source.replace(
            //? if >= 1.15.2 {
            "after EntityHanging/h(double, double, double)/d0", "after EntityHanging/h(double, double, double)/plus",
            //?} else {
            /*"after EntityHanging/f(double, double, double)/d0", "after EntityHanging/f(double, double, double)/plus",
            *///?}
            """
                if (false && !this.world.isClientSide && !this.dead && d0 * d0 + d1 * d1 + d2 * d2 > 0.0D) { // CraftBukkit - not needed
        """);
    }
}
