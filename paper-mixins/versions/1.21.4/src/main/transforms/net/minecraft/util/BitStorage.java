package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BitStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BitStorage", "after BitStorage/modifiers", """
        public interface BitStorage extends ca.spottedleaf.moonrise.patches.block_counting.BlockCountingBitStorage { // Paper - block counting
        """);
        source.insert("tail BitStorage", """

            // Paper start - block counting
            // provide default impl in case mods implement this...
            @Override
            public default it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<it.unimi.dsi.fastutil.shorts.ShortArrayList> moonrise$countEntries() {
                final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<it.unimi.dsi.fastutil.shorts.ShortArrayList> ret = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();

                final int size = this.getSize();
                for (int index = 0; index < size; ++index) {
                    final int paletteIdx = this.get(index);
                    ret.computeIfAbsent(paletteIdx, (final int key) -> {
                        return new it.unimi.dsi.fastutil.shorts.ShortArrayList();
                    }).add((short)index);
                }

                return ret;
            }
            // Paper end - block counting
        """);
    }
}
