package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityHorseSkeleton/bx", "after EntityHorseSkeleton/by", """
            private int by; public int getTrapTime() { return this.by; } // Paper - OBFHELPER
        """);
        source.insert("before EntityHorseSkeleton/eM()", """
            public boolean isTrap() { return this.eM(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityHorseSkeleton/t(boolean)", """
            public void setTrap(boolean trap) { this.t(trap); } // Paper - OBFHELPER
        """);
    }
}
