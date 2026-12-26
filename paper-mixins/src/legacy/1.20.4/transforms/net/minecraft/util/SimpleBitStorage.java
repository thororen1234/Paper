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
        source.replace("after SimpleBitStorage/<init>(int, int, long[])/i", "after SimpleBitStorage/<init>(int, int, long[])/access divideAdd", """
                this.divideMul = MAGIC[i + 0]; this.divideMulUnsigned = Integer.toUnsignedLong(this.divideMul); // Paper - Perf: Optimize SimpleBitStorage
                this.divideAdd = MAGIC[i + 1]; this.divideAddUnsigned = Integer.toUnsignedLong(this.divideAdd); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("head SimpleBitStorage/cellIndex(int)", "tail SimpleBitStorage/cellIndex(int)", """
                //long l = Integer.toUnsignedLong(this.divideMul); // Paper - Perf: Optimize SimpleBitStorage
                //long m = Integer.toUnsignedLong(this.divideAdd); // Paper - Perf: Optimize SimpleBitStorage
                return (int) (index * this.divideMulUnsigned + this.divideAddUnsigned >> 32 >> this.divideShift); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("head SimpleBitStorage/getAndSet(int, int)", "before SimpleBitStorage/getAndSet(int, int)/i", """
            public final int getAndSet(int index, int value) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, this.mask, (long)value); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("head SimpleBitStorage/set(int, int)", "before SimpleBitStorage/set(int, int)/i", """
            public final void set(int index, int value) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, this.mask, (long)value); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("head SimpleBitStorage/get(int)", "before SimpleBitStorage/get(int)/i", """
            public final int get(int index) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.insert("after SimpleBitStorage/getBits()", """

            // Paper start
            @Override
            public final void forEach(DataBitConsumer consumer) {
                int i = 0;
                long[] along = this.data;
                int j = along.length;

                for (int k = 0; k < j; ++k) {
                    long l = along[k];

                    for (int i1 = 0; i1 < this.valuesPerLong; ++i1) {
                        consumer.accept(i, (int) (l & this.mask));
                        l >>= this.bits;
                        ++i;
                        if (i >= this.size) {
                            return;
                        }
                    }
                }
            }
            // Paper end
        """);
    }
}
