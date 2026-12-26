package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Property implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Property/type_parameter", """
        public abstract class Property<T extends Comparable<T>> implements ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccess<T> { // Paper - optimise blockstate property access
        """);
        source.insert("before Property/<init>(String, Class<T>)", """
            // Paper start - optimise blockstate property access
            private static final java.util.concurrent.atomic.AtomicInteger ID_GENERATOR = new java.util.concurrent.atomic.AtomicInteger();
            private final int id;
            private T[] byId;
            private volatile boolean byIdInitialised;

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
                this.byIdInitialised = true;
            }

            @Override
            public final void moonrise$ensureById() {
                if (this.byIdInitialised) {
                    return;
                }
                // properties without a specialised implementation (i.e. custom Property subclasses) build their table here,
                // as subclass fields are not yet initialised when the Property constructor returns
                synchronized (this) {
                    if (this.byIdInitialised) {
                        return;
                    }
                    final List<T> values = this.getPossibleValues();
                    final T[] byId = (T[])values.toArray(new Comparable[0]);
                    for (int i = 0; i < byId.length; ++i) {
                        final int id = this.moonrise$getIdFor(byId[i]);
                        if (id != i) {
                            throw new IllegalStateException("Property " + this + " returned internal index " + id + " for value " + byId[i] + ", expected " + i);
                        }
                    }
                    this.moonrise$setById(byId);
                }
            }

            @Override
            public int moonrise$getIdFor(final T value) {
                // fallback for properties without a specialised implementation (i.e. custom Property subclasses)
                return this.getInternalIndex(value);
            }
            // Paper end - optimise blockstate property access

        """);
        source.insert("after Property/<init>(String, Class<T>)/use name", """
                this.id = ID_GENERATOR.getAndIncrement(); // Paper - optimise blockstate property access
        """);
        source.replace("Property/equals(Object)/call equals", "        return this == o; // Paper - Perf: Optimize hashCode/equals\n");
    }
}
