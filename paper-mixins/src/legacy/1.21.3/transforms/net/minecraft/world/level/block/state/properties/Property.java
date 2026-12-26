package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Property implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Property", "after Property/type_parameter", """
        public abstract class Property<T extends Comparable<T>> implements ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccess<T> { // Paper - optimise blockstate property access
        """);
        source.insert("before Property/<init>(String, Class<T>)", """
            // Paper start - optimise blockstate property access
            private static final java.util.concurrent.atomic.AtomicInteger ID_GENERATOR = new java.util.concurrent.atomic.AtomicInteger();
            private final int id;
            private T[] byId;

            @Override
            public final int moonrise$getId() {
                return this.id;
            }

            @Override
            public final T moonrise$getById(final int id) {
                final T[] byId = this.byId;
                return id < 0 || id >= byId.length ? null : this.byId[id];
            }

            @Override
            public final void moonrise$setById(final T[] byId) {
                if (this.byId != null) {
                    throw new IllegalStateException();
                }
                this.byId = byId;
            }

            @Override
            public abstract int moonrise$getIdFor(final T value);
            // Paper end - optimise blockstate property access

        """);
        source.insert("tail Property/<init>(String, Class<T>)", """
                this.id = ID_GENERATOR.getAndIncrement(); // Paper - optimise blockstate property access
        """);
        source.replace("head Property/equals(Object)/block", "tail Property/equals(Object)",
        //? if >= 1.21.4 {
            """
                return this == other; // Paper - Perf: Optimize hashCode/equals
        """);
        //?} else {
        /*    """
                return this == object; // Paper - Perf: Optimize hashCode/equals
        """);
        *///?}
    }
}
