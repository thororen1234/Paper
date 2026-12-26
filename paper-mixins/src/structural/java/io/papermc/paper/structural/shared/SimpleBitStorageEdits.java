package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class SimpleBitStorageEdits {

    private SimpleBitStorageEdits() {
    }

    public static void countBlocks(final Source source) {
        source.insert("before SimpleBitStorage/InitializationException", """
            // Paper start - block counting
            @Override
            public final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<it.unimi.dsi.fastutil.shorts.ShortArrayList> moonrise$countEntries() {
                final int valuesPerLong = this.valuesPerLong;
                final int bits = this.bits;
                final long mask = (1L << bits) - 1L;
                final int size = this.size;

                if (bits <= 6) {
                    final it.unimi.dsi.fastutil.shorts.ShortArrayList[] byId = new it.unimi.dsi.fastutil.shorts.ShortArrayList[1 << bits];
                    final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<it.unimi.dsi.fastutil.shorts.ShortArrayList> ret = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>(1 << bits);

                    int index = 0;

                    for (long value : this.data) {
                        int li = 0;
                        do {
                            final int paletteIdx = (int)(value & mask);
                            value >>= bits;
                            ++li;

                            final it.unimi.dsi.fastutil.shorts.ShortArrayList coords = byId[paletteIdx];
                            if (coords != null) {
                                coords.add((short)index++);
                                continue;
                            } else {
                                final it.unimi.dsi.fastutil.shorts.ShortArrayList newCoords = new it.unimi.dsi.fastutil.shorts.ShortArrayList(64);
                                byId[paletteIdx] = newCoords;
                                newCoords.add((short)index++);
                                ret.put(paletteIdx, newCoords);
                                continue;
                            }
                        } while (li < valuesPerLong && index < size);
                    }

                    return ret;
                } else {
                    final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<it.unimi.dsi.fastutil.shorts.ShortArrayList> ret = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>(
                        1 << 6
                    );

                    int index = 0;

                    for (long value : this.data) {
                        int li = 0;
                        do {
                            final int paletteIdx = (int)(value & mask);
                            value >>= bits;
                            ++li;

                            ret.computeIfAbsent(paletteIdx, (final int key) -> {
                                return new it.unimi.dsi.fastutil.shorts.ShortArrayList(64);
                            }).add((short)index++);
                        } while (li < valuesPerLong && index < size);
                    }

                    return ret;
                }
            }
            // Paper end - block counting

        """);
    }
}
