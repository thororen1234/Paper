package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class LevelEdits {

    private LevelEdits() {
    }

    public static void addNearbyPlayerQueries(final Source source) {
        source.insert("tail Level/getTypeKey()", """
            // Paper start
            @Override
            public boolean hasChunk(int chunkX, int chunkZ) {
                return this.getChunkIfLoaded(chunkX, chunkZ) != null;
            }
            // Paper end
            // Paper start - optimise checkDespawn
            public final List<net.minecraft.server.level.ServerPlayer> getNearbyPlayers(@Nullable Entity source, double sourceX, double sourceY,
                                                                                        double sourceZ, double maxRange, @Nullable Predicate<Entity> predicate) {
                LevelChunk chunk;
                if (maxRange < 0.0 || maxRange >= net.minecraft.server.level.ChunkMap.GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE ||
                    (chunk = (LevelChunk)this.getChunkIfLoadedImmediately(Mth.floor(sourceX) >> 4, Mth.floor(sourceZ) >> 4)) == null) {
                    return this.getNearbyPlayersSlow(source, sourceX, sourceY, sourceZ, maxRange, predicate);
                }

                List<net.minecraft.server.level.ServerPlayer> ret = new java.util.ArrayList<>();
                chunk.getNearestPlayers(sourceX, sourceY, sourceZ, predicate, maxRange, ret);
                return ret;
            }

            private List<net.minecraft.server.level.ServerPlayer> getNearbyPlayersSlow(@Nullable Entity source, double sourceX, double sourceY,
                                                                                       double sourceZ, double maxRange, @Nullable Predicate<Entity> predicate) {
                List<net.minecraft.server.level.ServerPlayer> ret = new java.util.ArrayList<>();
                double maxRangeSquared = maxRange * maxRange;

                for (net.minecraft.server.level.ServerPlayer player : (List<net.minecraft.server.level.ServerPlayer>)this.players()) {
                    if ((maxRange < 0.0 || player.distanceToSqr(sourceX, sourceY, sourceZ) < maxRangeSquared)) {
                        if (predicate == null || predicate.test(player)) {
                            ret.add(player);
                        }
                    }
                }

                return ret;
            }

            private net.minecraft.server.level.ServerPlayer getNearestPlayerSlow(@Nullable Entity source, double sourceX, double sourceY,
                                                                                 double sourceZ, double maxRange, @Nullable Predicate<Entity> predicate) {
                net.minecraft.server.level.ServerPlayer closest = null;
                double closestRangeSquared = maxRange < 0.0 ? Double.MAX_VALUE : maxRange * maxRange;

                for (net.minecraft.server.level.ServerPlayer player : (List<net.minecraft.server.level.ServerPlayer>)this.players()) {
                    double distanceSquared = player.distanceToSqr(sourceX, sourceY, sourceZ);
                    if (distanceSquared < closestRangeSquared && (predicate == null || predicate.test(player))) {
                        closest = player;
                        closestRangeSquared = distanceSquared;
                    }
                }

                return closest;
            }


            public final net.minecraft.server.level.ServerPlayer getNearestPlayer(@Nullable Entity source, double sourceX, double sourceY,
                                                                                  double sourceZ, double maxRange, @Nullable Predicate<Entity> predicate) {
                LevelChunk chunk;
                if (maxRange < 0.0 || maxRange >= net.minecraft.server.level.ChunkMap.GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE ||
                    (chunk = (LevelChunk)this.getChunkIfLoadedImmediately(Mth.floor(sourceX) >> 4, Mth.floor(sourceZ) >> 4)) == null) {
                    return this.getNearestPlayerSlow(source, sourceX, sourceY, sourceZ, maxRange, predicate);
                }

                return chunk.findNearestPlayer(sourceX, sourceY, sourceZ, maxRange, predicate);
            }

            @Override
            public @Nullable Player getNearestPlayer(double d0, double d1, double d2, double d3, @Nullable Predicate<Entity> predicate) {
                return this.getNearestPlayer(null, d0, d1, d2, d3, predicate);
            }
            // Paper end - optimise checkDespawn

        """);
    }

    public static void addRayTracing(final Source source) {
        source.insert("before Level/isInWorldBounds(BlockPos)", """
            // Paper start - Broken down method of raytracing for EntityLiving#hasLineOfSight, replaces BlockGetter#clip(CollisionContext)
            public net.minecraft.world.phys.BlockHitResult.Type clipDirect(Vec3 start, Vec3 end, net.minecraft.world.phys.shapes.CollisionContext context) {
                // most of this code comes from BlockGetter#clip(CollisionContext, BiFunction, Function), but removes the needless functions
                if (start.equals(end)) {
                    return net.minecraft.world.phys.BlockHitResult.Type.MISS;
                }

                final double endX = Mth.lerp(-1.0E-7D, end.x, start.x);
                final double endY = Mth.lerp(-1.0E-7D, end.y, start.y);
                final double endZ = Mth.lerp(-1.0E-7D, end.z, start.z);

                final double startX = Mth.lerp(-1.0E-7D, start.x, end.x);
                final double startY = Mth.lerp(-1.0E-7D, start.y, end.y);
                final double startZ = Mth.lerp(-1.0E-7D, start.z, end.z);

                int currentX = Mth.floor(startX);
                int currentY = Mth.floor(startY);
                int currentZ = Mth.floor(startZ);

                final BlockPos.MutableBlockPos currentBlock = new BlockPos.MutableBlockPos(currentX, currentY, currentZ);

                LevelChunk chunk = this.getChunkIfLoaded(currentBlock);
                if (chunk == null) {
                    return net.minecraft.world.phys.BlockHitResult.Type.MISS;
                }

                final net.minecraft.world.phys.BlockHitResult.Type initialCheck = this.clipDirect(start, end, currentBlock, chunk.getBlockState(currentBlock), context);
                if (initialCheck != null) {
                    return initialCheck;
                }

                final double diffX = endX - startX;
                final double diffY = endY - startY;
                final double diffZ = endZ - startZ;

                final int xDirection = Mth.sign(diffX);
                final int yDirection = Mth.sign(diffY);
                final int zDirection = Mth.sign(diffZ);

                final double normalizedX = xDirection == 0 ? Double.MAX_VALUE : (double) xDirection / diffX;
                final double normalizedY = yDirection == 0 ? Double.MAX_VALUE : (double) yDirection / diffY;
                final double normalizedZ = zDirection == 0 ? Double.MAX_VALUE : (double) zDirection / diffZ;

                double normalizedXDirection = normalizedX * (xDirection > 0 ? 1.0D - Mth.frac(startX) : Mth.frac(startX));
                double normalizedYDirection = normalizedY * (yDirection > 0 ? 1.0D - Mth.frac(startY) : Mth.frac(startY));
                double normalizedZDirection = normalizedZ * (zDirection > 0 ? 1.0D - Mth.frac(startZ) : Mth.frac(startZ));

                net.minecraft.world.phys.BlockHitResult.Type result;

                do {
                    if (normalizedXDirection > 1.0D && normalizedYDirection > 1.0D && normalizedZDirection > 1.0D) {
                        return net.minecraft.world.phys.BlockHitResult.Type.MISS;
                    }

                    if (normalizedXDirection < normalizedYDirection) {
                        if (normalizedXDirection < normalizedZDirection) {
                            currentX += xDirection;
                            normalizedXDirection += normalizedX;
                        } else {
                            currentZ += zDirection;
                            normalizedZDirection += normalizedZ;
                        }
                    } else if (normalizedYDirection < normalizedZDirection) {
                        currentY += yDirection;
                        normalizedYDirection += normalizedY;
                    } else {
                        currentZ += zDirection;
                        normalizedZDirection += normalizedZ;
                    }

                    currentBlock.set(currentX, currentY, currentZ);
                    if (chunk.getPos().x != currentBlock.getX() >> 4 || chunk.getPos().z != currentBlock.getZ() >> 4) {
                        chunk = this.getChunkIfLoaded(currentBlock);
                        if (chunk == null) {
                            return net.minecraft.world.phys.BlockHitResult.Type.MISS;
                        }
                    }
                    result = this.clipDirect(start, end, currentBlock, chunk.getBlockState(currentBlock), context);
                } while (result == null);

                return result;
            }
            // Paper end

        """);
    }
}
