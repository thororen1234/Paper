package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Path implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Path/reached", """
            public boolean hasNext() { return getNextNodeIndex() < this.nodes.size(); } // Paper - Mob Pathfinding API
        """);
    }
}
