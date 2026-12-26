package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkShriekerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SculkShriekerBlockEntity/tryGetPlayer(Entity)/entity", """
                // Paper start - ensure level is the same for sculk events
                final ServerPlayer player = tryGetPlayer0(entity);
                return player != null && player.level == entity.level ? player : null;
            }
            @Nullable
            private static ServerPlayer tryGetPlayer0(@Nullable Entity entity) {
                // Paper end
        """);
    }
}
