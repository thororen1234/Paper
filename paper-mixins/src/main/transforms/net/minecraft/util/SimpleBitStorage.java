package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SimpleBitStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SimpleBitStorage/divideMul", "after SimpleBitStorage/divideAdd", """
            private final int divideMul; private final long divideMulUnsigned; // Paper - Perf: Optimize SimpleBitStorage; referenced in b(int) with 2 Integer.toUnsignedLong calls
            private final int divideAdd; private final long divideAddUnsigned; // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.insert("before SimpleBitStorage/<init>(int, int, int[])", """
            // Paper start - optimise bitstorage read/write operations
            private static final int[] BETTER_MAGIC = new int[33];
            static {
                // 20 bits of precision
                // since index is always [0, 4095] (i.e 12 bits), multiplication by a magic value here (20 bits)
                // fits exactly in an int and allows us to use integer arithmetic
                for (int bits = 1; bits < BETTER_MAGIC.length; ++bits) {
                    BETTER_MAGIC[bits] = (int)ca.spottedleaf.common.util.IntegerUtil.getUnsignedDivisorMagic(64L / bits, 20);
                }
            }
            private final int magic;
            private final int mulBits;
            // Paper end - optimise bitstorage read/write operations

        """);
        source.replace("before SimpleBitStorage/<init>(int, int, long @Nullable [])/plus [1/5]", "after SimpleBitStorage/<init>(int, int, long @Nullable [])/plus [2/5]", """
                this.divideMul = MAGIC[row + 0]; this.divideMulUnsigned = Integer.toUnsignedLong(this.divideMul); // Paper - Perf: Optimize SimpleBitStorage
                this.divideAdd = MAGIC[row + 1]; this.divideAddUnsigned = Integer.toUnsignedLong(this.divideAdd); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.insert("after SimpleBitStorage/<init>(int, int, long @Nullable [])/if [1/2]", """
                // Paper start - optimise bitstorage read/write operations
                this.magic = BETTER_MAGIC[this.bits];
                this.mulBits = (64 / this.bits) * this.bits;
                if (this.size > 4096) {
                    throw new IllegalStateException("Size > 4096 not supported");
                }
                // Paper end - optimise bitstorage read/write operations
        """);
        source.replace("before SimpleBitStorage/cellIndex(int)/mul", "after SimpleBitStorage/cellIndex(int)/plus", """
                return (int)(bitIndex * this.divideMulUnsigned + this.divideAddUnsigned >> 32 >> this.divideShift); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("before SimpleBitStorage/getAndSet(int, int)/index", "after SimpleBitStorage/getAndSet(int, int)/use oldValue", """
            public final int getAndSet(final int index, final int value) { // Paper - Perf: Optimize SimpleBitStorage
                // Paper start - optimise bitstorage read/write operations
                final int full = this.magic * index; // 20 bits of magic + 12 bits of index = barely int
                final int divQ = full >>> 20;
                final int divR = (full & 0xFFFFF) * this.mulBits >>> 20;

                final long[] dataArray = this.data;

                final long data = dataArray[divQ];
                final long mask = this.mask;

                final long write = data & ~(mask << divR) | ((long)value & mask) << divR;

                dataArray[divQ] = write;

                return (int)(data >>> divR & mask);
                // Paper end - optimise bitstorage read/write operations
        """);
        source.replace("before SimpleBitStorage/set(int, int)/index", "after SimpleBitStorage/set(int, int)/or", """
            public final void set(final int index, final int value) { // Paper - Perf: Optimize SimpleBitStorage
                // Paper start - optimise bitstorage read/write operations
                final int full = this.magic * index; // 20 bits of magic + 12 bits of index = barely int
                final int divQ = full >>> 20;
                final int divR = (full & 0xFFFFF) * this.mulBits >>> 20;

                final long[] dataArray = this.data;

                final long data = dataArray[divQ];
                final long mask = this.mask;

                final long write = data & ~(mask << divR) | ((long)value & mask) << divR;

                dataArray[divQ] = write;
                // Paper end - optimise bitstorage read/write operations
        """);
        source.replace("before SimpleBitStorage/fill(int)/value", "after SimpleBitStorage/fill(int)/call inclusiveBetween", """
            public final void fill(final int value) { // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("before SimpleBitStorage/get(int)/index", "after SimpleBitStorage/get(int)/and", """
            public final int get(final int index) { // Paper - Perf: Optimize SimpleBitStorage
                // Paper start - optimise bitstorage read/write operations
                final int full = this.magic * index; // 20 bits of magic + 12 bits of index = barely int
                final int divQ = full >>> 20;
                final int divR = (full & 0xFFFFF) * this.mulBits >>> 20;

                return (int)(this.data[divQ] >>> divR & this.mask);
                // Paper end - optimise bitstorage read/write operations
        """);
        source.insert("before SimpleBitStorage/InitializationException", """
            // Paper start - block counting
            @Override
            public final java.util.List<ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry> moonrise$countBlocks(final net.minecraft.world.level.chunk.Palette<net.minecraft.world.level.block.state.BlockState> palette) {
                final int valuesPerLong = this.valuesPerLong;
                final int bits = this.bits;
                final long mask = (1L << bits) - 1L;
                final int size = this.size;

                if (bits <= 6) {
                    final ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry[] byPaletteId = new ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry[1 << bits];
                    final java.util.List<ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry> ret = new java.util.ArrayList<>(1 << bits);

                    int index = 0;

                    for (long value : this.data) {
                        int li = 0;
                        do {
                            final int paletteIdx = (int)(value & mask);
                            value >>= bits;
                            ++li;

                            final ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry ifPresent = byPaletteId[paletteIdx];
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
                                byPaletteId[paletteIdx] = entry;
                                ret.add(entry);
                            }
                            ++index;
                        } while (li < valuesPerLong && index < size);
                    }

                    return ret;
                } else {
                    final java.util.List<ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry> ret = new java.util.ArrayList<>(1 << 6);
                    final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry> byPaletteId = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>(
                        1 << 6
                    );

                    int index = 0;

                    for (long value : this.data) {
                        int li = 0;
                        do {
                            final int paletteIdx = (int)(value & mask);
                            value >>= bits;
                            ++li;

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
                            ++index;
                        } while (li < valuesPerLong && index < size);
                    }

                    return ret;
                }
            }
            // Paper end - block counting

        """);
    }
}
