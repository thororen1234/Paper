package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TimeCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head TimeCommand/setTime(CommandSourceStack, int)", "after TimeCommand/setTime(CommandSourceStack, int)/iterator", """
                Iterator iterator = io.papermc.paper.configuration.GlobalConfiguration.get().commands.timeCommandAffectsAllWorlds ? source.getServer().getAllLevels().iterator() : com.google.common.collect.Iterators.singletonIterator(source.getLevel()); // CraftBukkit - SPIGOT-6496: Only set the time for the world the command originates in // Paper - add config option for spigot's change
        """);
        source.replace("head TimeCommand/addTime(CommandSourceStack, int)", "after TimeCommand/addTime(CommandSourceStack, int)/iterator", """
                Iterator iterator = io.papermc.paper.configuration.GlobalConfiguration.get().commands.timeCommandAffectsAllWorlds ? source.getServer().getAllLevels().iterator() : com.google.common.collect.Iterators.singletonIterator(source.getLevel()); // CraftBukkit - SPIGOT-6496: Only set the time for the world the command originates in // Paper - add config option for spigot's change
        """);
    }
}
