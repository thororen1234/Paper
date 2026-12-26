package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataBits implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head DataBits/<init>(int, int, long[])", "after DataBits/<init>(int, int, long[])/call inclusiveBetween", """
                //Validate.inclusiveBetween(1L, 32L, (long) i); // Paper
        """);
        source.replace("head DataBits/a(int, int)", "before DataBits/a(int, int)/k", """
                //Validate.inclusiveBetween(0L, (long) (this.d - 1), (long) i); // Paper
                //Validate.inclusiveBetween(0L, this.c, (long) j); // Paper
        """);
        source.replace("head DataBits/b(int, int)", "before DataBits/b(int, int)/k", """
                //Validate.inclusiveBetween(0L, (long) (this.d - 1), (long) i); // Paper
                //Validate.inclusiveBetween(0L, this.c, (long) j); // Paper
        """);
        source.replace("head DataBits/a(int)", "before DataBits/a(int)/j", """
                //Validate.inclusiveBetween(0L, (long) (this.d - 1), (long) i); // Paper
        """);
        source.insert("before DataBits/a()", """
            public long[] getDataBits() { return this.a(); } // Paper - OBFHELPER
        """);
        source.insert("tail DataBits", """

            // Paper start
            public final void forEach(DataBitConsumer consumer) {
                // Note: copied from above
                int i = this.a.length;

                if (i != 0) {
                    int j = 0;
                    long k = this.a[0];
                    long l = i > 1 ? this.a[1] : 0L;

                    for (int i1 = 0; i1 < this.d; ++i1) {
                        int j1 = i1 * this.b;
                        int k1 = j1 >> 6;
                        int l1 = (i1 + 1) * this.b - 1 >> 6;
                        int i2 = j1 ^ k1 << 6;

                        if (k1 != j) {
                            k = l;
                            l = k1 + 1 < i ? this.a[k1 + 1] : 0L;
                            j = k1;
                        }

                        if (k1 == l1) {
                            consumer.accept(i1, (int) (k >>> i2 & this.c));
                        } else {
                            int j2 = 64 - i2;

                            consumer.accept(i1, (int) ((k >>> i2 | l << j2) & this.c));
                        }
                    }

                }
            }

            @FunctionalInterface
            static interface DataBitConsumer {

                void accept(int location, int data);

            }
            // Paper end
        """);
    }
}
