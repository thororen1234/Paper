package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CatSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CatSpawner/spawnCat(BlockPos, ServerLevel, boolean)/call finalizeSpawn", """
                    cat.snapTo(spawnPos, 0.0F, 0.0F); // Paper - move up - Fix MC-147659
        """);
        source.replace("CatSpawner/spawnCat(BlockPos, ServerLevel, boolean)/call snapTo", "");
    }
}
