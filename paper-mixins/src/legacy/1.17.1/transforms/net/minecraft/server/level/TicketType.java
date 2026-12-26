package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TicketType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head TicketType", """
            public static final TicketType<Long> FUTURE_AWAIT = create("future_await", Long::compareTo); // Paper
            public static final TicketType<Long> ASYNC_LOAD = create("async_load", Long::compareTo); // Paper
            public static final TicketType<ChunkPos> PRIORITY = create("priority", Comparator.comparingLong(ChunkPos::toLong), 300); // Paper
            public static final TicketType<ChunkPos> URGENT = create("urgent", Comparator.comparingLong(ChunkPos::toLong), 300); // Paper
        """);
        source.insert("after TicketType/PORTAL", """
            public static final TicketType<Long> LOGIN = create("login", Long::compareTo, 100); // Paper
        """);
        source.insert("after TicketType/plugin1", """
            public static final TicketType<Long> DELAY_UNLOAD = create("delay_unload", Long::compareTo, 300); // Paper
            public static final TicketType<Long> REQUIRED_LOAD = create("required_load", Long::compareTo); // Paper - make sure getChunkAt does not fail
            public static final TicketType<Long> CHUNK_RELIGHT = create("light_update", Long::compareTo); // Paper - ensure chunks stay loaded for lighting
        """);
    }
}
