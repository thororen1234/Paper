package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataBits implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DataBits/f", "after DataBits/h", """
            private final int g;private final long g_unsigned; // Paper - referenced in b(int) with 2 Integer.toUnsignedLong calls
            private final int h;private final long h_unsigned; // Paper
        """);
        source.replace("before DataBits/<init>(int, int, long[])/access g", "after DataBits/<init>(int, int, long[])/access h", """
                this.g = DataBits.a[k + 0]; this.g_unsigned = Integer.toUnsignedLong(this.g); // Paper
                this.h = DataBits.a[k + 1]; this.h_unsigned = Integer.toUnsignedLong(this.h); // Paper
        """);
        source.replace("head DataBits/b(int)", "after DataBits/b(int)/k", """
                //long j = Integer.toUnsignedLong(this.g); // Paper
                //long k = Integer.toUnsignedLong(this.h); // Paper
        """);
        source.replace("before DataBits/b(int)/plus", "tail DataBits/b(int)", """
                return (int) ((long) i * this.g_unsigned + this.h_unsigned >> 32 >> this.i); // Paper
        """);
        source.replace("before DataBits/a(int, int)", "before DataBits/a(int, int)/k", """
            public final int a(int i, int j) { // Paper - make final for inline
                //Validate.inclusiveBetween(0L, (long) (this.e - 1), (long) i); // Paper
                //Validate.inclusiveBetween(0L, this.d, (long) j); // Paper
        """);
        source.replace("before DataBits/b(int, int)", "before DataBits/b(int, int)/k", """
            public final void b(int i, int j) { // Paper - make final for inline
                //Validate.inclusiveBetween(0L, (long) (this.e - 1), (long) i); // Paper
                //Validate.inclusiveBetween(0L, this.d, (long) j); // Paper
        """);
        source.replace("before DataBits/a(int)", "before DataBits/a(int)/j", """
            public final int a(int i) { // Paper - make final for inline
                //Validate.inclusiveBetween(0L, (long) (this.e - 1), (long) i); // Paper
        """);
        source.insert("before DataBits/a()", """
            public final long[] getDataBits() { return this.a(); } // Paper - OBFHELPER
        """);
        source.insert("tail DataBits", """

            // Paper start
            public final void forEach(DataBitConsumer consumer) {
                int i = 0;
                long[] along = this.b;
                int j = along.length;

                for (int k = 0; k < j; ++k) {
                    long l = along[k];

                    for (int i1 = 0; i1 < this.f; ++i1) {
                        consumer.accept(i, (int) (l & this.d));
                        l >>= this.c;
                        ++i;
                        if (i >= this.e) {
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
