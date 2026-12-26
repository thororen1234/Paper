package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BitStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BitStorage/modifiers", """
        public interface BitStorage extends ca.spottedleaf.moonrise.patches.block_counting.BlockCountingBitStorage { // Paper - block counting
        """);
        source.insert("after BitStorage/copy()", """

            // Paper start - block counting
            // provide default impl in case mods implement this...
            @Override
            public default java.util.List<ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry> moonrise$countBlocks(final net.minecraft.world.level.chunk.Palette<net.minecraft.world.level.block.state.BlockState> palette) {
                final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry> byPaletteId = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
                final java.util.List<ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry> ret = new java.util.ArrayList<>();

                final int size = this.getSize();
                for (int index = 0; index < size; ++index) {
                    final int paletteIdx = this.get(index);

                    final ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry ifPresent = byPaletteId.get(paletteIdx);
                    if (ifPresent != null) {
                        ++ifPresent.count;
                        if (ifPresent.coords != null) {
                            ifPresent.coords.add((short)index);
                        }
                    } else {
                        final net.minecraft.world.level.block.state.BlockState state = palette.valueFor(paletteIdx);
                        final it.unimi.dsi.fastutil.shorts.ShortArrayList coords;
                        if (state.isRandomlyTicking()) {
                            coords = new it.unimi.dsi.fastutil.shorts.ShortArrayList(64);
                            coords.add((short)index);
                        } else {
                            coords = null;
                        }

                        final ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry entry = new ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry(1, state, coords);
                        byPaletteId.put(paletteIdx, entry);
                        ret.add(entry);
                    }
                }

                return ret;
            }
            // Paper end - block counting
        """);
    }
}
