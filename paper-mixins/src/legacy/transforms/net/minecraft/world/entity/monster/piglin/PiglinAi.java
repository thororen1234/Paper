package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PiglinAi implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head PiglinAi/angerNearbyPiglins(Player, boolean)", """
                if (!player.level.paperConfig.piglinsGuardChests) return; // Paper
        """);
    }
}
