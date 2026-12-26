package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrudeIncrementalIntIdentityHashBiMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CrudeIncrementalIntIdentityHashBiMap/size", """
            private java.util.BitSet usedIds; // Paper
        """);
        source.insert("tail CrudeIncrementalIntIdentityHashBiMap/<init>(int)", """
                this.usedIds = new java.util.BitSet(); // Paper
        """);
        source.insert("head CrudeIncrementalIntIdentityHashBiMap/nextId()", """
                /* // Paper start
        """);
        source.insert("after CrudeIncrementalIntIdentityHashBiMap/nextId()/while_loop", """
                */
                this.nextId = this.usedIds.nextClearBit(0);
                // Paper end
        """);
        source.insert("after CrudeIncrementalIntIdentityHashBiMap/grow(int)/access size", """
                this.usedIds.clear(); // Paper
        """);
        source.insert("after CrudeIncrementalIntIdentityHashBiMap/addMapping(K, int)/access byId", """
                this.usedIds.set(id); // Paper
        """);
        source.insert("tail CrudeIncrementalIntIdentityHashBiMap/clear()", """
                this.usedIds.clear(); // Paper
        """);
    }
}
