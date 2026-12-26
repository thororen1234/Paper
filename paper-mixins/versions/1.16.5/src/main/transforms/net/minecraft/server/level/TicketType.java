package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TicketType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TicketType/PORTAL", """
            public static final TicketType<Long> LOGIN = a("login", Long::compareTo, 100); // Paper
        """);
        source.insert("after TicketType/UNKNOWN", """
            public static final TicketType<Unit> PLUGIN = a("plugin", (a, b) -> 0); // CraftBukkit
            public static final TicketType<org.bukkit.plugin.Plugin> PLUGIN_TICKET = a("plugin_ticket", (plugin1, plugin2) -> plugin1.getClass().getName().compareTo(plugin2.getClass().getName())); // CraftBukkit
            public static final TicketType<Long> FUTURE_AWAIT = a("future_await", Long::compareTo); // Paper
            public static final TicketType<Long> ASYNC_LOAD = a("async_load", Long::compareTo); // Paper
            public static final TicketType<ChunkCoordIntPair> PRIORITY = a("priority", Comparator.comparingLong(ChunkCoordIntPair::pair), 300); // Paper
            public static final TicketType<ChunkCoordIntPair> URGENT = a("urgent", Comparator.comparingLong(ChunkCoordIntPair::pair), 300); // Paper
            public static final TicketType<Long> DELAY_UNLOAD = a("delay_unload", Long::compareTo, 300); // Paper
        """);
    }
}
