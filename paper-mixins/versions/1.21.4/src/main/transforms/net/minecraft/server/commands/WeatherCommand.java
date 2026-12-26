package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WeatherCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WeatherCommand/getDuration(CommandSourceStack, int, IntProvider)", "tail WeatherCommand/getDuration(CommandSourceStack, int, IntProvider)", """
                return time == -1 ? timeProvider.sample(source.getLevel().getRandom()) : time; // CraftBukkit - SPIGOT-7680: per-world
        """);
        source.replace("head WeatherCommand/setClear(CommandSourceStack, int)", "after WeatherCommand/setClear(CommandSourceStack, int)/int_literal", """
                source.getLevel().setWeatherParameters(getDuration(source, time, ServerLevel.RAIN_DELAY), 0, false, false); // CraftBukkit - SPIGOT-7680: per-world
        """);
        source.replace("head WeatherCommand/setRain(CommandSourceStack, int)", "after WeatherCommand/setRain(CommandSourceStack, int)/int_literal", """
                source.getLevel().setWeatherParameters(0, getDuration(source, time, ServerLevel.RAIN_DURATION), true, false); // CraftBukkit - SPIGOT-7680: per-world
        """);
        source.replace("head WeatherCommand/setThunder(CommandSourceStack, int)", "after WeatherCommand/setThunder(CommandSourceStack, int)/int_literal", """
                source.getLevel().setWeatherParameters(0, getDuration(source, time, ServerLevel.THUNDER_DURATION), true, true); // CraftBukkit - SPIGOT-7680: per-world
        """);
    }
}
