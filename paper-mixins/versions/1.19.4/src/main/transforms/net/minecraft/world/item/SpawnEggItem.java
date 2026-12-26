package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnEggItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SpawnEggItem/useOn(UseOnContext)/call is", """
                    if (!world.paperConfig().entities.spawning.disableMobSpawnerSpawnEggTransformation && iblockdata.is(Blocks.SPAWNER)) { // Paper
        """);
    }
}
