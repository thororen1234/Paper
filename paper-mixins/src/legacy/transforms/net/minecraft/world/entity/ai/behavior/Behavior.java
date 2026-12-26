package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Behavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Behavior/maxDuration", """
            // Paper start - configurable behavior tick rate and timings
            private final String configKey;
            private final co.aikar.timings.Timing timing;
            // Paper end - configurable behavior tick rate and timings
        """);
        source.insert("tail Behavior/<init>(Map<MemoryModuleType<?>, MemoryStatus>, int, int)",
        //? if >= 1.20.6 {
            """
                // Paper start - configurable behavior tick rate and timings
                String key = io.papermc.paper.util.MappingEnvironment.reobf() ? io.papermc.paper.util.ObfHelper.INSTANCE.deobfClassName(this.getClass().getName()) : this.getClass().getName();
                int lastSeparator = key.lastIndexOf('.');
                if (lastSeparator != -1) {
                    key = key.substring(lastSeparator + 1);
                }
                this.configKey = key.toLowerCase(java.util.Locale.ROOT);
                this.timing = co.aikar.timings.MinecraftTimings.getBehaviorTimings(configKey);
                // Paper end - configurable behavior tick rate and timings
        """);
        //?} else {
        /*    """
                // Paper start - configurable behavior tick rate and timings
                String key = io.papermc.paper.util.ObfHelper.INSTANCE.deobfClassName(this.getClass().getName());
                int lastSeparator = key.lastIndexOf('.');
                if (lastSeparator != -1) {
                    key = key.substring(lastSeparator + 1);
                }
                this.configKey = key.toLowerCase(java.util.Locale.ROOT);
                this.timing = co.aikar.timings.MinecraftTimings.getBehaviorTimings(configKey);
                // Paper end - configurable behavior tick rate and timings
        """);
        *///?}
        source.insert("before Behavior/tryStart(ServerLevel, E, long)/if", """
                // Paper start - configurable behavior tick rate and timings
                int tickRate = java.util.Objects.requireNonNullElse(world.paperConfig().tickRates.behavior.get(entity.getType(), this.configKey), -1);
                if (tickRate > -1 && time < this.endTimestamp + tickRate) {
                    return false;
                }
                // Paper end - configurable behavior tick rate and timings
        """);
        source.insert("after Behavior/tryStart(ServerLevel, E, long)/type_cast", """
                    this.timing.startTiming(); // Paper - behavior timings
        """);
        source.insert("after Behavior/tryStart(ServerLevel, E, long)/call start", """
                    this.timing.stopTiming(); // Paper - behavior timings
        """);
        source.insert("before Behavior/tickOrStop(ServerLevel, E, long)/if", """
                this.timing.startTiming(); // Paper - behavior timings
        """);
        source.insert("tail Behavior/tickOrStop(ServerLevel, E, long)", """
                this.timing.stopTiming(); // Paper - behavior timings
        """);
    }
}
