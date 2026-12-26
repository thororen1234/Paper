package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFireworks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemFireworks/a(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/call addEntity", """
                    entityfireworks.spawningEntity = entityhuman.getUniqueID(); // Paper
        """);
        source.insert("before ItemFireworks/a(World, EntityHuman, EnumHand)/call addEntity", """
                        entityfireworks.spawningEntity = entityhuman.getUniqueID(); // Paper
        """);
    }
}
