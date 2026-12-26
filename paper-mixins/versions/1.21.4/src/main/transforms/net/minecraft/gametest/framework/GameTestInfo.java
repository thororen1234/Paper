package io.papermc.paper.transforms.net.minecraft.gametest.framework;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameTestInfo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GameTestInfo/succeed()/call remove", """
                    entitiesOfClass.forEach(entity -> entity.remove(Entity.RemovalReason.DISCARDED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DISCARD)); // Paper
        """);
    }
}
