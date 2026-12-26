package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockPosition/b(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/access c", "after BlockPosition/b(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/access e", """
                                    // PaperSpigot start
                                    this.b.setX(i);
                                    this.b.setY(j);
                                    this.b.setZ(k);
                                    // PaperSpigot stop
        """);
        source.insert("before BlockPosition/MutableBlockPosition/c", """
                // PaperSpigot start - remove our overriding variables
                /*
        """);
        source.insert("after BlockPosition/MutableBlockPosition/e", """
                */

                public void setX(int x) {
                    ((BaseBlockPosition) this).a = x;
                }

                public void setY(int y) {
                    ((BaseBlockPosition) this).c = y;
                }

                public void setZ(int z) {
                    ((BaseBlockPosition) this).d = z;
                }
                // PaperSpigot end
        """);
        source.replace("after BlockPosition/MutableBlockPosition/<init>(int, int, int)/call super", "tail BlockPosition/MutableBlockPosition/<init>(int, int, int)", """
                    // PaperSpigot start - modify base x,y,z
                    this.setX(i);
                    this.setY(j);
                    this.setZ(k);
        """);
        source.insert("before BlockPosition/MutableBlockPosition/getX()", """
                /*
        """);
        source.insert("after BlockPosition/MutableBlockPosition/getZ()", """
                */
        """);
        source.replace("head BlockPosition/MutableBlockPosition/c(int, int, int)", "before BlockPosition/MutableBlockPosition/c(int, int, int)/return", """
                    setX(i);
                    setY(j);
                    setZ(k);
                    // PaperSpigot end
        """);
    }
}
