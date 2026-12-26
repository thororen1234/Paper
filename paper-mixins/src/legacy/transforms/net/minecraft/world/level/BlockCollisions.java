package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCollisions implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockCollisions/computeNext()/i", "after BlockCollisions/computeNext()/k", """
                    int i = this.cursor.nextX(); final int x = i; // Paper - OBFHELPER
                    int j = this.cursor.nextY(); final int y = j; // Paper - OBFHELPER
                    int k = this.cursor.nextZ(); final int z = k; // Paper - OBFHELPER
        """);
        source.replace("before BlockCollisions/computeNext()/blockGetter", "after BlockCollisions/computeNext()/call is", """
                        // Paper start - ensure we don't load chunks
                        // BlockGetter blockGetter = this.getChunk(i, k);
                        if (true) {
                            final @Nullable Entity source = this.context instanceof net.minecraft.world.phys.shapes.EntityCollisionContext entityContext ? entityContext.getEntity() : null;
                            boolean far = source != null && io.papermc.paper.util.MCUtil.distanceSq(source.getX(), y, source.getZ(), x, y, z) > 14;
                            this.pos.set(x, y, z);
                            BlockState blockState;
                            if (this.collisionGetter instanceof net.minecraft.server.level.WorldGenRegion) {
                                BlockGetter blockGetter = this.getChunk(x, z);
                                if (blockGetter == null) {
                                   continue;
                                }
                                blockState = blockGetter.getBlockState(this.pos);
                            } else if ((!far && source instanceof net.minecraft.server.level.ServerPlayer) || (source != null && source.collisionLoadChunks)) {
                                blockState = this.collisionGetter.getBlockState(this.pos);
                            } else {
                                blockState = this.collisionGetter.getBlockStateIfLoaded(this.pos);
                            }
                            if (blockState == null) {
                                if (!(source instanceof net.minecraft.server.level.ServerPlayer) || source.level().paperConfig().chunks.preventMovingIntoUnloadedChunks) {
                                    return this.resultProvider.apply(new BlockPos.MutableBlockPos(x, y, z), Shapes.create(far ? source.getBoundingBox() : new AABB(new BlockPos(x, y, z))));
                                }
                                continue;
                            }
                            if (/*(!this.onlySuffocatingBlocks || blockState.isSuffocating(blockGetter, this.pos)) &&*/ (l != 1 || blockState.hasLargeCollisionShape()) && (l != 2 || blockState.is(Blocks.MOVING_PISTON))) { // Paper - onlySuffocatingBlocks is only true on the client, so we don't care about it here
                                // Paper end
        """);
        //? if < 1.21.1 {
        /*source.replace("BlockCollisions/computeNext()/plus", """
                                    if (io.papermc.paper.util.CollisionUtil.voxelShapeIntersect(this.box, i, j, k, i + 1.0, j + 1.0, k + 1.0)) { // Paper - keep vanilla behavior for voxelshape intersection - See comment in CollisionUtil
        """);
        *///?}
    }
}
