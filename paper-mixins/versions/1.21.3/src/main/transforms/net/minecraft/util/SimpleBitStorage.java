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
                    BETTER_MAGIC[bits] = (int)ca.spottedleaf.concurrentutil.util.IntegerUtil.getUnsignedDivisorMagic(64L / bits, 20);
                }
            }
            private final int magic;
            private final int mulBits;
            // Paper end - optimise bitstorage read/write operations

        """);
        source.replace("before SimpleBitStorage/<init>(int, int, long[])/access divideMul", "after SimpleBitStorage/<init>(int, int, long[])/access divideAdd", """
                this.divideMul = MAGIC[i + 0]; this.divideMulUnsigned = Integer.toUnsignedLong(this.divideMul); // Paper - Perf: Optimize SimpleBitStorage
                this.divideAdd = MAGIC[i + 1]; this.divideAddUnsigned = Integer.toUnsignedLong(this.divideAdd); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.insert("tail SimpleBitStorage/<init>(int, int, long[])", """
                // Paper start - optimise bitstorage read/write operations
                this.magic = BETTER_MAGIC[this.bits];
                this.mulBits = (64 / this.bits) * this.bits;
                if (this.size > 4096) {
                    throw new IllegalStateException("Size > 4096 not supported");
                }
                // Paper end - optimise bitstorage read/write operations
        """);
        source.replace("head SimpleBitStorage/cellIndex(int)", "tail SimpleBitStorage/cellIndex(int)", """
                //long l = Integer.toUnsignedLong(this.divideMul); // Paper - Perf: Optimize SimpleBitStorage
                //long m = Integer.toUnsignedLong(this.divideAdd); // Paper - Perf: Optimize SimpleBitStorage
                return (int) (index * this.divideMulUnsigned + this.divideAddUnsigned >> 32 >> this.divideShift); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("head SimpleBitStorage/getAndSet(int, int)", "tail SimpleBitStorage/getAndSet(int, int)", """
            public final int getAndSet(int index, int value) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, this.mask, (long)value); // Paper - Perf: Optimize SimpleBitStorage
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
        source.replace("head SimpleBitStorage/set(int, int)", "tail SimpleBitStorage/set(int, int)", """
            public final void set(int index, int value) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, this.mask, (long)value); // Paper - Perf: Optimize SimpleBitStorage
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
        source.replace("head SimpleBitStorage/get(int)", "tail SimpleBitStorage/get(int)", """
            public final int get(int index) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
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
