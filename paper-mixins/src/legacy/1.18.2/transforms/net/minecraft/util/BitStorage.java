package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BitStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail BitStorage", """

            // Paper start
            void forEach(DataBitConsumer consumer);

            @FunctionalInterface
            interface DataBitConsumer {

                void accept(int location, int data);

            }
            // Paper end
        """);
    }
}
