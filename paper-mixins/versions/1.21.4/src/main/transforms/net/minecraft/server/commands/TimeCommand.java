package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TimeCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head TimeCommand/setTime(CommandSourceStack, int)", "after TimeCommand/setTime(CommandSourceStack, int)/call setDayTime", """
                for (ServerLevel serverLevel : io.papermc.paper.configuration.GlobalConfiguration.get().commands.timeCommandAffectsAllWorlds ? source.getServer().getAllLevels() : java.util.List.of(source.getLevel())) { // CraftBukkit - SPIGOT-6496: Only set the time for the world the command originates in // Paper - add config option for spigot's change
                    // serverLevel.setDayTime(time);
                    // CraftBukkit start
                    org.bukkit.event.world.TimeSkipEvent event = new org.bukkit.event.world.TimeSkipEvent(serverLevel.getWorld(), org.bukkit.event.world.TimeSkipEvent.SkipReason.COMMAND, time - serverLevel.getDayTime());
                    org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        serverLevel.setDayTime(serverLevel.getDayTime() + event.getSkipAmount());
                    }
                    // CraftBukkit end
        """);
        source.replace("head TimeCommand/addTime(CommandSourceStack, int)", "after TimeCommand/addTime(CommandSourceStack, int)/plus", """
                for (ServerLevel serverLevel : io.papermc.paper.configuration.GlobalConfiguration.get().commands.timeCommandAffectsAllWorlds ? source.getServer().getAllLevels() : java.util.List.of(source.getLevel())) { // CraftBukkit - SPIGOT-6496: Only set the time for the world the command originates in // Paper - add config option for spigot's change
                    // CraftBukkit start
                    org.bukkit.event.world.TimeSkipEvent event = new org.bukkit.event.world.TimeSkipEvent(serverLevel.getWorld(), org.bukkit.event.world.TimeSkipEvent.SkipReason.COMMAND, amount);
                    org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    if (!event.isCancelled()) {
                        serverLevel.setDayTime(serverLevel.getDayTime() + event.getSkipAmount());
                    }
                    // CraftBukkit end
        """);
    }
}
