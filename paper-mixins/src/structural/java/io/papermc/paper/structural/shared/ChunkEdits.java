package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ChunkEdits {

    private ChunkEdits() {
    }

    public static void countEntities(final Source source) {
        source.insert("before Chunk/a(Class<? extends T>, AxisAlignedBB, List<T>, Predicate<? super T>)/k", """
                // Paper start
                int[] counts;
                if (EntityItem.class.isAssignableFrom(oclass)) {
                    counts = itemCounts;
                } else if (IInventory.class.isAssignableFrom(oclass)) {
                    counts = inventoryEntityCounts;
                } else {
                    counts = null;
                }
                // Paper end
        """);
    }
}
