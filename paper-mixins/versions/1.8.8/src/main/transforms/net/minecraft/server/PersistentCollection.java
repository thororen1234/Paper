package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentCollection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Maps", """
        import org.bukkit.Bukkit;
        import org.github.paperspigot.event.ServerExceptionEvent;
        import org.github.paperspigot.exception.ServerInternalException;

        """);
        source.replace("after PersistentCollection/a", "after PersistentCollection/c", """
            public List<PersistentBase> c = Lists.newArrayList(); // Spigot
        """);
        source.insert("after PersistentCollection/a(PersistentBase)/call printStackTrace", """
                        ServerInternalException.reportInternalException(exception);
        """);
        source.insert("after PersistentCollection/a(String)/call printStackTrace", """
                        ServerInternalException.reportInternalException(exception); // Paper
        """);
    }
}
