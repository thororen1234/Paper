package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandFunction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CommandFunction/id", """
            // Paper start
            public co.aikar.timings.Timing timing;
            public co.aikar.timings.Timing getTiming() {
                if (timing == null) {
                    timing = co.aikar.timings.MinecraftTimings.getCommandFunctionTiming(this);
                }
                return timing;
            }
            // Paper end
        """);
    }
}
