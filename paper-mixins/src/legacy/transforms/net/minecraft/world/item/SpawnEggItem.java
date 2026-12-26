package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnEggItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpawnEggItem/useOn(UseOnContext)/spawner", """
                        if (world.paperConfig().entities.spawning.disableMobSpawnerSpawnEggTransformation) return InteractionResult.FAIL; // Paper - Allow disabling mob spawner spawn egg transformation

        """);
    }
}
