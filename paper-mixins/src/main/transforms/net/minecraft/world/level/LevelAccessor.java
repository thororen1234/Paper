package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelAccessor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LevelAccessor/gameEvent(ResourceKey<GameEvent>, BlockPos, GameEvent.Context)", """

            net.minecraft.server.level.ServerLevel getMinecraftWorld(); // CraftBukkit
        """);
    }
}
