package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentCollection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.replace("after PersistentCollection/a", "after PersistentCollection/c",
        //? if >= 1.10.2 {
            """
            public final List<PersistentBase> c = Lists.newArrayList(); // Spigot
        """);
        //?} else {
        /*    """
            public List<PersistentBase> c = Lists.newArrayList(); // Spigot
        """);
        *///?}
        source.insert("after PersistentCollection/get(Class<? extends PersistentBase>, String)/call printStackTrace", """
                            ServerInternalException.reportInternalException(exception1); // Paper
        """);
        source.insert("after PersistentCollection/a(PersistentBase)/call printStackTrace", """
                        ServerInternalException.reportInternalException(exception); // Paper
        """);
    }
}
