package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZeroBitStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ZeroBitStorage/getAndSet(int, int)", "before ZeroBitStorage/getAndSet(int, int)/return", """
            public final int getAndSet(int index, int value) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, 0L, (long)value); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("head ZeroBitStorage/set(int, int)", "tail ZeroBitStorage/set(int, int)", """
            public final void set(int index, int value) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, 0L, (long)value); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.replace("head ZeroBitStorage/get(int)", "after ZeroBitStorage/get(int)/minus", """
            public final int get(int index) { // Paper - Perf: Optimize SimpleBitStorage
                //Validate.inclusiveBetween(0L, (long)(this.size - 1), (long)index); // Paper - Perf: Optimize SimpleBitStorage
        """);
        source.insert("before ZeroBitStorage/getAll(IntConsumer)", """
            // Paper start
            @Override
            public void forEach(DataBitConsumer consumer) {
                for(int i = 0; i < this.size; ++i) {
                    consumer.accept(i, 0);
                }
            }
            // Paper end

        """);
    }
}
