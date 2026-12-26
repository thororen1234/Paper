package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Explosion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.18.2 {
        /*source.insert("before access Vec3i", """
        import net.minecraft.core.Direction;
        """);
        *///?}
        source.insert("before access state", """
        import net.minecraft.world.level.block.piston.PistonHeadBlock;
        import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
        """);
        source.replace("Explosion/explode()/fluid", """
                                    if (!iblockdata.isDestroyable()) continue; // Paper
                                    FluidState fluid = iblockdata.getFluidState(); // Paper
        """);
        //? if >= 1.18.2 {
        source.insert("tail Explosion/explode()/block [10/23]", """
                                        // Paper start - prevent headless pistons from forming
                                        if (!com.destroystokyo.paper.PaperConfig.allowHeadlessPistons && iblockdata.getBlock() == Blocks.MOVING_PISTON) {
                                            BlockEntity extension = this.level.getBlockEntity(blockposition);
                                            if (extension instanceof PistonMovingBlockEntity && ((PistonMovingBlockEntity) extension).isSourcePiston()) {
                                               net.minecraft.core.Direction direction = iblockdata.getValue(PistonHeadBlock.FACING);
                                               set.add(blockposition.relative(direction.getOpposite()));
                                            }
                                        }
                                        // Paper end
        """);
        //?} else {
        /*source.insert("tail Explosion/explode()/block [10/18]", """
                                        // Paper start - prevent headless pistons from forming
                                        if (!com.destroystokyo.paper.PaperConfig.allowHeadlessPistons && iblockdata.getBlock() == Blocks.MOVING_PISTON) {
                                            BlockEntity extension = this.level.getBlockEntity(blockposition);
                                            if (extension instanceof PistonMovingBlockEntity && ((PistonMovingBlockEntity) extension).isSourcePiston()) {
                                               Direction direction = iblockdata.getValue(PistonHeadBlock.FACING);
                                               set.add(blockposition.relative(direction.getOpposite()));
                                            }
                                        }
                                        // Paper end
        """);
        *///?}
        source.replace("after Explosion/explode()/k1", "after Explosion/explode()/list", """
                List<Entity> list = this.level.getEntities(this.source, new AABB((double) i, (double) l, (double) j1, (double) j, (double) i1, (double) k1), (com.google.common.base.Predicate<Entity>) entity -> entity.isAlive() && !entity.isSpectator()); // Paper - Fix lag from explosions processing dead entities
        """);
        source.replace("Explosion/explode()/d12", """
                                double d12 = this.getBlockDensity(vec3d, entity); // Paper - Optimize explosions
        """);
        source.replace("Explosion/explode()/call getExplosionKnockbackAfterDampener", """
                                    d14 = entity instanceof Player && level.paperConfig.disableExplosionKnockback ? 0 : ProtectionEnchantment.getExplosionKnockbackAfterDampener((LivingEntity) entity, d13); // Paper - Disable explosion knockback
        """);
        source.replace("before Explosion/explode()/call isCreative", "before Explosion/explode()/call put", """
                                    if (!entityhuman.isSpectator() && (!entityhuman.isCreative() || !entityhuman.getAbilities().flying) && !level.paperConfig.disableExplosionKnockback) { // Paper - Disable explosion knockback
        """);
        source.replace("before Explosion/finalizeExplosion(boolean)/if [8/13]", "before Explosion/finalizeExplosion(boolean)/blockposition1", """
                        if (!iblockdata.isAir() && iblockdata.isDestroyable()) { // Paper
        """);
        source.insert("tail Explosion", """
            // Paper start - Optimize explosions
            private float getBlockDensity(Vec3 vec3d, Entity entity) {
                if (!this.level.paperConfig.optimizeExplosions) {
                    return getSeenPercent(vec3d, entity);
                }
                CacheKey key = new CacheKey(this, entity.getBoundingBox());
                Float blockDensity = this.level.explosionDensityCache.get(key);
                if (blockDensity == null) {
                    blockDensity = getSeenPercent(vec3d, entity);
                    this.level.explosionDensityCache.put(key, blockDensity);
                }

                return blockDensity;
            }

            static class CacheKey {
                private final Level world;
                private final double posX, posY, posZ;
                private final double minX, minY, minZ;
                private final double maxX, maxY, maxZ;

                public CacheKey(Explosion explosion, AABB aabb) {
                    this.world = explosion.level;
                    this.posX = explosion.x;
                    this.posY = explosion.y;
                    this.posZ = explosion.z;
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
