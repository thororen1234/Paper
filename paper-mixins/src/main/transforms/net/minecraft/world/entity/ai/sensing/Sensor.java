package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Sensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Sensor/timeToTick", "    private final String configKey; // Paper - configurable sensor tick rate and timings\n");
        source.insert("before Sensor/<init>(int)/use this", """
                // Paper start - configurable sensor tick rate and timings
                String key = this.getClass().getName();
                int lastSeparator = key.lastIndexOf('.');
                if (lastSeparator != -1) {
                    key = key.substring(lastSeparator + 1);
                }
                this.configKey = key.toLowerCase(java.util.Locale.ROOT);
                // Paper end
        """);
        source.replace("Sensor/tick(ServerLevel, E)/access scanRate", """
                    this.timeToTick = java.util.Objects.requireNonNullElse(level.paperConfig().tickRates.sensor.get(body.getType(), this.configKey), this.scanRate); // Paper - configurable sensor tick rate and timings
        """);
    }
}
