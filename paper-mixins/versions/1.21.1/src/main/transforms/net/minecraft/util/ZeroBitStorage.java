package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZeroBitStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ZeroBitStorage/getAndSet(int, int)", "before ZeroBitStorage/getAndSet(int, int)/return", """
            public final int getAndSet(int index, int value) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, 0L, (long)value); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("head ZeroBitStorage/set(int, int)", "tail ZeroBitStorage/set(int, int)", """
            public final void set(int index, int value) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, 0L, (long)value); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("head ZeroBitStorage/get(int)", "after ZeroBitStorage/get(int)/minus", """
            public final int get(int index) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.insert("tail ZeroBitStorage", """

            // Paper start - block counting
            @Override
            public final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<it.unimi.dsi.fastutil.ints.IntArrayList> moonrise$countEntries() {
                final int size = this.size;

                final int[] raw = new int[size];
                for (int i = 0; i < size; ++i) {
                    raw[i] = i;
                }

                final it.unimi.dsi.fastutil.ints.IntArrayList coordinates = it.unimi.dsi.fastutil.ints.IntArrayList.wrap(raw, size);

                final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<it.unimi.dsi.fastutil.ints.IntArrayList> ret = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>(1);
                ret.put(0, coordinates);
                return ret;
            }
            // Paper end - block counting
        """);
    }
}
