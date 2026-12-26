package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightEngineStorageSky implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head LightEngineStorageSky/<init>(ILightAccess)", "tail LightEngineStorageSky/<init>(ILightAccess)", """
                super(EnumSkyBlock.SKY, ilightaccess, new LightEngineStorageSky.a(new com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<>(), new com.destroystokyo.paper.util.map.QueuedChangesMapLong2Int(), Integer.MAX_VALUE, false)); // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorageSky/d(long)/i", "after LightEngineStorageSky/d(long)/j", """
                // Paper start
                int baseX = (int) (i >> 38);
                int baseY = (int) ((i << 52) >> 52);
                int baseZ = (int) ((i << 26) >> 38);
                long j = SectionPosition.blockPosAsSectionLong(baseX, baseY, baseZ);
                // Paper end
        """);
        source.replace("after LightEngineStorageSky/d(long)/k", "after LightEngineStorageSky/d(long)/l", """
                synchronized (this.visibleUpdateLock) { // Paper - avoid copying light data
                LightEngineStorageSky.a lightenginestoragesky_a = (LightEngineStorageSky.a) this.e_visible; // Paper - avoid copying light data - must be after lock acquire
                int l = lightenginestoragesky_a.otherData.getVisibleAsync(SectionPosition.f(j)); // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorageSky/d(long)/less_than", "after LightEngineStorageSky/d(long)/nibblearray", """
                    NibbleArray nibblearray = this.a(lightenginestoragesky_a, j); // Paper - decompile fix
        """);
        source.replace("before LightEngineStorageSky/d(long)/for_loop", "before LightEngineStorageSky/d(long)/access UP", """
                        for (i = BlockPosition.f(i); nibblearray == null; nibblearray = this.a(lightenginestoragesky_a, j)) { // Paper - decompile fix
        """);
        source.replace("LightEngineStorageSky/d(long)/call b", """
                    return nibblearray.a(baseX & 15, (int) ((i << 52) >> 52) & 15, (int) baseZ & 15); // Paper - y changed above
        """);
        source.insert("tail LightEngineStorageSky/d(long)", """
                } // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorageSky/k(long)/assignment", "after LightEngineStorageSky/k(long)/call defaultReturnValue", """
                    ((LightEngineStorageSky.a) this.f).otherData.queueDefaultReturnValue(((LightEngineStorageSky.a) this.f).b); // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorageSky/k(long)/k", "after LightEngineStorageSky/k(long)/l", """
                int l = ((LightEngineStorageSky.a) this.f).otherData.getUpdating(k); // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorageSky/k(long)/less_than", "after LightEngineStorageSky/k(long)/call put", """
                    ((LightEngineStorageSky.a) this.f).otherData.queueUpdate(k, j + 1); // Paper - avoid copying light data
        """);
        source.replace("before LightEngineStorageSky/l(long)/equal_to", "before LightEngineStorageSky/l(long)/l", """
                if (((LightEngineStorageSky.a) this.f).otherData.getUpdating(j) == k + 1) { // Paper - avoid copying light data
        """);
        source.replace("LightEngineStorageSky/l(long)/call put", """
                        ((LightEngineStorageSky.a) this.f).otherData.queueUpdate(j, k + 1); // Paper - avoid copying light data
        """);
        source.replace("LightEngineStorageSky/l(long)/call remove", """
                        ((LightEngineStorageSky.a) this.f).otherData.queueRemove(j); // Paper - avoid copying light data
        """);
        source.replace("LightEngineStorageSky/b(long, boolean)/j", """
                    int j = ((LightEngineStorageSky.a) this.f).otherData.getUpdating(i); // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorageSky/j(long)/j", "after LightEngineStorageSky/j(long)/k", """
                    int k = ((LightEngineStorageSky.a) this.f).otherData.getUpdating(SectionPosition.f(i)); // Paper - avoid copying light data
        """);
        source.replace("LightEngineStorageSky/j(long)/equal_to", """
                        while ((nibblearray1 = this.updating.getUpdatingOptimized(j)) == null) { // Paper
        """);
        source.replace("LightEngineStorageSky/j(long)/int_literal", """
                        return new NibbleArray().markPoolSafe(new NibbleArrayFlat(nibblearray1, 0).asBytes()); // Paper - mark pool use as safe (no auto cleaner)
        """);
        source.replace("head LightEngineStorageSky/j(long)/block [6/6]", "tail LightEngineStorageSky/j(long)/block [6/6]", """
                        return new NibbleArray().markPoolSafe(); // Paper - mark pool use as safe (no auto cleaner)
        """);
        source.replace("head LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/block [4/21]", "before LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/call c [1/8]", """
                            i = longiterator.nextLong(); // Paper
                            int baseX = (int) (i >> 42) << 4; // Paper
                            int baseY = (int) (i << 44 >> 44) << 4; // Paper
                            int baseZ = (int) (i << 22 >> 42) << 4; // Paper
        """);
        source.replace("before LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/call fill", "after LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/i1", """
                                    Arrays.fill(this.updating.getUpdatingOptimized(i).asBytesPoolSafe(), (byte) -1); // Paper - use optimized
                                    k = baseX; // Paper
                                    l = baseY; // Paper
                                    int i1 = baseZ; // Paper
        """);
        source.replace("before LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/call a [5/21]", "before LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/conditional_or", """
                                        k1 = SectionPosition.getAdjacentFromBlockPos(baseX, baseY, baseZ, enumdirection); // Paper
        """);
        source.replace("LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/j3", """
                                            long j3 = BlockPosition.a(baseX + i3, baseY, baseZ + j1); // Paper
        """);
        source.replace("before LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/minus [5/7]", "before LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/use j3", """
                                            k1 = BlockPosition.a(baseX + i3, baseY - 1, baseZ + j1); // Paper
        """);
        source.replace("LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/k3", """
                                            long k3 = BlockPosition.a(baseX + k, baseY + 16 - 1, baseZ + l); // Paper
        """);
        source.replace("head LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/block [18/21]", "before LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/call remove", """
                            i = longiterator.nextLong(); // Paper
                            int baseX = (int) (i >> 42) << 4; // Paper
                            int baseY = (int) (i << 44 >> 44) << 4; // Paper
                            int baseZ = (int) (i << 22 >> 42) << 4; // Paper
        """);
        source.replace("LightEngineStorageSky/a(LightEngineLayer<LightEngineStorageSky.a, ?>, boolean, boolean)/l3", """
                                        long l3 = BlockPosition.a(baseX + j, baseY + 16 - 1, baseZ + k); // Paper
        """);
        source.replace("LightEngineStorageSky/m(long)/i1", """
                        int i1 = ((LightEngineStorageSky.a) this.f).otherData.getUpdating(l); // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorageSky/n(long)/j", "after LightEngineStorageSky/n(long)/k", """
                int k = ((LightEngineStorageSky.a) this.f).otherData.getUpdating(j); // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorageSky/a/b", "after LightEngineStorageSky/a/c", """
                private final com.destroystokyo.paper.util.map.QueuedChangesMapLong2Int otherData; // Paper - avoid copying light data
        """);
        source.replace("before LightEngineStorageSky/a/<init>(Long2ObjectOpenHashMap<NibbleArray>, Long2IntOpenHashMap, int)", "after LightEngineStorageSky/a/<init>(Long2ObjectOpenHashMap<NibbleArray>, Long2IntOpenHashMap, int)/call defaultReturnValue", """
                // Paper start - avoid copying light data
                public a(com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<NibbleArray> data, com.destroystokyo.paper.util.map.QueuedChangesMapLong2Int otherData, int i, boolean isVisible) {
                    super(data, isVisible);
                    this.otherData = otherData;
                    otherData.queueDefaultReturnValue(i);
                    // Paper end - avoid copying light data
        """);
        source.replace("head LightEngineStorageSky/a/b()/block", "tail LightEngineStorageSky/a/b()", """
                    this.otherData.performUpdatesLockMap(); // Paper - avoid copying light data
                    return new LightEngineStorageSky.a(this.data, this.otherData, this.b, true); // Paper - avoid copying light data
        """);
    }
}
