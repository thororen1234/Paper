package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.trialspawner;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerDetector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PlayerDetector/call isCreative", """
                    level, p -> p.blockPosition().closerThan(pos, requiredPlayerRange) && !p.isCreative() && !p.isSpectator() && p.affectsSpawning // Paper - Affects Spawning API
        """);
    }
}
