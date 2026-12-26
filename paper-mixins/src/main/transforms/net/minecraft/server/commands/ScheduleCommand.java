package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScheduleCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("ScheduleCommand/call map", """
                    c.getSource().getLevel().scheduledEvents.getEventsIds().stream().map(Identifier::parse), p // Paper - Make schedule command per-world
            """);
        } else {
            source.replace("ScheduleCommand/call map", """
                    (server, var1, builder) -> SuggestionContext.suggestResource(((net.minecraft.server.level.ServerLevel) var1.getSource().level()).scheduledEvents.getEventsIds().stream().map(Identifier::parse), builder) // Paper - Make schedule command per-world
            """);
        }
        source.replace("ScheduleCommand/schedule(CommandSourceStack, Pair<Identifier, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>>, int, boolean)/call getServer", """
                TimerQueue<MinecraftServer> queue = source.getLevel().scheduledEvents; // CraftBukkit - SPIGOT-6667: Use world specific function timer
        """);
        source.replace("ScheduleCommand/remove(CommandSourceStack, Identifier)/call remove", """
                int count = source.getLevel().scheduledEvents.remove(stringId); // Paper - Make schedule command per-world
        """);
    }
}
