package io.papermc.paper.transforms.net.minecraft.gametest.framework;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TestCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head TestCommand/resetGameTestInfo(GameTestInfo)", "after TestCommand/resetGameTestInfo(GameTestInfo)/entity", """
                gameTestInfo.getLevel().getEntities(null, gameTestInfo.getStructureBounds()).stream().forEach(entity -> entity.remove(Entity.RemovalReason.DISCARDED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DISCARD)); // Paper
        """);
    }
}
