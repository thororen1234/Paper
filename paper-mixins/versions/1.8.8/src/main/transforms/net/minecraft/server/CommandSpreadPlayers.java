package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSpreadPlayers implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CommandSpreadPlayers/Location2D", """
            // CraftBukkit start - fix decompile error
            @Override
            public int compareTo(ICommand o) {
                return a(o);
            }
            // CraftBukkit end

        """);
        source.replace("after CommandSpreadPlayers/Location2D/a(World)/call down", "after CommandSpreadPlayers/Location2D/a(World)/equal_to", """
                    } while (getType(world, blockposition).getBlock().getMaterial() == Material.AIR); // CraftBukkit
        """);
        source.replace("after CommandSpreadPlayers/Location2D/b(World)/call down", "before CommandSpreadPlayers/Location2D/b(World)/equal_to", """
                        material = getType(world, blockposition).getBlock().getMaterial(); // CraftBukkit
        """);
        source.insert("tail CommandSpreadPlayers/Location2D", """

                // CraftBukkit start - add a version of getType which force loads chunks
                private static IBlockData getType(World world, BlockPosition position) {
                    ((ChunkProviderServer) world.chunkProvider).getChunkAt(position.getX() >> 4, position.getZ() >> 4);
                    return world.getType(position);
                }
                // CraftBukkit end
        """);
    }
}
