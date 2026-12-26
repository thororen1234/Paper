package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillageDoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VillageDoor/d()", """
            public BlockPosition getPosition() { return d(); } // Paper - OBFHELPER
        """);
        source.insert("before VillageDoor/h()", """
            public int getLastSeen() { return h(); } // Paper - OBFHELPER
        """);
        source.insert("before VillageDoor/a(int)", """
            public void setLastSeen(int i) { a(i); } // Paper - OBFHELPER
        """);
    }
}
