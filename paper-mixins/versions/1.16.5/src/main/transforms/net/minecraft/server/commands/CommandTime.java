package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandTime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access level", """

        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.event.world.TimeSkipEvent;
        // CraftBukkit end
        """);
        source.replace("CommandTime/a(CommandListenerWrapper, int)/call setDayTime", """
                    // CraftBukkit start
                    TimeSkipEvent event = new TimeSkipEvent(worldserver.getWorld(), TimeSkipEvent.SkipReason.COMMAND, i - worldserver.getDayTime());
                    Bukkit.getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        worldserver.setDayTime((long) worldserver.getDayTime() + event.getSkipAmount());
                    }
                    // CraftBukkit end
        """);
        source.replace("CommandTime/b(CommandListenerWrapper, int)/plus", """
                    // CraftBukkit start
                    TimeSkipEvent event = new TimeSkipEvent(worldserver.getWorld(), TimeSkipEvent.SkipReason.COMMAND, i);
                    Bukkit.getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        worldserver.setDayTime(worldserver.getDayTime() + event.getSkipAmount());
                    }
                    // CraftBukkit end
        """);
    }
}
