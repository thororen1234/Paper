package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScheduleCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ScheduleCommand/type_cast", """
                return SharedSuggestionProvider.suggest((Iterable) ((net.minecraft.commands.CommandSourceStack) commandcontext.getSource()).getLevel().serverLevelData.getScheduledEvents().getEventsIds(), suggestionsbuilder); // Paper - Make schedule command per-world
        """);
        source.replace("head ScheduleCommand/remove(CommandSourceStack, String)", "after ScheduleCommand/remove(CommandSourceStack, String)/i", """
                int i = source.getLevel().serverLevelData.getScheduledEvents().remove(eventName); // Paper - Make schedule command per-world
        """);
    }
}
