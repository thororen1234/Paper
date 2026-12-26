package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.LegacyExplosionEdits;

public final class Explosion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "after use javax",
            //?} else {
            /*"after access Random",
            *///?}
            """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityExplodeEvent;
        import org.bukkit.Location;
        import org.bukkit.event.block.BlockExplodeEvent;
        // CraftBukkit end
        """);
        source.insert("after Explosion/k", """
            public boolean wasCanceled = false; // CraftBukkit - add field
        """);
        source.replace("Explosion/<init>(World, Entity, double, double, double, float, boolean, boolean)/use f", """
                this.size = (float) Math.max(f, 0.0); // CraftBukkit - clamp bad values
        """);
        source.insert("head Explosion/a()", """
                // CraftBukkit start
                if (this.size < 0.1F) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("before Explosion/a()/if [3/9]", "before Explosion/a()/call add", """
                                    if (f > 0.0F && (this.source == null || this.source.a(this, this.world, blockposition, iblockdata, f)) && blockposition.getY() < 256 && blockposition.getY() >= 0) { // CraftBukkit - don't wrap explosions
        """);
        source.replace("after Explosion/a()/k1", "after Explosion/a()/list", """
                // Paper start - Fix lag from explosions processing dead entities
                List list = this.world.getEntities(this.source, new AxisAlignedBB((double) i, (double) l, (double) j1, (double) j, (double) i1, (double) k1), new com.google.common.base.Predicate<Entity>() {
                    @Override
                    public boolean apply(Entity entity) {
                        return IEntitySelector.d.apply(entity) && !entity.dead;
                    }
                });
                // Paper end
        """);
        source.replace("Explosion/a()/d12", """
                                double d12 = this.getBlockDensity(vec3d, entity.getBoundingBox()); // Paper - Optimize explosions
        """);
        source.replace("before Explosion/a()/call explosion", "before Explosion/a()/d14", """
                                // CraftBukkit start
                                // entity.damageEntity(DamageSource.explosion(this), (float) ((int) ((d13 * d13 + d13) / 2.0D * 7.0D * (double) f3 + 1.0D)));
                                CraftEventFactory.entityDamage = source;
                                entity.forceExplosionKnockback = false;
                                boolean wasDamaged = entity.damageEntity(DamageSource.explosion(this), (float) ((int) ((d13 * d13 + d13) / 2.0D * 7.0D * (double) f3 + 1.0D)));
                                CraftEventFactory.entityDamage = null;
                                if (!wasDamaged && !(entity instanceof EntityTNTPrimed || entity instanceof EntityFallingBlock) && !entity.forceExplosionKnockback) {
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.replace("Explosion/a()/use EnchantmentProtection", """
                                    d14 = entity instanceof EntityHuman && world.paperConfig.disableExplosionKnockback ? 0 : EnchantmentProtection.a((EntityLiving) entity, d13); // Paper - Disable explosion knockback
        """);
        source.replace("before Explosion/a()/access motX", "after Explosion/a()/access motZ", """
                                // Paper start - Fix cannons
                                /*
                                 entity.motX += d8 * d14;
                                 entity.motY += d9 * d14;
                                 entity.motZ += d10 * d14;
                                  */
                                // This impulse method sets the dirty flag, so clients will get an immediate velocity update
                                entity.addVelocity(d8 * d14, d9 * d14, d10 * d14);
                                // Paper end
        """);
        //? if >= 1.10.2 {
        source.replace("Explosion/a()/call z", """
                                    if (!entityhuman.isSpectator() && (!entityhuman.z() && !world.paperConfig.disableExplosionKnockback || !entityhuman.abilities.isFlying)) { // Paper - Disable explosion knockback
        """);
        //?} else {
        /*source.replace("Explosion/a()/call l_", """
                                    if (!entityhuman.isSpectator() && (!entityhuman.l_() && !world.paperConfig.disableExplosionKnockback|| !entityhuman.abilities.isFlying)) { // Paper - Disable explosion knockback
        """);
        *///?}
        LegacyExplosionEdits.fireExplosionEvent(source);
        source.replace("Explosion/a(boolean)/call dropNaturally", """
                                // CraftBukkit - add yield
                                block.dropNaturally(this.world, blockposition, this.world.getType(blockposition), yield, 0);
        """);
        source.replace("after Explosion/a(boolean)/call b", "after Explosion/a(boolean)/call setTypeUpdate", """
                            // CraftBukkit start - Ignition by explosion
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(this.world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this).isCancelled()) {
                                this.world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                            }
                            // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.11.2 {
            "head Explosion/getSource()/block", "tail Explosion/getSource()",
            //?} else {
            /*"head Explosion/getSource()", "tail Explosion/getSource()",
            *///?}
            """
                // CraftBukkit start - obtain Fireball shooter for explosion tracking
                return this.source == null ? null : (this.source instanceof EntityTNTPrimed ? ((EntityTNTPrimed) this.source).getSource() : (this.source instanceof EntityLiving ? (EntityLiving) this.source : (this.source instanceof EntityFireball ? ((EntityFireball) this.source).shooter : null)));
                // CraftBukkit end
        """);
        LegacyExplosionEdits.cacheBoundingBoxDensity(source);
    }
}
