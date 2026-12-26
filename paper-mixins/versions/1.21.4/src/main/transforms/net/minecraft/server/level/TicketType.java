package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TicketType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head TicketType", """
            public static final TicketType<Long> FUTURE_AWAIT = create("future_await", Long::compareTo); // Paper
        """);
        source.insert("after TicketType/UNKNOWN", """
            public static final TicketType<Unit> PLUGIN = TicketType.create("plugin", (a, b) -> 0); // CraftBukkit
            public static final TicketType<org.bukkit.plugin.Plugin> PLUGIN_TICKET = TicketType.create("plugin_ticket", (plugin1, plugin2) -> plugin1.getClass().getName().compareTo(plugin2.getClass().getName())); // CraftBukkit
            public static final TicketType<Integer> POST_TELEPORT = TicketType.create("post_teleport", Integer::compare, 5); // Paper - post teleport ticket type
        """);
    }
}
