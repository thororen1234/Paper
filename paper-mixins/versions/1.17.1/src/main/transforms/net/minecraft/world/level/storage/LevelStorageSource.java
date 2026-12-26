package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelStorageSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LevelStorageSource/LevelStorageAccess/getDimensionPath(ResourceKey<Level>)", """
                // Paper start - copied from vanilla before below CB diff
                public File getDimensionPathForLegacyConversion(ResourceKey<Level> key) {
                    return DimensionType.getStorageFolder(key, this.levelPath.toFile());
                }
                // Paper end

        """);
    }
}
