package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Explosion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Particles", """
        import net.minecraft.core.EnumDirection;
        """);
        source.insert("before access state", """
        import net.minecraft.world.level.block.piston.BlockPistonExtension;
        import net.minecraft.world.level.block.piston.TileEntityPiston;
        """);
        source.insert("after access Vec3D", """

        // CraftBukkit start
        import net.minecraft.world.entity.item.EntityFallingBlock;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityExplodeEvent;
        import org.bukkit.Location;
        import org.bukkit.event.block.BlockExplodeEvent;
        // CraftBukkit end
        """);
        source.insert("after Explosion/n", """
            public boolean wasCanceled = false; // CraftBukkit - add field
        """);
        source.replace("Explosion/<init>(World, Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Explosion.Effect)/use f", """
                this.size = (float) Math.max(f, 0.0); // CraftBukkit - clamp bad values
        """);
        source.insert("head Explosion/a()", """
                // CraftBukkit start
                if (this.size < 0.1F) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("Explosion/a()/fluid", """
                                    if (!iblockdata.isDestroyable()) continue; // Paper
                                    Fluid fluid = iblockdata.getFluid(); // Paper
        """);
        source.replace("before Explosion/a()/if [3/9]", "head Explosion/a()/block [8/15]", """
                                    if (f > 0.0F && this.l.a(this, this.world, blockposition, iblockdata, f) && blockposition.getY() < 256 && blockposition.getY() >= 0) { // CraftBukkit - don't wrap explosions
        """);
        source.insert("tail Explosion/a()/block [8/15]", """
                                        // Paper start - prevent headless pistons from forming
                                        if (!com.destroystokyo.paper.PaperConfig.allowHeadlessPistons && iblockdata.getBlock() == Blocks.MOVING_PISTON) {
                                            TileEntity extension = this.world.getTileEntity(blockposition);
                                            if (extension instanceof TileEntityPiston && ((TileEntityPiston) extension).isHead()) {
                                               EnumDirection direction = iblockdata.get(BlockPistonExtension.FACING);
                                               set.add(blockposition.shift(direction.opposite()));
                                            }
                                        }
                                        // Paper end
        """);
        source.replace("after Explosion/a()/k1", "after Explosion/a()/list", """
                List<Entity> list = this.world.getEntities(this.source, new AxisAlignedBB((double) i, (double) l, (double) j1, (double) j, (double) i1, (double) k1), (com.google.common.base.Predicate<Entity>) entity -> entity.isAlive() && !entity.isSpectator()); // Paper - Fix lag from explosions processing dead entities
        """);
        source.replace("Explosion/a()/d12", """
                                double d12 = this.getBlockDensity(vec3d, entity); // Paper - Optimize explosions
        """);
        source.replace("before Explosion/a()/call b", "before Explosion/a()/d14", """
                                // CraftBukkit start
                                // entity.damageEntity(this.b(), (float) ((int) ((d13 * d13 + d13) / 2.0D * 7.0D * (double) f2 + 1.0D)));
                                CraftEventFactory.entityDamage = source;
                                entity.forceExplosionKnockback = false;
                                boolean wasDamaged = entity.damageEntity(this.b(), (float) ((int) ((d13 * d13 + d13) / 2.0D * 7.0D * (double) f2 + 1.0D)));
                                CraftEventFactory.entityDamage = null;
                                if (!wasDamaged && !(entity instanceof EntityTNTPrimed || entity instanceof EntityFallingBlock) && !entity.forceExplosionKnockback) {
                                    continue;
                                }
                                // CraftBukkit end
        """);
        source.replace("Explosion/a()/use EnchantmentProtection", """
                                    d14 = entity instanceof EntityHuman && world.paperConfig.disableExplosionKnockback ? 0 : EnchantmentProtection.a((EntityLiving) entity, d13); // Paper - Disable explosion knockback
        """);
        source.replace("before Explosion/a()/call isCreative", "before Explosion/a()/call put", """
                                    if (!entityhuman.isSpectator() && (!entityhuman.isCreative() || !entityhuman.abilities.isFlying) && !world.paperConfig.disableExplosionKnockback) { // Paper - Disable explosion knockback
        """);
        source.insert("after Explosion/a(boolean)/iterator", """
                    // CraftBukkit start
                    org.bukkit.World bworld = this.world.getWorld();
                    org.bukkit.entity.Entity explode = this.source == null ? null : this.source.getBukkitEntity();
                    Location location = new Location(bworld, this.posX, this.posY, this.posZ);

                    List<org.bukkit.block.Block> blockList = Lists.newArrayList();
                    for (int i1 = this.blocks.size() - 1; i1 >= 0; i1--) {
                        BlockPosition cpos = (BlockPosition) this.blocks.get(i1);
                        org.bukkit.block.Block bblock = bworld.getBlockAt(cpos.getX(), cpos.getY(), cpos.getZ());
                        if (!bblock.getType().isAir()) {
                            blockList.add(bblock);
                        }
                    }

                    boolean cancelled;
                    List<org.bukkit.block.Block> bukkitBlocks;
                    float yield;

                    if (explode != null) {
                        EntityExplodeEvent event = new EntityExplodeEvent(explode, location, blockList, this.c == Explosion.Effect.DESTROY ? 1.0F / this.size : 1.0F);
                        this.world.getServer().getPluginManager().callEvent(event);
                        cancelled = event.isCancelled();
                        bukkitBlocks = event.blockList();
                        yield = event.getYield();
                    } else {
                        BlockExplodeEvent event = new BlockExplodeEvent(location.getBlock(), blockList, this.c == Explosion.Effect.DESTROY ? 1.0F / this.size : 1.0F);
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
                    iterator = this.blocks.iterator();
        """);
        source.replace("before Explosion/a(boolean)/logical_complement", "before Explosion/a(boolean)/blockposition1", """
                        if (!iblockdata.isAir() && iblockdata.isDestroyable()) { // Paper
        """);
        source.replace("before Explosion/a(boolean)/access DESTROY", "after Explosion/a(boolean)/access EXPLOSION_RADIUS", """
                                if (this.c == Explosion.Effect.DESTROY || yield < 1.0F) { // CraftBukkit - add yield
                                    loottableinfo_builder.set(LootContextParameters.EXPLOSION_RADIUS, 1.0F / yield); // CraftBukkit - add yield
        """);
        source.replace("after Explosion/a(boolean)/call i", "after Explosion/a(boolean)/call setTypeUpdate", """
                            // CraftBukkit start - Ignition by explosion
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(this.world, blockposition2.getX(), blockposition2.getY(), blockposition2.getZ(), this).isCancelled()) {
                                this.world.setTypeUpdate(blockposition2, BlockFireAbstract.a((IBlockAccess) this.world, blockposition2));
                            }
                            // CraftBukkit end
        """);
        source.insert("head Explosion/a(ObjectArrayList<Pair<ItemStack, BlockPosition>>, ItemStack, BlockPosition)", """
                if (itemstack.isEmpty()) return; // CraftBukkit - SPIGOT-5425
        """);
        source.insert("tail Explosion", """
            // Paper start - Optimize explosions
            private float getBlockDensity(Vec3D vec3d, Entity entity) {
                if (!this.world.paperConfig.optimizeExplosions) {
                    return a(vec3d, entity);
                }
                CacheKey key = new CacheKey(this, entity.getBoundingBox());
                Float blockDensity = this.world.explosionDensityCache.get(key);
                if (blockDensity == null) {
                    blockDensity = a(vec3d, entity);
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
                    this.minX = aabb.minX;
                    this.minY = aabb.minY;
                    this.minZ = aabb.minZ;
                    this.maxX = aabb.maxX;
                    this.maxY = aabb.maxY;
                    this.maxZ = aabb.maxZ;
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
