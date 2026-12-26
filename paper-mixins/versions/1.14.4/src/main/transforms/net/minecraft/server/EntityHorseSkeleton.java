package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityHorseSkeleton/bJ", "after EntityHorseSkeleton/bK", """
            private int bK;public int getTrapTime() { return this.bK; } // Paper - OBFHELPER
        """);
        source.insert("before EntityHorseSkeleton/dV()", """
            public boolean isTrap() { return this.dV(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityHorseSkeleton/r(boolean)", """
            public void setTrap(boolean trap) { this.r(trap); } // Paper - OBFHELPER
        """);
    }
}
