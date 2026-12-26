package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityHorseSkeleton/bG", "after EntityHorseSkeleton/bH", """
            private int bH; public int getTrapTime() { return this.bH; } // Paper - OBFHELPER
        """);
        source.insert("before EntityHorseSkeleton/eq()", """
            public boolean isTrap() { return this.eq(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityHorseSkeleton/r(boolean)", """
            public void setTrap(boolean trap) { this.r(trap); } // Paper - OBFHELPER
        """);
    }
}
