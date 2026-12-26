package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TicketType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TicketType/UNKNOWN", """
            public static final TicketType<Unit> PLUGIN = a("plugin", (a, b) -> 0); // CraftBukkit
            public static final TicketType<org.bukkit.plugin.Plugin> PLUGIN_TICKET = a("plugin_ticket", (plugin1, plugin2) -> plugin1.getClass().getName().compareTo(plugin2.getClass().getName())); // Craftbukkit
            public static final TicketType<Integer> ANTIXRAY = a("antixray", Integer::compareTo); // Paper - Anti-Xray
            public static final TicketType<Long> ASYNC_LOAD = a("async_load", Long::compareTo); // Paper
        """);
    }
}
