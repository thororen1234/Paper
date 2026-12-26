package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IndirectMerger implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after IndirectMerger/resultLength", """
            // Paper start
            private static final int[] INFINITE_B_1 = {1, 1};
            private static final int[] INFINITE_B_0 = {0, 0};
            private static final int[] INFINITE_C = {0, 1};
            // Paper end
        """);
        source.insert("after IndirectMerger/<init>(DoubleList, DoubleList, boolean, boolean)/capacity", """
                // Paper start - optimize common path of infinity doublelist
                double tail = first.getDouble(firstSize - 1);
                double head = first.getDouble(0);
                if (head == Double.NEGATIVE_INFINITY && tail == Double.POSITIVE_INFINITY && !firstOnlyMatters && !secondOnlyMatters && (firstSize == 2 || firstSize == 4)) {
                    this.result = second.toDoubleArray();
                    this.resultLength = second.size();
                    if (firstSize == 2) {
                        this.firstIndices = INFINITE_B_0;
                    } else {
                        this.firstIndices = INFINITE_B_1;
                    }
                    this.secondIndices = INFINITE_C;
                    return;
                }
                // Paper end
        """);
    }
}
