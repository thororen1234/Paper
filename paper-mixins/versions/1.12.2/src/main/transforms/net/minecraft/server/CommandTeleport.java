package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandTeleport implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CommandTeleport/a(Entity, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber)/call stopRiding", "after CommandTeleport/a(Entity, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber, CommandAbstract.CommandNumber)/access playerConnection", """
                    ((EntityPlayer) entity).playerConnection.a(commandabstract_commandnumber.a(), commandabstract_commandnumber1.a(), commandabstract_commandnumber2.a(), f, f1, enumset, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.COMMAND); // CraftBukkit
        """);
        source.insert("tail CommandTeleport", """

            // CraftBukkit start - fix decompile error
            @Override
            public int compareTo(ICommand o) {
                return a((ICommand) o);
            }
            // CraftBukkit end
        """);
    }
}
