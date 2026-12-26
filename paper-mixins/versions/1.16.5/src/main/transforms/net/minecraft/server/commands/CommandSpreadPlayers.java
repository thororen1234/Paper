package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSpreadPlayers implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandSpreadPlayers/a(Collection<? extends Entity>)/null_literal", """
                        set.add((ScoreboardTeamBase) null); // CraftBukkit - decompile error
        """);
        source.replace("after CommandSpreadPlayers/a/a(IBlockAccess, int)/call c [2/2]", "before CommandSpreadPlayers/a/a(IBlockAccess, int)/if", """
                        flag1 = getType(iblockaccess, blockposition_mutableblockposition).isAir(); // CraftBukkit
        """);
        source.replace("after CommandSpreadPlayers/a/b(IBlockAccess, int)/minus", "before CommandSpreadPlayers/a/b(IBlockAccess, int)/material", """
                    IBlockData iblockdata = getType(iblockaccess, blockposition); // CraftBukkit
        """);
        source.insert("tail CommandSpreadPlayers/a", """

                // CraftBukkit start - add a version of getType which force loads chunks
                private static IBlockData getType(IBlockAccess iblockaccess, BlockPosition position) {
                    ((WorldServer) iblockaccess).getChunkProvider().getChunkAt(position.getX() >> 4, position.getZ() >> 4, true);
                    return iblockaccess.getType(position);
                }
                // CraftBukkit end
        """);
    }
}
