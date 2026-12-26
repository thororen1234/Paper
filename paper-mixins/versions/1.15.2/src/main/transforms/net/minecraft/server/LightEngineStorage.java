package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightEngineStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LightEngineStorage/d", "after LightEngineStorage/f", """
            protected volatile M e_visible; protected final Object visibleUpdateLock = new Object(); // Paper - diff on change, should be "visible" - force compile fail on usage change
            protected final M f; protected final M updating; // Paper - diff on change, should be "updating"
        """);
        source.replace("after LightEngineStorage/g", "after LightEngineStorage/h", """
            protected final LongSet h = new LongOpenHashSet(); LongSet dirty = h; // Paper - OBFHELPER
        """);
        source.replace("head LightEngineStorage/<init>(EnumSkyBlock, ILightAccess, M)", "after LightEngineStorage/<init>(EnumSkyBlock, ILightAccess, M)/call super", """
                super(3, 256, 256); // Paper - bump expected size of level sets to improve collisions and reduce rehashing (seen a lot of it)
        """);
        source.replace("after LightEngineStorage/<init>(EnumSkyBlock, ILightAccess, M)/access m", "tail LightEngineStorage/<init>(EnumSkyBlock, ILightAccess, M)", """
                this.f = m0; updating = m0; // Paper
                this.e_visible = m0.b(); // Paper - avoid copying light data
                this.e_visible.d(); // Paper - avoid copying light data
        """);
        source.replace("before LightEngineStorage/g(long)", "tail LightEngineStorage/g(long)", """
            protected final boolean g(long i) { // Paper - final to help inlining
                return this.updating.getUpdatingOptimized(i) != null; // Paper - inline to avoid branching
        """);
        source.replace("after LightEngineStorage/a(long, boolean)/i", "tail LightEngineStorage/a(long, boolean)", """
                // Paper start - avoid copying light data
                if (flag) {
                    return this.updating.getUpdatingOptimized(i);
                } else {
                    synchronized (this.visibleUpdateLock) {
                        return this.e_visible.lookup.apply(i);
                    }
                }
                // Paper end - avoid copying light data
        """);
        source.replace("head LightEngineStorage/a(M, long)", "after LightEngineStorage/a(M, long)/i", """
            protected final NibbleArray a(M m0, long i) { // Paper
        """);
        source.replace("head LightEngineStorage/i(long)", "after LightEngineStorage/i(long)/nibblearray", """
                // Paper start - reuse and inline math, use Optimized Updating path
                final int x = (int) (i >> 38);
                final int y = (int) ((i << 52) >> 52);
                final int z = (int) ((i << 26) >> 38);
                long j = SectionPosition.blockPosAsSectionLong(x, y, z);
                NibbleArray nibblearray = this.updating.getUpdatingOptimized(j);
                //  BUG: Sometimes returns null and crashes, try to recover, but to prevent crash just return no light.
                if (nibblearray == null) {
                    nibblearray = this.e_visible.lookup.apply(j);
                }
                if (nibblearray == null) {
                    System.err.println("Null nibble, preventing crash " + BlockPosition.fromLong(i));
                    return 0;
                }
        """);
        source.replace("before LightEngineStorage/i(long)/return", "tail LightEngineStorage/i(long)", """
                return nibblearray.a(x & 15, y & 15, z & 15); // Paper - inline operations
                // Paper end
        """);
        source.replace("head LightEngineStorage/b(long, int)", "after LightEngineStorage/b(long, int)/k", """
                // Paper start - cache part of the math done in loop below
                int x = (int) (i >> 38);
                int y = (int) ((i << 52) >> 52);
                int z = (int) ((i << 26) >> 38);
                long k = SectionPosition.blockPosAsSectionLong(x, y, z);
                // Paper end
        """);
        source.insert("after LightEngineStorage/b(long, int)/nibblearray", """
                nibblearray.a(x & 15, y & 15, z & 15, j); // Paper - use already calculated x/y/z
        """);
        source.replace("before LightEngineStorage/b(long, int)/call b", "after LightEngineStorage/b(long, int)/access h", """
                // Paper start - credit to JellySquid for a major optimization here:
                /*
                 * An extremely important optimization is made here in regards to adding items to the pending notification set. The
                 * original implementation attempts to add the coordinate of every chunk which contains a neighboring block position
                 * even though a huge number of loop iterations will simply map to block positions within the same updating chunk.
                 *
                 * Our implementation here avoids this by pre-calculating the min/max chunk coordinates so we can iterate over only
                 * the relevant chunk positions once. This reduces what would always be 27 iterations to just 1-8 iterations.
                 *
                 * @reason Use faster implementation
                 * @author JellySquid
                 */
                for (int z2 = (z - 1) >> 4; z2 <= (z + 1) >> 4; ++z2) {
                    for (int x2 = (x - 1) >> 4; x2 <= (x + 1) >> 4; ++x2) {
                        for (int y2 = (y - 1) >> 4; y2 <= (y + 1) >> 4; ++y2) {
                            this.dirty.add(SectionPosition.asLong(x2, y2, z2));
                            // Paper end
        """);
        source.replace("before LightEngineStorage/a(long, int)/call contains", "before LightEngineStorage/a(long, int)/call j", """
                    if (!this.o.remove(i)) { // Paper - remove useless contains - credit to JellySquid
                        //this.o.remove(i); // Paper
                    //} else { // Pape
        """);
        source.replace("before LightEngineStorage/a(long, int)/l", "after LightEngineStorage/a(long, int)/call e", """
                        // Paper start - reuse x/y/z and only notify valid chunks - Credit to JellySquid (See above method for notes)
                        int x = (int) (i >> 38);
                        int y = (int) ((i << 52) >> 52);
                        int z = (int) ((i << 26) >> 38);

                        for (int z2 = (z - 1) >> 4; z2 <= (z + 1) >> 4; ++z2) {
                            for (int x2 = (x - 1) >> 4; x2 <= (x + 1) >> 4; ++x2) {
                                for (int y2 = (y - 1) >> 4; y2 <= (y + 1) >> 4; ++y2) {
                                    this.dirty.add(SectionPosition.asLong(x2, y2, z2));
                                    // Paper end
        """);
        source.replace("before LightEngineStorage/j(long)/return", "tail LightEngineStorage/j(long)", """
                return nibblearray != null ? nibblearray : new NibbleArray().markPoolSafe(); // Paper
        """);
        source.replace("before LightEngineStorage/a(LightEngineLayer<?, ?>, long)/call b", "after LightEngineStorage/a(LightEngineLayer<?, ?>, long)/l", """
                    int j = (int) (i >> 42) << 4; // Paper - inline
                    int k = (int) (i << 44 >> 44) << 4; // Paper - inline
                    int l = (int) (i << 22 >> 42) << 4; // Paper - inline
        """);
        source.replace("head LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/block [3/19]", "before LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/call a [2/19]", """
                        i = longiterator.nextLong(); // Paper
        """);
        source.replace("head LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/block [7/19]", "before LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/call l", """
                        i = longiterator.nextLong(); // Paper
        """);
        source.replace("LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/objectiterator", """
                    ObjectIterator<Long2ObjectMap.Entry<NibbleArray>> objectiterator = Long2ObjectMaps.fastIterator(this.i); // Paper
        """);
        source.insert("before LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/block [8/19]", """
                    NibbleArray test = null; // Paper
                    LongSet propagating = new LongOpenHashSet(); // Paper - credit JellySquid for idea to move this up
        """);
        source.replace("before LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/if [5/10]", "before LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/call getValue", """
                        if ((test = this.updating.getUpdatingOptimized(j)) != null) { // Paper - dont look up nibble twice
        """);
        source.replace("after LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/call getValue", "head LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/block [10/19]", """
                            if (test != nibblearray) { // Paper
        """);
        source.insert("after LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/if [5/9]", """
                            if (!flag1) propagating.add(j); // Paper
                            objectiterator.remove(); // Paper
        """);
        source.replace("before LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/use flag1", "after LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/call keySet", """
                    if (!flag1) {// Paper - diff on change, change propagating add a few lines up
                        longiterator = propagating.iterator(); // Paper
        """);
        source.replace("head LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/block [12/19]", "after LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/i1", """
                            // Paper start
                            i = longiterator.nextLong();
                            if (true) { // don't check hasLight, this iterator is filtered already
                                int secX = (int) (i >> 42);
                                int secY = (int) (i << 44 >> 44);
                                int secZ = (int) (i << 22 >> 42);
                                int k = secX << 4; // baseX
                                int l = secY << 4; // baseY
                                int i1 = secZ << 4; // baseZ
                                // Paper end
        """);
        source.replace("before LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/l1", "before LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/i2", """
                                    long l1 = SectionPosition.getAdjacentFromSectionPos(secX, secY, secZ, enumdirection); // Paper - avoid extra unpacking
                                    if (!propagating.contains(l1) && this.g(l1)) { // Paper - use propagating
        """);
        source.insert("before LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/assignment [23/25]", """
                    // Paper start - moved above - Credit JellySquid for idea
                    /*
        """);
        source.replace("after LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/if [9/9]", "after LightEngineStorage/a(LightEngineLayer<M, ?>, boolean, boolean)/block [18/19]", """
                    }*/
                    // Paper end
        """);
        source.replace("LightEngineStorage/a(long, NibbleArray)/call put", """
                    NibbleArray remove = this.i.put(i, nibblearray); if (remove != null && remove.cleaner != null) remove.cleaner.run(); // Paper - clean up when removed
        """);
        source.replace("LightEngineStorage/a(long, NibbleArray)/call remove", """
                    NibbleArray remove = this.i.remove(i); if (remove != null && remove.cleaner != null) remove.cleaner.run(); // Paper - clean up when removed
        """);
        source.insert("before LightEngineStorage/e()/m0", """
                    synchronized (this.visibleUpdateLock) { // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorage/e()/call d", "after LightEngineStorage/e()/assignment", """
                    this.e_visible = m0; // Paper - avoid copying light data
                    } // Paper - avoid copying light data
        """);
    }
}
