package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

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
        source.insert("head Explosion/a(boolean)/block [4/11]", """
                    // CraftBukkit start
                    org.bukkit.World bworld = this.world.getWorld();
                    org.bukkit.entity.Entity explode = this.source == null ? null : this.source.getBukkitEntity();
                    Location location = new Location(bworld, this.posX, this.posY, this.posZ);

                    List<org.bukkit.block.Block> blockList = Lists.newArrayList();
                    for (int i1 = this.blocks.size() - 1; i1 >= 0; i1--) {
                        BlockPosition cpos = (BlockPosition) this.blocks.get(i1);
                        org.bukkit.block.Block bblock = bworld.getBlockAt(cpos.getX(), cpos.getY(), cpos.getZ());
                        if (bblock.getType() != org.bukkit.Material.AIR) {
                            blockList.add(bblock);
                        }
                    }

                    boolean cancelled;
                    List<org.bukkit.block.Block> bukkitBlocks;
                    float yield;

                    if (explode != null) {
                        EntityExplodeEvent event = new EntityExplodeEvent(explode, location, blockList, 1.0F / this.size);
                        this.world.getServer().getPluginManager().callEvent(event);
                        cancelled = event.isCancelled();
                        bukkitBlocks = event.blockList();
                        yield = event.getYield();
                    } else {
                        BlockExplodeEvent event = new BlockExplodeEvent(location.getBlock(), blockList, 1.0F / this.size);
                        this.world.getServer().getPluginManager().callEvent(event);
                        cancelled = event.isCancelled();
                        bukkitBlocks = event.blockList();
                        yield = event.getYield();
                    }

                    this.blocks.clear();

                    for (org.bukkit.block.Block bblock : bukkitBlocks) {
                        BlockPosition coords = new BlockPosition(bblock.getX(), bblock.getY(), bblock.getZ());
                        blocks.add(coords);
                    }

                    if (cancelled) {
                        this.wasCanceled = true;
                        return;
                    }
                    // CraftBukkit end
        """);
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
        source.insert("tail Explosion", """

            // Paper start - Optimize explosions
            private float getBlockDensity(Vec3D vec3d, AxisAlignedBB aabb) {
                if (!this.world.paperConfig.optimizeExplosions) {
                    return this.world.a(vec3d, aabb);
                }
                CacheKey key = new CacheKey(this, aabb);
                Float blockDensity = this.world.explosionDensityCache.get(key);
                if (blockDensity == null) {
                    blockDensity = this.world.a(vec3d, aabb);
                    this.world.explosionDensityCache.put(key, blockDensity);
                }

                return blockDensity;
            }

            static class CacheKey {
                private final World world;
                private final double posX, posY, posZ;
                private final double minX, minY, minZ;
                private final double maxX, maxY, maxZ;

                public CacheKey(Explosion explosion, AxisAlignedBB aabb) {
                    this.world = explosion.world;
                    this.posX = explosion.posX;
                    this.posY = explosion.posY;
                    this.posZ = explosion.posZ;
                    this.minX = aabb.a;
                    this.minY = aabb.b;
                    this.minZ = aabb.c;
                    this.maxX = aabb.d;
                    this.maxY = aabb.e;
                    this.maxZ = aabb.f;
                }

                @Override
                public boolean equals(Object o) {
                    if (this == o) return true;
                    if (o == null || getClass() != o.getClass()) return false;

                    CacheKey cacheKey = (CacheKey) o;

                    if (Double.compare(cacheKey.posX, posX) != 0) return false;
                    if (Double.compare(cacheKey.posY, posY) != 0) return false;
                    if (Double.compare(cacheKey.posZ, posZ) != 0) return false;
                    if (Double.compare(cacheKey.minX, minX) != 0) return false;
                    if (Double.compare(cacheKey.minY, minY) != 0) return false;
                    if (Double.compare(cacheKey.minZ, minZ) != 0) return false;
                    if (Double.compare(cacheKey.maxX, maxX) != 0) return false;
                    if (Double.compare(cacheKey.maxY, maxY) != 0) return false;
                    if (Double.compare(cacheKey.maxZ, maxZ) != 0) return false;
                    return world.equals(cacheKey.world);
                }

                @Override
                public int hashCode() {
                    int result;
                    long temp;
                    result = world.hashCode();
                    temp = Double.doubleToLongBits(posX);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(posY);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(posZ);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(minX);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(minY);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(minZ);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(maxX);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(maxY);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    temp = Double.doubleToLongBits(maxZ);
                    result = 31 * result + (int) (temp ^ (temp >>> 32));
                    return result;
                }
            }
            // Paper end
        """);
    }
}
