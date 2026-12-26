package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TicketType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head TicketType", """
            public static final TicketType<Long> FUTURE_AWAIT = create("future_await", Long::compareTo); // Paper
        """);
    }
}
