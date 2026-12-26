package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityHorseSkeleton/bN", "after EntityHorseSkeleton/bO", """
            private int bO; public int getTrapTime() { return this.bO; } // Paper - OBFHELPER
        """);
        source.insert("before EntityHorseSkeleton/dy()", """
            public boolean isTrap() { return this.dy(); } // Paper - OBFHELPER
        """);
        source.insert("before EntityHorseSkeleton/s(boolean)", """
            public void setTrap(boolean trap) { this.s(trap); } // Paper - OBFHELPER
        """);
        source.replace("head EntityHorseSkeleton/createChild(EntityAgeable)/block", "tail EntityHorseSkeleton/createChild(EntityAgeable)", """
                return EntityTypes.SKELETON_HORSE.create(world); // Paper
        """);
    }
}
