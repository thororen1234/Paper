package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VoxelShapeSpliterator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access MathHelper", """
        import net.minecraft.server.MCUtil;
        import net.minecraft.server.level.EntityPlayer;
        import net.minecraft.server.level.RegionLimitedWorldAccess;
        """);
        source.replace("after VoxelShapeSpliterator/annotation", "after VoxelShapeSpliterator/a", """
            private final Entity a; final Entity getEntity() { return this.a; } // Paper - OBFHELPER
        """);
        source.replace("after VoxelShapeSpliterator/d", "after VoxelShapeSpliterator/e", """
            private final BlockPosition.MutableBlockPosition e; final BlockPosition.MutableBlockPosition getMutablePos() { return this.e; } // Paper - OBFHELPER
        """);
        source.replace("after VoxelShapeSpliterator/f", "after VoxelShapeSpliterator/g", """
            private final ICollisionAccess g; final ICollisionAccess getCollisionAccess() { return this.g; } // Paper - OBFHELPER
        """);
        source.replace("before VoxelShapeSpliterator/a(Consumer<? super VoxelShape>)/i", "after VoxelShapeSpliterator/a(Consumer<? super VoxelShape>)/k", """
                        int i = this.d.b(); final int x = i;
                        int j = this.d.c(); final int y = j;
                        int k = this.d.d(); final int z = k;
        """);
        source.replace("VoxelShapeSpliterator/a(Consumer<? super VoxelShape>)/iblockaccess", """
                        // Paper start - ensure we don't load chunks
                        Entity entity = this.getEntity();
                        BlockPosition.MutableBlockPosition blockposition_mutableblockposition = this.getMutablePos();
                        boolean far = entity != null && MCUtil.distanceSq(entity.locX(), y, entity.locZ(), x, y, z) > 14;
                        blockposition_mutableblockposition.setValues(x, y, z);
        """);
        source.replace("VoxelShapeSpliterator/a(Consumer<? super VoxelShape>)/null_literal", """
                        boolean isRegionLimited = this.getCollisionAccess() instanceof RegionLimitedWorldAccess;
                        IBlockData iblockdata = isRegionLimited ? Blocks.VOID_AIR.getBlockData() : ((!far && entity instanceof EntityPlayer) || (entity != null && entity.collisionLoadChunks)
                            ? this.getCollisionAccess().getType(blockposition_mutableblockposition)
                            : this.getCollisionAccess().getTypeIfLoaded(blockposition_mutableblockposition)
                        );

                        if (iblockdata == null) {
                            if (!(entity instanceof EntityPlayer) || entity.world.paperConfig.preventMovingIntoUnloadedChunks) {
                                VoxelShape voxelshape3 = VoxelShapes.of(far ? entity.getBoundingBox() : new AxisAlignedBB(new BlockPosition(x, y, z)));
                                consumer.accept(voxelshape3);
                                return true;
                            }
        """);
        source.replace("after VoxelShapeSpliterator/a(Consumer<? super VoxelShape>)/if [3/7]", "after VoxelShapeSpliterator/a(Consumer<? super VoxelShape>)/iblockdata", """
                        // Paper - moved up
                        // Paper end
        """);
        source.replace("before VoxelShapeSpliterator/b(Consumer<? super VoxelShape>)/call c", "after VoxelShapeSpliterator/b(Consumer<? super VoxelShape>)/call accept", """
                    // Paper start
                    if (worldborder.isInBounds(axisalignedbb.shrink(1.0E-7D)) && !worldborder.isInBounds(axisalignedbb.grow(1.0E-7D))) {
                        consumer.accept(worldborder.asVoxelShape());
                    // Paper end
        """);
    }
}
