package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Sensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Sensor/timeToTick", """
            // Paper start - configurable sensor tick rate and timings
            private final String configKey;
            private final co.aikar.timings.Timing timing;
            // Paper end
        """);
        source.insert("head Sensor/<init>(int)", """
                // Paper start - configurable sensor tick rate and timings
                String key = io.papermc.paper.util.ObfHelper.INSTANCE.deobfClassName(this.getClass().getName());
                int lastSeparator = key.lastIndexOf('.');
                if (lastSeparator != -1) {
                    key = key.substring(lastSeparator + 1);
                }
                this.configKey = key.toLowerCase(java.util.Locale.ROOT);
                this.timing = co.aikar.timings.MinecraftTimings.getSensorTimings(configKey, senseInterval);
                // Paper end
        """);
        source.replace("Sensor/tick(ServerLevel, E)/type_cast",
        //? if >= 1.19.4 {
            """
                    // Paper start - configurable sensor tick rate and timings
                    this.timeToTick = java.util.Objects.requireNonNullElse(world.paperConfig().tickRates.sensor.get(entity.getType(), this.configKey), this.scanRate);
                    this.timing.startTiming();
                    // Paper end
        """);
        //?} else {
        /*    """
                    // Paper start - configurable sensor tick rate and timings
                    this.timeToTick = world.paperConfig.getSensorTickRate(this.configKey, entity.getType().id, this.scanRate);
                    this.timing.startTiming();
                    // Paper end
        """);
        *///?}
        source.insert("after Sensor/tick(ServerLevel, E)/call doTick", """
                    this.timing.stopTiming(); // Paper - sensor timings
        """);
    }
}
