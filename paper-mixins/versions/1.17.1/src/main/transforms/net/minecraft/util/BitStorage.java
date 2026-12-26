package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BitStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BitStorage/divideMul", "after BitStorage/divideAdd", """
            private final int divideMul; private final long divideMulUnsigned; // Paper - referenced in b(int) with 2 Integer.toUnsignedLong calls
            private final int divideAdd; private final long divideAddUnsigned; // Paper
        """);
        source.replace("after BitStorage/<init>(int, int, long[])/i", "after BitStorage/<init>(int, int, long[])/access divideAdd", """
                this.divideMul = BitStorage.MAGIC[i + 0]; this.divideMulUnsigned = Integer.toUnsignedLong(this.divideMul); // Paper
                this.divideAdd = BitStorage.MAGIC[i + 1]; this.divideAddUnsigned = Integer.toUnsignedLong(this.divideAdd); // Paper
        """);
        source.replace("head BitStorage/cellIndex(int)", "tail BitStorage/cellIndex(int)", """
                //long l = Integer.toUnsignedLong(this.divideMul); // Paper
                //long m = Integer.toUnsignedLong(this.divideAdd); // Paper
                return (int) ((long) index * this.divideMulUnsigned + this.divideAddUnsigned >> 32 >> this.divideShift); // Paper
        """);
        source.replace("before BitStorage/getAndSet(int, int)", "before BitStorage/getAndSet(int, int)/i", """
            public final int getAndSet(int index, int value) { // Paper - make final for inline
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper
                //Validate.inclusiveBetween(0L, this.mask, (long)value); // Paper
        """);
        source.replace("before BitStorage/set(int, int)", "before BitStorage/set(int, int)/i", """
            public final void set(int index, int value) { // Paper - make final for inline
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper
                //Validate.inclusiveBetween(0L, this.mask, (long)value); // Paper
        """);
        source.replace("before BitStorage/get(int)", "before BitStorage/get(int)/i", """
            public final int get(int index) { // Paper - make final for inline
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index);
        """);
        source.insert("tail BitStorage", """

            // Paper start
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

            @FunctionalInterface
            public static interface DataBitConsumer {

                void accept(int location, int data);

            }
            // Paper end
        """);
    }
}
