package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandTp implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandTp/execute(MinecraftServer, ICommandListener, String[])/if [14/15]", "before CommandTp/execute(MinecraftServer, ICommandListener, String[])/call a [14/14]", """
                        // CraftBukkit Start
                        // Use Bukkit teleport method in all cases. It has cross dimensional handling, events
                        if (((Entity) object).getBukkitEntity().teleport(entity.getBukkitEntity(), org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.COMMAND)) {
        """);
        source.insert("tail CommandTp/execute(MinecraftServer, ICommandListener, String[])/block [20/22]", """
                            // CraftBukkit End
        """);
        source.replace("head CommandTp/tabComplete(MinecraftServer, ICommandListener, String[], BlockPosition)", "tail CommandTp/tabComplete(MinecraftServer, ICommandListener, String[], BlockPosition)", """
                return astring.length != 1 && astring.length != 2 ? Collections.<String>emptyList() : a(astring, minecraftserver.getPlayers()); // CraftBukkit - decompile error
        """);
        source.insert("tail CommandTp", """

            // CraftBukkit start - fix decompile error
            @Override
            public int compareTo(ICommand o) {
                return a((ICommand) o);
            }
            // CraftBukkit end
        """);
    }
}
