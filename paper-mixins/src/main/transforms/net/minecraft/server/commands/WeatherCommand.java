package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WeatherCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WeatherCommand/setClear(CommandSourceStack, int)/call getServer", """
                source.getServer().setWeatherParameters(source.getLevel(), getDuration(source, duration, ServerLevel.RAIN_DELAY), 0, false, false); // CraftBukkit - SPIGOT-7680: per-world
        """);
        source.replace("WeatherCommand/setRain(CommandSourceStack, int)/call getServer", """
                source.getServer().setWeatherParameters(source.getLevel(), 0, getDuration(source, duration, ServerLevel.RAIN_DURATION), true, false); // CraftBukkit - SPIGOT-7680: per-world
        """);
        source.replace("WeatherCommand/setThunder(CommandSourceStack, int)/call getServer", """
                source.getServer().setWeatherParameters(source.getLevel(), 0, getDuration(source, duration, ServerLevel.THUNDER_DURATION), true, true); // CraftBukkit - SPIGOT-7680: per-world
        """);
    }
}
