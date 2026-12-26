package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandTp implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandTp/execute(ICommandListener, String[])/if [16/17]", "tail CommandTp/execute(ICommandListener, String[])/block [22/24]", """
                        // CraftBukkit Start
                        // Use Bukkit teleport method in all cases. It has cross dimensional handling, events
                        if (((Entity) object).getBukkitEntity().teleport(entity.getBukkitEntity(), org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.COMMAND)) {
                            a(icommandlistener, this, "commands.tp.success", new Object[]{((Entity) object).getName(), entity.getName()});
                            // CraftBukkit End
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
