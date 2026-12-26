package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockPosition/a(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/equal_to", "before BlockPosition/a(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/return [1/3]", """
                                    this.b = blockposition2; // Paper - use blockposition2 instead of blockposition to prevent infinite loops
        """);
        source.replace("before BlockPosition/a(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/call equals", "before BlockPosition/a(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/type_cast", """
                                } else if (this.b.equals(blockposition3)) { // Paper - use blockposition3 instead of blockposition1 to prevent infinite loops
        """);
        source.insert("before BlockPosition/a(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/if [3/5]", """
                                    // Paper start - use blockposition2 and blockposition3 to prevent infinite loops
                                    /*
        """);
        source.insert("after BlockPosition/a(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/if [2/2]", """
                                    */
                                    if (i < blockposition3.getX()) {
                                        ++i;
                                    } else if (j < blockposition3.getY()) {
                                        i = blockposition2.getX();
                                        ++j;
                                    } else if (k < blockposition3.getZ()) {
                                        i = blockposition2.getX();
                                        j = blockposition2.getY();
                                        ++k;
                                    }
                                    // Paper end
        """);
        source.replace("after BlockPosition/b(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/equal_to", "after BlockPosition/b(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/new BlockPosition.MutableBlockPosition", """
                                    this.b = new BlockPosition.MutableBlockPosition(blockposition2.getX(), blockposition2.getY(), blockposition2.getZ()); // Paper - use blockposition2 instead of blockposition to prevent infinite loops
        """);
        source.replace("before BlockPosition/b(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/call equals", "before BlockPosition/b(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/type_cast", """
                                } else if (this.b.equals(blockposition3)) { // Paper - use blockposition3 instead of blockposition1 to prevent infinite loops
        """);
        source.insert("before BlockPosition/b(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/if [3/5]", """
                                    // Paper start - use blockposition2 and blockposition3 to prevent infinite loops
                                    /*
        """);
        source.insert("after BlockPosition/b(BlockPosition, BlockPosition)/anonymous/iterator()/anonymous/a()/if [2/2]", """
                                    */
                                    if (i < blockposition3.getX()) {
                                        ++i;
                                    } else if (j < blockposition3.getY()) {
                                        i = blockposition2.getX();
                                        ++j;
                                    } else if (k < blockposition3.getZ()) {
                                        i = blockposition2.getX();
                                        j = blockposition2.getY();
                                        ++k;
                                    }
                                    // Paper end
        """);
        source.insert("after BlockPosition/MutableBlockPosition/d", """
                // Paper start
                @Override
                public boolean isValidLocation() {
                    return this.getX() >= -30000000 && this.getZ() >= -30000000 && this.getX() < 30000000 && this.getZ() < 30000000 && this.getY() >= 0 && this.getY() < 256;
                }
                // Paper end
        """);
    }
}
