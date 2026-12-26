package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IWorldReader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Collections", """
        import java.util.ArrayList; // Paper
        """);
        source.insert("before access Set", """
        import java.util.List; // Paper
        """);
        source.insert("head IWorldReader/getLightLevel(BlockPosition, int)", """
            // Paper start
            default @Nullable
            IBlockData getTypeIfLoaded(BlockPosition var1) {
                return isLoaded(var1) ? getType(var1) : null;
            }

            default @Nullable
            Block getBlockIfLoaded(BlockPosition var1) {
                return isLoaded(var1) ? getType(var1).getBlock() : null;
            }

            default @Nullable
            Material getMaterialIfLoaded(BlockPosition var1) {
                return isLoaded(var1) ? getType(var1).getMaterial() : null;
            }
            // Paper end
        """);
        source.insert("before IWorldReader/a(VoxelShape, VoxelShape, boolean)", """
            // Paper start - Use list instead of stream
        """);
        source.insert("head IWorldReader/a(VoxelShape, VoxelShape, boolean)", """
                return a_list(voxelshape, voxelshape1, flag).stream();
            }

            default List<VoxelShape> a_list(VoxelShape voxelshape, VoxelShape voxelshape1, boolean flag) {
                // Paper end
        """);
        source.replace("before IWorldReader/a(VoxelShape, VoxelShape, boolean)/predicate", "before IWorldReader/a(VoxelShape, VoxelShape, boolean)/k1", """

                // Paper start - Use list instead of stream
                List<VoxelShape> voxels = new ArrayList<>();

                Iterable<BlockPosition.MutableBlockPosition> blockPosIterable = BlockPosition.MutableBlockPosition.b(i, k, i1, j - 1, l - 1, j1 - 1);
                for (BlockPosition.MutableBlockPosition blockposition_mutableblockposition : blockPosIterable) {
                    // Paper end
        """);
        source.insert("before IWorldReader/a(VoxelShape, VoxelShape, boolean)/call isLoaded", """
                    // Paper start - changes throughout this block to rid it of streams
                    VoxelShape shape;

        """);
        source.replace("after IWorldReader/a(VoxelShape, VoxelShape, boolean)/call isLoaded", "before IWorldReader/a(VoxelShape, VoxelShape, boolean)/use flag", "");
        source.replace("after IWorldReader/a(VoxelShape, VoxelShape, boolean)/use flag", "tail IWorldReader/a(VoxelShape, VoxelShape, boolean)/block [5/11]", """
                            shape = VoxelShapes.b();
        """);
        source.replace("IWorldReader/a(VoxelShape, VoxelShape, boolean)/call getType", """
                            shape = this.getType(blockposition_mutableblockposition).getCollisionShape(this, blockposition_mutableblockposition);
        """);
        source.replace("before IWorldReader/a(VoxelShape, VoxelShape, boolean)/use voxelshape3", "head IWorldReader/a(VoxelShape, VoxelShape, boolean)/block [8/11]", """
                        if (VoxelShapes.c(voxelshape3, shape, OperatorBoolean.AND)) {
                            shape = VoxelShapes.a();
                        } else if (shape == VoxelShapes.b()) {
        """);
        source.replace("after IWorldReader/a(VoxelShape, VoxelShape, boolean)/minus [9/9]", "tail IWorldReader/a(VoxelShape, VoxelShape, boolean)/block [8/11]", """
                            shape = VoxelShapes.a();
        """);
        source.replace("head IWorldReader/a(VoxelShape, VoxelShape, boolean)/block [9/11]", "tail IWorldReader/a(VoxelShape, VoxelShape, boolean)/block [9/11]", """
                            shape = shape.a((double) k1, (double) l1, (double) i2);
        """);
        source.replace("after IWorldReader/a(VoxelShape, VoxelShape, boolean)/block [4/11]", "tail IWorldReader/a(VoxelShape, VoxelShape, boolean)/block [10/11]", """
                        shape = VoxelShapes.a();
        """);
        source.replace("after IWorldReader/a(VoxelShape, VoxelShape, boolean)/if [1/3]", "after IWorldReader/a(VoxelShape, VoxelShape, boolean)/stream", "");
        source.replace("before IWorldReader/a(VoxelShape, VoxelShape, boolean)/call limit", "tail IWorldReader/a(VoxelShape, VoxelShape, boolean)", """
                    if (!shape.isEmpty() && VoxelShapes.c(voxelshape, shape, OperatorBoolean.AND)) {
                        voxels.add(shape);
                    }
                }

                VoxelShapeWorldRegion worldShape = new VoxelShapeWorldRegion(voxelshapebitset, i, k, i1);
                if (!worldShape.isEmpty() && VoxelShapes.c(voxelshape, worldShape, OperatorBoolean.AND)) {
                    voxels.add(worldShape);
                }

                return voxels;
                // Paper end
        """);
        source.insert("before IWorldReader/a(Entity, AxisAlignedBB, double, double, double)", """
            // Paper start - Use lists instead of streams
        """);
        source.replace("head IWorldReader/a(Entity, AxisAlignedBB, double, double, double)", "tail IWorldReader/a(Entity, AxisAlignedBB, double, double, double)", """
                return a_list(entity, axisalignedbb, d0, d1, d2).stream();
        """);
        source.insert("before IWorldReader/a(Entity, AxisAlignedBB, Set<Entity>, double, double, double)", """
            default List<VoxelShape> a_list(@Nullable Entity entity, AxisAlignedBB axisalignedbb, double d0, double d1, double d2) {
                return this.a_list(entity, axisalignedbb, Collections.emptySet(), d0, d1, d2);
                // Paper end
            }

            // Paper start - Use lists instead of streams
        """);
        source.insert("head IWorldReader/a(Entity, AxisAlignedBB, Set<Entity>, double, double, double)", """
                return a_list(entity, axisalignedbb, set, d0, d1, d2).stream();
            }
            default List<VoxelShape> a_list(@Nullable Entity entity, AxisAlignedBB axisalignedbb, Set<Entity> set, double d0, double d1, double d2) {
                // Paper end
        """);
        source.replace("before IWorldReader/a(Entity, AxisAlignedBB, Set<Entity>, double, double, double)/return", "tail IWorldReader/a(Entity, AxisAlignedBB, Set<Entity>, double, double, double)", """
                return this.a_list(entity, voxelshape2, voxelshape, set); // Paper - use list impl
        """);
        source.insert("before IWorldReader/b(Entity, AxisAlignedBB)", """
            // Paper start - Use lists instead of streams
        """);
        source.replace("head IWorldReader/b(Entity, AxisAlignedBB)", "tail IWorldReader/b(Entity, AxisAlignedBB)", """
                return b_list(entity, axisalignedbb).stream();
        """);
        source.insert("before IWorldReader/a(Entity, VoxelShape, VoxelShape, Set<Entity>)", """
            default List<VoxelShape> b_list(@Nullable Entity entity, AxisAlignedBB axisalignedbb) {
                return this.a_list(entity, VoxelShapes.a(axisalignedbb), VoxelShapes.a(), Collections.emptySet());
                // Paper end
            }

            // Paper start - Use lists instead of streams
        """);
        source.insert("head IWorldReader/a(Entity, VoxelShape, VoxelShape, Set<Entity>)", """
                return this.a_list(entity, voxelshape, voxelshape1, set).stream();
            }

            default List<VoxelShape> a_list(@Nullable Entity entity, VoxelShape voxelshape, VoxelShape voxelshape1, Set<Entity> set) {
                // Paper end
        """);
        source.replace("before IWorldReader/a(Entity, VoxelShape, VoxelShape, Set<Entity>)/return", "tail IWorldReader/a(Entity, VoxelShape, VoxelShape, Set<Entity>)", """
                return this.a_list(voxelshape, voxelshape1, flag1); // Paper - use list impl
        """);
        source.replace("head IWorldReader/a(Entity, AxisAlignedBB, Set<Entity>)", "tail IWorldReader/a(Entity, AxisAlignedBB, Set<Entity>)", """
                // Paper start - use lists instead of streams
                for (VoxelShape shape : this.a_list(entity, VoxelShapes.a(axisalignedbb), VoxelShapes.a(), set)) {
                    if (!shape.isEmpty()) return false;
                }
                return true;
                // Paper end
        """);
    }
}
