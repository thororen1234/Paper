package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TicketType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TicketType/flags", """
        public final class TicketType<T> implements ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType<T> { // Paper - rewrite chunk system
            // Paper start - rewrite chunk system
            private static final java.util.concurrent.atomic.AtomicLong ID_GENERATOR = new java.util.concurrent.atomic.AtomicLong();
            private final long id = ID_GENERATOR.getAndIncrement();
            private java.util.Comparator<T> identifierComparator;
            private volatile long[] counterTypes;

            @Override
            public final long moonrise$getId() {
                return this.id;
            }

            @Override
            public final java.util.Comparator<T> moonrise$getIdentifierComparator() {
                return this.identifierComparator;
            }

            @Override
            public final void moonrise$setIdentifierComparator(final java.util.Comparator<T> comparator) {
                this.identifierComparator = comparator;
            }

            @Override
            public final long[] moonrise$getCounterTypes() {
                // need to lazy init this because we cannot check if we are FORCED during construction
                final long[] types = this.counterTypes;
                if (types != null) {
                    return types;
                }

                return this.counterTypes = ca.spottedleaf.moonrise.common.PlatformHooks.get().getCounterTypesUncached((TicketType)(Object)this);
            }

            @Override
            public final void moonrise$setTimeout(final long to) {
                this.timeout = to;
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("before TicketType/FLAG_PERSIST", "after TicketType/FLAG_CAN_EXPIRE_IF_UNLOADED", """
            // Paper start - diff on change - all listed in Flags annotation
            public static final int FLAG_PERSIST = 1; // Paper - diff on change - all listed in Flags annotation
            public static final int FLAG_LOADING = 2; // Paper - diff on change - all listed in Flags annotation
            public static final int FLAG_SIMULATION = 4; // Paper - diff on change - all listed in Flags annotation
            public static final int FLAG_KEEP_DIMENSION_ACTIVE = 8; // Paper - diff on change - all listed in Flags annotation
            public static final int FLAG_CAN_EXPIRE_IF_UNLOADED = 16; // Paper - diff on change - all listed in Flags annotation
            // Paper end - diff on change - all listed in Flags annotation
        """);
        source.insert("after TicketType/UNKNOWN", """
            public static final TicketType PLUGIN = register("plugin", NO_TIMEOUT, FLAG_LOADING | FLAG_SIMULATION); // CraftBukkit
            public static final TicketType POST_TELEPORT = register("post_teleport", 5L, FLAG_LOADING | FLAG_SIMULATION); // Paper
            public static final TicketType PLUGIN_TICKET = register("plugin_ticket", NO_TIMEOUT, FLAG_LOADING | FLAG_SIMULATION); static { ((TicketType<org.bukkit.plugin.Plugin>)PLUGIN_TICKET).moonrise$setIdentifierComparator((org.bukkit.plugin.Plugin p1, org.bukkit.plugin.Plugin p2) -> p1.getName().compareTo(p2.getName())); } // Paper // Paper - rewrite chunk system
            public static final TicketType FUTURE_AWAIT = register("future_await", NO_TIMEOUT, FLAG_LOADING | FLAG_SIMULATION); // Paper
            public static final TicketType CHUNK_LOAD = register("chunk_load", NO_TIMEOUT, FLAG_LOADING); // Paper - moonrise
        """);
        source.insert("before TicketType/hasTimeout()", """
            // Paper start - rewrite chunk system - convert to class
            private long timeout; // Paper - rewrite chunk system - remove final
            private final int flags;

            public TicketType(long timeout, int flags) {
                this.timeout = timeout;
                this.flags = flags;
            } // long timeout, int flags

            public int flags() {
                return this.flags;
            }

            @Override
            public boolean equals(Object obj) {
                if (obj == this) return true;
                if (obj == null || obj.getClass() != this.getClass()) return false;
                var that = (net.minecraft.server.level.TicketType) obj;
                return this.timeout == that.timeout &&
                    this.flags == that.flags;
            }

            @Override
            public int hashCode() {
                return java.util.Objects.hash(timeout, flags);
            }

            @Override
            public String toString() {
                return "TicketType[" +
                    "timeout=" + timeout + ", " +
                    "flags=" + flags + ']';
            }
            // Paper end - rewrite chunk system - convert to class

            // Paper start - chunk-gc config
            public static int PLUGIN_TYPE_TIMEOUT = 600;
            // Paper - rewrite chunk system - convert to class
            public long timeout() {
                return this == PLUGIN ? PLUGIN_TYPE_TIMEOUT : this.timeout;
            }
            // Paper end - chunk-gc config

        """);
        source.replace("TicketType/hasTimeout()/not_equal_to", "        return this.timeout() != NO_TIMEOUT; // Paper - chunk-gc config\n");
        source.insert("after TicketType/Flags/use Target", """
            @org.intellij.lang.annotations.MagicConstant(flags = {FLAG_PERSIST, FLAG_LOADING, FLAG_SIMULATION, FLAG_KEEP_DIMENSION_ACTIVE, FLAG_CAN_EXPIRE_IF_UNLOADED}) // Paper - add back source-retention annotation for IDE
        """);
    }
}
