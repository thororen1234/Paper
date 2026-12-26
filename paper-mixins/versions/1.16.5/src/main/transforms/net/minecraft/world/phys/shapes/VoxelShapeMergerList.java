package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VoxelShapeMergerList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VoxelShapeMergerList/a", """
            private final DoubleList a; // Paper
        """);
        source.insert("after VoxelShapeMergerList/c", """

            // Paper start
            private static final IntArrayList INFINITE_B_1 = new IntArrayList(new int[]{1, 1});
            private static final IntArrayList INFINITE_B_0 = new IntArrayList(new int[]{0, 0});
            private static final IntArrayList INFINITE_C = new IntArrayList(new int[]{0, 1});
            // Paper end
        """);
        source.insert("after VoxelShapeMergerList/<init>(DoubleList, DoubleList, boolean, boolean)/i1", """

                // Paper start - optimize common path of infinity doublelist
                int size = doublelist.size();
                double tail = doublelist.getDouble(size - 1);
                double head = doublelist.getDouble(0);
                if (head == Double.NEGATIVE_INFINITY && tail == Double.POSITIVE_INFINITY && !flag && !flag1 && (size == 2 || size == 4)) {
                    this.a = doublelist1;
                    if (size == 2) {
                        this.b = INFINITE_B_0;
                    } else {
                        this.b = INFINITE_B_1;
                    }
                    this.c = INFINITE_C;
                    return;
                }
                // Paper end
        """);
        source.replace("after VoxelShapeMergerList/<init>(DoubleList, DoubleList, boolean, boolean)/not_equal_to", "head VoxelShapeMergerList/<init>(DoubleList, DoubleList, boolean, boolean)/block [6/7]", """
                        if (!(d0 >= d1 - 1.0E-7D)) { // Paper - decompile error - welcome to hell
        """);
    }
}
