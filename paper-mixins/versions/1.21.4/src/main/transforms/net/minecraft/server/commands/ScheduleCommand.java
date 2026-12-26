package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScheduleCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ScheduleCommand/use builder", """
                context.getSource().getLevel().serverLevelData.getScheduledEvents().getEventsIds(), builder // Paper - Make schedule command per-world
        """);
        source.replace("ScheduleCommand/schedule(CommandSourceStack, Pair<ResourceLocation, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>>, int, boolean)/call getServer", """
                    TimerQueue<MinecraftServer> scheduledEvents = source.getLevel().serverLevelData.overworldData().getScheduledEvents(); // CraftBukkit - SPIGOT-6667: Use world specific function timer
        """);
        source.replace("head ScheduleCommand/remove(CommandSourceStack, String)", "after ScheduleCommand/remove(CommandSourceStack, String)/i", """
                int i = source.getLevel().serverLevelData.overworldData().getScheduledEvents().remove(function); // Paper - Make schedule command per-world
        """);
    }
}
