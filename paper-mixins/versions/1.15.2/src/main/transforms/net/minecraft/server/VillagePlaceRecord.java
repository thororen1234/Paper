package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagePlaceRecord implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VillagePlaceRecord/b()", """
            protected final boolean decreaseVacancy() { return b(); } // Paper - OBFHELPER
        """);
        source.insert("before VillagePlaceRecord/c()", """
            protected final boolean increaseVacancy() { return c(); } // Paper - OBFHELPER
        """);
        source.insert("before VillagePlaceRecord/d()", """
            public final boolean hasVacancy() { return d(); } // Paper - OBFHELPER
        """);
        source.insert("before VillagePlaceRecord/e()", """
            public final boolean isOccupied() { return e(); } // Paper - OBFHELPER
        """);
        source.insert("before VillagePlaceRecord/f()", """
            public final BlockPosition getPosition() { return f(); } // Paper
        """);
    }
}
