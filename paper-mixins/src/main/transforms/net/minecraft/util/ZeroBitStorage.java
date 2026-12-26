package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZeroBitStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ZeroBitStorage/getAndSet(int, int)/index", "after ZeroBitStorage/getAndSet(int, int)/use value", """
            public final int getAndSet(final int index, final int value) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, this.size - 1, index); // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, 0L, value); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("before ZeroBitStorage/set(int, int)/index", "after ZeroBitStorage/set(int, int)/use value", """
            public final void set(final int index, final int value) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, this.size - 1, index); // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, 0L, value); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("ZeroBitStorage/fill(int)/call inclusiveBetween", """
                //Validate.inclusiveBetween(0L, 0L, value); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("before ZeroBitStorage/get(int)/index", "after ZeroBitStorage/get(int)/call inclusiveBetween", """
            public final int get(final int index) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, this.size - 1, index); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.insert("after ZeroBitStorage/copy()", """

            // Paper start - block counting
            @Override
            public final java.util.List<ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry> moonrise$countBlocks(final net.minecraft.world.level.chunk.Palette<net.minecraft.world.level.block.state.BlockState> palette) {
                final int size = this.size;

                final net.minecraft.world.level.block.state.BlockState state = palette.valueFor(0);

                final it.unimi.dsi.fastutil.shorts.ShortArrayList coordinates;
                if (state.isRandomlyTicking()) {
                    final short[] raw = new short[size];
                    for (int i = 0; i < size; ++i) {
                        raw[i] = (short)i;
                    }

                    coordinates = it.unimi.dsi.fastutil.shorts.ShortArrayList.wrap(raw, size);
                } else {
                    coordinates = null;
                }

                final java.util.List<ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry> ret = new java.util.ArrayList<>(1);
                ret.add(new ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry(size, state, coordinates));
                return ret;
            }
            // Paper end - block counting
        """);
    }
}
