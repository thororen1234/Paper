package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Property implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Property/call xmap", """

            // Paper start - optimise iblockdata state lookup
            private static final java.util.concurrent.atomic.AtomicInteger ID_GENERATOR = new java.util.concurrent.atomic.AtomicInteger();
            private final int id = ID_GENERATOR.getAndIncrement();

            public final int getId() {
                return this.id;
            }

            public abstract int getIdFor(final T value);
            // Paper end - optimise state lookup
        """);
        //? if >= 1.20.4 {
        source.replace("head Property/equals(Object)/block", "tail Property/equals(Object)", """
                return this == object; // Paper - Perf: Optimize hashCode/equals
        """);
        //?} else if >= 1.18.2 {
        /*source.replace("after Property/equals(Object)/object", "tail Property/equals(Object)", """
                return this == object; // Paper
        """);
        *///?} else {
        /*source.replace("after Property/equals(Object)/object", "tail Property/equals(Object)", """
                return this == object;
        """);
        *///?}
    }
}
