package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CollisionSpliterator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CollisionSpliterator/collisionCheck(Consumer<? super VoxelShape>)/i", "after CollisionSpliterator/collisionCheck(Consumer<? super VoxelShape>)/k", """
                        int i = this.cursor.nextX(); final int x = i;
                        int j = this.cursor.nextY(); final int y = j;
                        int k = this.cursor.nextZ(); final int z = k;
        """);
        source.replace("before CollisionSpliterator/collisionCheck(Consumer<? super VoxelShape>)/blockGetter", "after CollisionSpliterator/collisionCheck(Consumer<? super VoxelShape>)/null_literal", """
                        // Paper start - ensure we don't load chunks
                        boolean far = this.source != null && net.minecraft.server.MCUtil.distanceSq(this.source.getX(), y, this.source.getZ(), x, y, z) > 14;
                        this.pos.set(x, y, z);

                        BlockState blockState;
                        if (this.collisionGetter instanceof net.minecraft.server.level.WorldGenRegion) {
                           BlockGetter blockGetter = this.getChunk(x, z);
                           if (blockGetter == null) {
                               continue;
                           }
                           blockState = blockGetter.getBlockState(this.pos);
                        } else if ((!far && this.source instanceof net.minecraft.server.level.ServerPlayer) || (this.source != null && this.source.collisionLoadChunks)) {
                            blockState = this.collisionGetter.getBlockState(this.pos);
                        } else {
                            blockState = this.collisionGetter.getTypeIfLoaded(this.pos);
                        }

                        if (blockState == null) {
                            if (!(this.source instanceof net.minecraft.server.level.ServerPlayer) || this.source.level.paperConfig.preventMovingIntoUnloadedChunks) {
                                VoxelShape voxelshape3 = Shapes.create(far ? this.source.getBoundingBox() : new AABB(new BlockPos(x, y, z)));
                                action.accept(voxelshape3);
                                return true;
                            }
        """);
        source.insert("after CollisionSpliterator/collisionCheck(Consumer<? super VoxelShape>)/if [3/7]", """
                        // Paper - moved up
                        // Paper end
        """);
        source.replace("before CollisionSpliterator/collisionCheck(Consumer<? super VoxelShape>)/call set", "before CollisionSpliterator/collisionCheck(Consumer<? super VoxelShape>)/call is", "");
        source.replace("CollisionSpliterator/collisionCheck(Consumer<? super VoxelShape>)/plus", """
                            if (!io.papermc.paper.util.CollisionUtil.voxelShapeIntersect(this.box, (double)i, (double)j, (double)k, (double)i + 1.0D, (double)j + 1.0D, (double)k + 1.0D)) { // Paper - keep vanilla behavior for voxelshape intersection - See comment in CollisionUtil
        """);
        source.replace("before CollisionSpliterator/worldBorderCheck(Consumer<? super VoxelShape>)/voxelShape", "after CollisionSpliterator/worldBorderCheck(Consumer<? super VoxelShape>)/call accept", """
                    // Paper start
                    if (worldBorder.isWithinBounds(aABB.deflate(1.0E-7D)) && !worldBorder.isWithinBounds(aABB.inflate(1.0E-7D))) {
                        action.accept(worldBorder.getCollisionShape());
                        // Paper end
        """);
    }
}
