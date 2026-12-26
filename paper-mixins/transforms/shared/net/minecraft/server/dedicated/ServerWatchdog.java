package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerWatchdog implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerWatchdog/run()/call getAsString", """
                        serverStats.setDetail("Overworld random tick rate", () -> this.server.overworld().getGameRules().getAsString(GameRules.RANDOM_TICK_SPEED)); // Paper - per-level GameRules
        """);
    }
}
