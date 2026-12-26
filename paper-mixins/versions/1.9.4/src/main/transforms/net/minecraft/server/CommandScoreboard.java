package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandScoreboard implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CommandScoreboard/f(ICommandListener, String[], int, MinecraftServer)/s2", """
                                if (!entity.world.paperConfig.nonPlayerEntitiesOnScoreboards && !(entity instanceof EntityHuman)) { continue; } // Paper
        """);
    }
}
