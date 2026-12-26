package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VoxelShapes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VoxelShapes/a()", """
            public static final VoxelShape empty() {return a();} // Paper - OBFHELPER
        """);
        source.insert("before VoxelShapes/b()", """
            public static final VoxelShape fullCube() {return b();} // Paper - OBFHELPER
        """);
        source.insert("before VoxelShapes/a(AxisAlignedBB)", """
            public static final VoxelShape of(AxisAlignedBB axisAlignedbb) { return VoxelShapes.a(axisAlignedbb); } // Paper - OBFHELPER
        """);
        source.insert("before VoxelShapes/c(VoxelShape, VoxelShape, OperatorBoolean)", """
            public static final boolean applyOperation(VoxelShape voxelshape, VoxelShape voxelshape1, OperatorBoolean operatorboolean) { return VoxelShapes.c(voxelshape, voxelshape1, operatorboolean); } // Paper - OBFHELPER
        """);
        source.replace("VoxelShapes/a(AxisAlignedBB, IWorldReader, double, VoxelShapeCollision, EnumAxisCycle, Stream<VoxelShape>)/iblockdata", """
                                        IBlockData iblockdata = iworldreader.getTypeIfLoaded(blockposition_mutableblockposition); // Paper
                                        if (iblockdata == null) return 0.0D; // Paper
        """);
        source.replace("before VoxelShapes/a(AxisAlignedBB, IWorldReader, double, VoxelShapeCollision, EnumAxisCycle, Stream<VoxelShape>)/not_equal_to", "before VoxelShapes/a(AxisAlignedBB, IWorldReader, double, VoxelShapeCollision, EnumAxisCycle, Stream<VoxelShape>)/type_cast", """
                                        if (!iblockdata.isAir() && (k2 != 1 || iblockdata.d()) && (k2 != 2 || iblockdata.a(Blocks.MOVING_PISTON))) { // Paper
        """);
        source.replace("head VoxelShapes/a(int, DoubleList, DoubleList, boolean, boolean)", "after VoxelShapes/a(int, DoubleList, DoubleList, boolean, boolean)/i", """
            private static VoxelShapeMerger a(int i, DoubleList doublelist, DoubleList doublelist1, boolean flag, boolean flag1) { // Paper - private
                // Paper start - fast track the most common scenario
                // doublelist is usually a DoubleArrayList with Infinite head/tails that falls to the final else clause
                // This is actually the most common path, so jump to it straight away
                if (doublelist.getDouble(0) == Double.NEGATIVE_INFINITY && doublelist.getDouble(doublelist.size() - 1) == Double.POSITIVE_INFINITY) {
                    return new VoxelShapeMergerList(doublelist, doublelist1, flag, flag1);
                }
                // Split out rest to hopefully inline the above
                return lessCommonMerge(i, doublelist, doublelist1, flag, flag1);
            }

            private static VoxelShapeMerger lessCommonMerge(int i, DoubleList doublelist, DoubleList doublelist1, boolean flag, boolean flag1) {
        """);
        source.insert("after VoxelShapes/a(int, DoubleList, DoubleList, boolean, boolean)/k", """
                // Paper note - Rewrite below as optimized order if instead of nasty ternary
        """);
        source.replace("before VoxelShapes/a(int, DoubleList, DoubleList, boolean, boolean)/equal_to", "tail VoxelShapes/a(int, DoubleList, DoubleList, boolean, boolean)", """
                // Identical happens more often than Disjoint
                if (j == k && Objects.equals(doublelist, doublelist1)) {
                    if (doublelist instanceof VoxelShapeMergerIdentical) {
                        return (VoxelShapeMerger) doublelist;
                    } else if (doublelist1 instanceof VoxelShapeMergerIdentical) {
                        return (VoxelShapeMerger) doublelist1;
                    }
                    return new VoxelShapeMergerIdentical(doublelist);
                } else if (doublelist.getDouble(j) < doublelist1.getDouble(0) - 1.0E-07) {
                    return new VoxelShapeMergerDisjoint(doublelist, doublelist1, false);
                } else if (doublelist1.getDouble(k) < doublelist.getDouble(0) - 1.0E-07) {
                    return new VoxelShapeMergerDisjoint(doublelist1, doublelist, true);
                } else {
                    return new VoxelShapeMergerList(doublelist, doublelist1, flag, flag1);
                }
                // Paper end
        """);
    }
}
