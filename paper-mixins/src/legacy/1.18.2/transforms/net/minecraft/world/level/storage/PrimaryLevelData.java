package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PrimaryLevelData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PrimaryLevelData/setThundering(boolean)/modifiers", """
                // Paper start
                this.setThundering(thundering, org.bukkit.event.weather.ThunderChangeEvent.Cause.UNKNOWN);
            }
            public void setThundering(boolean thundering, org.bukkit.event.weather.ThunderChangeEvent.Cause cause) {
                // Paper end
        """);
        source.replace("PrimaryLevelData/setThundering(boolean)/thunder", """
                    ThunderChangeEvent thunder = new ThunderChangeEvent(world, thundering, cause); // Paper
        """);
        source.insert("after PrimaryLevelData/setRaining(boolean)/raining", """
                // Paper start
                this.setRaining(raining, org.bukkit.event.weather.WeatherChangeEvent.Cause.UNKNOWN);
            }

            public void setRaining(boolean raining, org.bukkit.event.weather.WeatherChangeEvent.Cause cause) {
                // Paper end
        """);
        source.replace("PrimaryLevelData/setRaining(boolean)/weather", """
                    WeatherChangeEvent weather = new WeatherChangeEvent(world, raining, cause); // Paper
        """);
    }
}
