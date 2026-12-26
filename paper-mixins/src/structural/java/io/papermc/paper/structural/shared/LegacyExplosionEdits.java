package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class LegacyExplosionEdits {

    private LegacyExplosionEdits() {
    }

    public static void cacheBoundingBoxDensity(final Source source) {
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

    public static void cacheEntityDensity(final Source source) {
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

    public static void fireExplosionEvent(final Source source) {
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
    }
}
