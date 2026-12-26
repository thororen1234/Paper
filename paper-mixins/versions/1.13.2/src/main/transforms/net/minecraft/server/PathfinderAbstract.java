package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PathfinderAbstract/b", """
            public World world; // Paper
        """);
        source.insert("after PathfinderAbstract/a(IBlockAccess, EntityInsentient)/access a", """
                if (iblockaccess instanceof World) world = (World) iblockaccess; // Paper
        """);
    }
}
