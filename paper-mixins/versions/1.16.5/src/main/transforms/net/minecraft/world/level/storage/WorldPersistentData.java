package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldPersistentData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldPersistentData/a(Supplier<T>, String)/t1", """
                    T t1 = supplier.get(); // Paper - decompile fix
        """);
        source.replace("after WorldPersistentData/b(Supplier<T>, String)/s", "after WorldPersistentData/b(Supplier<T>, String)/call get", """
                T persistentbase = (T) this.data.get(s); // Paper - decompile fix
        """);
        source.replace("WorldPersistentData/c(Supplier<T>, String)/t0", """
                        T t0 = supplier.get(); // Paper - decompile fix
        """);
        source.insert("before WorldPersistentData/a(String, int)/throw [3/3]", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(throwable); // Paper
        """);
    }
}
