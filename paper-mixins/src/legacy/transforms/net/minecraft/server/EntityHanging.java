package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHanging implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use org", """

        // CraftBukkit start
        import org.bukkit.entity.Hanging;
        import org.bukkit.event.hanging.HangingBreakByEntityEvent;
        import org.bukkit.event.hanging.HangingBreakEvent;
        // CraftBukkit end
        """);
        source.insert("before EntityHanging/updateBoundingBox()", """
            // CraftBukkit start - break out BB calc into own method
            public static AxisAlignedBB calculateBoundingBox(Entity entity, BlockPosition blockPosition, EnumDirection direction, int width, int height) {
                double d0 = (double) blockPosition.getX() + 0.5D;
                double d1 = (double) blockPosition.getY() + 0.5D;
                double d2 = (double) blockPosition.getZ() + 0.5D;
                double d3 = 0.46875D;
                double d4 = a(width);
                double d5 = a(height);

                d0 -= (double) direction.getAdjacentX() * 0.46875D;
                d2 -= (double) direction.getAdjacentZ() * 0.46875D;
                d1 += d5;
                EnumDirection enumdirection = direction.f();

                d0 += d4 * (double) enumdirection.getAdjacentX();
                d2 += d4 * (double) enumdirection.getAdjacentZ();
                if (entity != null) {
                    entity.locX = d0;
                    entity.locY = d1;
                    entity.locZ = d2;
                }
                double d6 = (double) width;
                double d7 = (double) height;
                double d8 = (double) width;

                if (direction.k() == EnumDirection.EnumAxis.Z) {
                    d8 = 1.0D;
                } else {
                    d6 = 1.0D;
                }

                d6 /= 32.0D;
                d7 /= 32.0D;
                d8 /= 32.0D;
                return new AxisAlignedBB(d0 - d6, d1 - d7, d2 - d8, d0 + d6, d1 + d7, d2 + d8);
            }

        """);
        source.replace("before EntityHanging/updateBoundingBox()/d0", "after EntityHanging/updateBoundingBox()/minus", """
                    // CraftBukkit start code moved in to calculateBoundingBox
                    this.a(calculateBoundingBox(this, this.blockPosition, this.direction, this.getWidth(), this.getHeight()));
                    // CraftBukkit end
        """);
        source.replace("before EntityHanging/a(int)", "head EntityHanging/a(int)", """
            private static double a(int i) { // CraftBukkit - static
        """);
        source.replace(
            //? if >= 1.13.2 {
            "EntityHanging/tick()/equal_to",
            //?} else if >= 1.12.2 {
            /*"EntityHanging/B_()/equal_to",
            *///?} else {
            /*"EntityHanging/A_()/equal_to",
            *///?}
            """
                if (this.d++ == this.world.spigotConfig.hangingTickFrequency && !this.world.isClientSide) { // Spigot
        """);
        source.insert(
            //? if >= 1.13.2 {
            "before EntityHanging/tick()/call die",
            //?} else if >= 1.12.2 {
            /*"before EntityHanging/B_()/call die",
            *///?} else {
            /*"before EntityHanging/A_()/call die",
            *///?}
            """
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
                        HangingBreakEvent event = new HangingBreakEvent((Hanging) this.getBukkitEntity(), HangingBreakEvent.RemoveCause.DEFAULT);
                        if (damagesource.getEntity() != null) {
                            event = new HangingBreakByEntityEvent((Hanging) this.getBukkitEntity(), damagesource.getEntity() == null ? null : damagesource.getEntity().getBukkitEntity(), damagesource.isExplosion() ? HangingBreakEvent.RemoveCause.EXPLOSION : HangingBreakEvent.RemoveCause.ENTITY);
                        } else if (damagesource.isExplosion()) {
                            event = new HangingBreakEvent((Hanging) this.getBukkitEntity(), HangingBreakEvent.RemoveCause.EXPLOSION);
                        }

                        this.world.getServer().getPluginManager().callEvent(event);

                        if (this.dead || event.isCancelled()) {
                            return true;
                        }
                        // CraftBukkit end

        """);
        source.insert("after EntityHanging/move(EnumMoveType, double, double, double)/plus", """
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
        source.replace("head EntityHanging/f(double, double, double)", "after EntityHanging/f(double, double, double)/plus", """
                if (false && !this.world.isClientSide && !this.dead && d0 * d0 + d1 * d1 + d2 * d2 > 0.0D) { // CraftBukkit - not needed
        """);
        //? if >= 1.13.2 {
        source.replace("head EntityHanging/b(NBTTagCompound)", "after EntityHanging/b(NBTTagCompound)/type_cast", """
                if (this.direction != null) nbttagcompound.setByte("Facing", (byte) this.direction.get2DRotationValue()); // CraftBukkit
        """);
        source.replace("after EntityHanging/a(NBTTagCompound)/assignment", "tail EntityHanging/a(NBTTagCompound)", """
                if (nbttagcompound.hasKeyOfType("Facing", 99)) this.setDirection(EnumDirection.fromType2(nbttagcompound.getByte("Facing"))); // CraftBukkit
        """);
        //?}
    }
}
