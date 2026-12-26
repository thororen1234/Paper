package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandTp implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.10.2 {
            "before CommandTp/execute(MinecraftServer, ICommandListener, String[])/if [6/7]", "before CommandTp/execute(MinecraftServer, ICommandListener, String[])/call a [10/10]",
            //?} else {
            /*"before CommandTp/execute(MinecraftServer, ICommandListener, String[])/if [14/15]", "before CommandTp/execute(MinecraftServer, ICommandListener, String[])/call a [14/14]",
            *///?}
            """
                        // CraftBukkit Start
                        // Use Bukkit teleport method in all cases. It has cross dimensional handling, events
                        if (((Entity) object).getBukkitEntity().teleport(entity.getBukkitEntity(), org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.COMMAND)) {
        """);
        source.insert(
            //? if >= 1.10.2 {
            "tail CommandTp/execute(MinecraftServer, ICommandListener, String[])/block [11/13]",
            //?} else {
            /*"tail CommandTp/execute(MinecraftServer, ICommandListener, String[])/block [20/22]",
            *///?}
            """
                            // CraftBukkit End
        """);
        //? if >= 1.11.2 {
        source.replace("after CommandTp/a(Entity, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber)/call stopRiding", "after CommandTp/a(Entity, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber)/access playerConnection", """
                    ((EntityPlayer) entity).playerConnection.a(commandabstract_commandnumber.b(), commandabstract_commandnumber1.b(), commandabstract_commandnumber2.b(), f, f1, enumset, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.COMMAND); // CraftBukkit
        """);
        //?}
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
