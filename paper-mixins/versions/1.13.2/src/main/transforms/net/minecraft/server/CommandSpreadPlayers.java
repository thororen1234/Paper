package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSpreadPlayers implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandSpreadPlayers/a(Collection<? extends Entity>)/null_literal", """
                        set.add((ScoreboardTeamBase) null); // CraftBukkit - decompile error
        """);
        source.replace("after CommandSpreadPlayers/a/a(IBlockAccess)/call down", "after CommandSpreadPlayers/a/a(IBlockAccess)/call isAir", """
                    } while (getType(iblockaccess, blockposition).isAir()); // CraftBukkit
        """);
        source.replace("after CommandSpreadPlayers/a/b(IBlockAccess)/call down", "before CommandSpreadPlayers/a/b(IBlockAccess)/call isAir", """
                        iblockdata = getType(iblockaccess, blockposition); // CraftBukkit
        """);
        source.insert("tail CommandSpreadPlayers/a", """

                // CraftBukkit start - add a version of getType which force loads chunks
                private static IBlockData getType(IBlockAccess iblockaccess, BlockPosition position) {
                    ((ChunkProviderServer) ((World) iblockaccess).chunkProvider).getChunkAt(position.getX() >> 4, position.getZ() >> 4, true, true);
                    return iblockaccess.getType(position);
                }
                // CraftBukkit end
        """);
    }
}
