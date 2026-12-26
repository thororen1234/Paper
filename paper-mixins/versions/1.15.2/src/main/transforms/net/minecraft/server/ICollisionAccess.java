package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ICollisionAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ICollisionAccess/a(Entity, AxisAlignedBB, Set<Entity>)", "tail ICollisionAccess/a(Entity, AxisAlignedBB, Set<Entity>)", """
                try { if (entity != null) entity.collisionLoadChunks = true; // Paper
                // Paper start - reduce stream usage
                java.util.List<VoxelShape> blockCollisions = getBlockCollision(entity, axisalignedbb, true);
                for (int i = 0; i < blockCollisions.size(); i++) {
                    VoxelShape blockCollision = blockCollisions.get(i);
                    if (!blockCollision.isEmpty()) {
                        return false;
                    }
                }
                return getEntityCollisions(entity, axisalignedbb, set, true).isEmpty();
                // Paper end
                } finally { if (entity != null) entity.collisionLoadChunks = false; } // Paper
        """);
        source.insert("before ICollisionAccess/b(Entity, AxisAlignedBB, Set<Entity>)", """
            default java.util.List<VoxelShape> getEntityCollisions(@Nullable Entity entity, AxisAlignedBB axisalignedbb, Set<Entity> set, boolean returnFast) { return java.util.Collections.emptyList(); } // Paper
        """);
        source.replace("head ICollisionAccess/c(Entity, AxisAlignedBB, Set<Entity>)", "tail ICollisionAccess/c(Entity, AxisAlignedBB, Set<Entity>)", """
                // Paper start - reduce stream usage
                java.util.List<VoxelShape> blockCollisions = getBlockCollision(entity, axisalignedbb, false);
                java.util.List<VoxelShape> entityCollisions = getEntityCollisions(entity, axisalignedbb, set, false);
                return Stream.concat(blockCollisions.stream(), entityCollisions.stream());
                // Paper end
        """);
        source.insert("head ICollisionAccess/b(Entity, AxisAlignedBB)", """
                // Paper start - reduce stream usage
                java.util.List<VoxelShape> collision = getBlockCollision(entity, axisalignedbb, false);
                return !collision.isEmpty() ? collision.stream() : Stream.empty();
            }

            default java.util.List<VoxelShape> getBlockCollision(@Nullable final Entity entity, AxisAlignedBB axisalignedbb, boolean returnFast) {
                // Paper end
        """);
        source.replace("before ICollisionAccess/b(Entity, AxisAlignedBB)/return", "after ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/flag1", """
                // Paper start - reduce stream usage (this part done by Aikar)
                java.util.List<VoxelShape> collisions = new java.util.ArrayList<>();
                if (true) {//return StreamSupport.stream(new AbstractSpliterator<VoxelShape>(Long.MAX_VALUE, 1280) {
                    if (true) { //public boolean tryAdvance(Consumer<? super VoxelShape> consumer) {*/ // Paper
                        if (entity != null) {
                            // Paper end
                            //VoxelShape voxelshape1 = ICollisionAccess.this.getWorldBorder().a(); // Paper - only make if collides
                            boolean flag = !ICollisionAccess.this.getWorldBorder().isInBounds(entity.getBoundingBox().shrink(1.0E-7D)); // Paper
                            boolean flag1 = !ICollisionAccess.this.getWorldBorder().isInBounds(entity.getBoundingBox().g(1.0E-7D)); // Paper
        """);
        source.replace("after ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/use flag", "tail ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/block [3/8]", """
                                collisions.add(ICollisionAccess.this.getWorldBorder().a());// Paper
                                if (returnFast) return collisions;
        """);
        source.replace("before ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/k1", "after ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/i2", """
                            int k1 = cursorposition.b();int x = k1; // Paper
                            int l1 = cursorposition.c();int y = l1; // Paper
                            int i2 = cursorposition.d();int z = i2; // Paper
        """);
        source.replace("before ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/k2", "after ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/iblockaccess", """
                                // Paper start - ensure we don't load chunks
                                //int k2 = k1 >> 4;
                                //int l2 = i2 >> 4;
                                boolean far = entity != null && MCUtil.distanceSq(entity.locX(), y, entity.locZ(), x, y, z) > 14;
                                blockposition_mutableblockposition.setValues(x, y, z);
        """);
        source.replace("before ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/null_literal", "after ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/iblockdata", """
                                boolean isRegionLimited = ICollisionAccess.this instanceof RegionLimitedWorldAccess;
                                IBlockData iblockdata = isRegionLimited ? Blocks.VOID_AIR.getBlockData() : ((!far && entity instanceof EntityPlayer) || (entity != null && entity.collisionLoadChunks)
                                    ? ICollisionAccess.this.getType(blockposition_mutableblockposition)
                                    : ICollisionAccess.this.getTypeIfLoaded(blockposition_mutableblockposition)
                                );
                                if (iblockdata == null) {
                                    if (!(entity instanceof EntityPlayer) || entity.world.paperConfig.preventMovingIntoUnloadedChunks) {
                                        collisions.add(VoxelShapes.of(far ? entity.getBoundingBox() : new AxisAlignedBB(new BlockPosition(x, y, z))));
                                        if (returnFast) return collisions;
                                    }
                                } else {
                                    //blockposition_mutableblockposition.d(k1, l1, i2); // moved up
                                    //IBlockData iblockdata = iblockaccess.getType(blockposition_mutableblockposition); // moved up
                                    // Paper end
        """);
        source.replace("ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/call f", """
                                    if (!iblockdata.isAir() && (j2 != 1 || iblockdata.f()) && (j2 != 2 || iblockdata.getBlock() == Blocks.MOVING_PISTON)) { // Paper - fast track air
        """);
        source.replace("after ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/voxelshape2", "after ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/voxelshape3", "");
        source.replace("before ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/use voxelshape", "tail ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/block [8/8]", """
                                        // Paper start - Lithium Collision Optimizations
                                        if (voxelshape2 == VoxelShapes.empty()) {
                                            continue;
                                        }

                                        if (voxelshape2 == VoxelShapes.fullCube()) {
                                            if (axisalignedbb.intersects(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D)) {
                                                collisions.add(voxelshape2.offset(x, y, z));
                                                if (returnFast) return collisions;
                                            }
                                        } else {
                                            VoxelShape shape = voxelshape2.offset(x, y, z);
                                            if (VoxelShapes.applyOperation(shape, voxelshape, OperatorBoolean.AND)) {
                                                collisions.add(shape);
                                                if (returnFast) return collisions;
                                            }
                                            // Paper end
        """);
        source.replace("before ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)/return [3/3]", "tail ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous/tryAdvance(Consumer<? super VoxelShape>)", """
                        //return false; // Paper
        """);
        source.replace("tail ICollisionAccess/b(Entity, AxisAlignedBB)/anonymous", "tail ICollisionAccess/b(Entity, AxisAlignedBB)", """
                } //}, false);
                return collisions; // Paper
        """);
    }
}
