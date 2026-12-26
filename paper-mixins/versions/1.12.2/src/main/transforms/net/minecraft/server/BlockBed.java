package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockBed/a(World, BlockPosition, int)/j", """
                // Paper - replace whole method
                int radius = world.paperConfig.bedSearchRadius;
                for (int r = 1; r <= radius; r++) {
                    int x = -r;
                    int z = r;

                    // Iterates the edge of half of the box; then negates for other half.
                    while (x <= r && z > -r) {
                        for (int y = -1; y <= 1; y++) {
                            BlockPosition pos = blockposition.add(x, y, z);
                            if (isSafeRespawn(world, pos)) {
                                if (i-- <= 0) {
                                    return pos;
                                }
                            }
                            pos = blockposition.add(-x, y, -z);
                            if (isSafeRespawn(world, pos)) {
                                if (i-- <= 0) {
                                    return pos;
                                }
                            }

                            pos = blockposition.add(enumdirection.getAdjacentX() + x, y, enumdirection.getAdjacentZ() + z);
                            if (isSafeRespawn(world, pos)) {
                                if (i-- <= 0) {
                                    return pos;
                                }
                            }

                            pos = blockposition.add(enumdirection.getAdjacentX() - x, y, enumdirection.getAdjacentZ() - z);
                            if (isSafeRespawn(world, pos)) {
                                if (i-- <= 0) {
                                    return pos;
                                }
                            }
                        }
                        if (x < r) {
                            x++;
                        } else {
                            z--;
                        }
                    }
                }

                return null; /* // Paper comment out
        """);
        source.replace("before BlockBed/a(World, BlockPosition, int)/null_literal", "tail BlockBed/a(World, BlockPosition, int)", """
                return null;*/ // Paper
        """);
        source.insert("before BlockBed/b(World, BlockPosition)", """
            protected static boolean isSafeRespawn(World world, BlockPosition blockposition) { // Paper - OBFHELPER + behavior improvement
                return b(world, blockposition) && world.getType(blockposition.down()).getMaterial().isBuildable(); // Paper - ensure solid block
            }
        """);
    }
}
