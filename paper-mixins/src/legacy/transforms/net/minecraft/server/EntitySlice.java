package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySlice implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntitySlice/a", """
            private static final Set<Class<?>> a = Sets.newConcurrentHashSet(); // CraftBukkit
        """);
        source.replace("EntitySlice/a(Class<?>)/call a", """
                        this.a((T) object, oclass);
        """);
        source.replace("after EntitySlice/a(T, Class<?>)/equal_to", "after EntitySlice/a(T, Class<?>)/call put", """
                    this.b.put(oclass, Lists.newArrayList(t0));
        """);
        //? if < 1.12.2 {
        /*source.replace("head EntitySlice/iterator()", "tail EntitySlice/iterator()", """
                return this.e.isEmpty() ? Iterators.<T>emptyIterator() : Iterators.unmodifiableIterator(this.e.iterator());
        """);
        *///?}
    }
}
