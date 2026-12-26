package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BlockState/equals(Object)", "tail BlockState/equals(Object)", """
                return this == object; // Paper - only one instance per configuration
        """);
        source.insert("before BlockState/hashCode()", """
            private static final java.util.concurrent.atomic.AtomicInteger hashId = new java.util.concurrent.atomic.AtomicInteger(1); // Paper - only one instance per configuration
            private final int hashCode = 92821 * hashId.getAndIncrement(); // Paper - only one instance per configuration
        """);
        source.replace("head BlockState/hashCode()", "tail BlockState/hashCode()", """
                return this.hashCode; // Paper - only one instance per configuration
        """);
    }
}
