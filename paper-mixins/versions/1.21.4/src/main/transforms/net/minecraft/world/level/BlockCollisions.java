package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCollisions implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockCollisions/computeNext()/i", "after BlockCollisions/computeNext()/i2", """
                    int i = this.cursor.nextX(); final int x = i; // Paper - OBFHELPER
                    int i1 = this.cursor.nextY(); final int y = i1; // Paper - OBFHELPER
                    int i2 = this.cursor.nextZ(); final int z = i2; // Paper - OBFHELPER
        """);
        source.replace("before BlockCollisions/computeNext()/chunk", "after BlockCollisions/computeNext()/call isSuffocating", """
                        // Paper start - ensure we don't load chunks
                        // BlockGetter blockGetter = this.getChunk(i, k);
                        if (true) {
                            @Nullable final Entity source = this.context instanceof net.minecraft.world.phys.shapes.EntityCollisionContext entityContext ? entityContext.getEntity() : null;
                            final boolean far = source != null && io.papermc.paper.util.MCUtil.distanceSq(source.getX(), y, source.getZ(), x, y, z) > 14;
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
                            if (true // onlySuffocatingBlocks is only true on the client, so we don't care about it here
                            // Paper end - ensure we don't load chunks
        """);
    }
}
