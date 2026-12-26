package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEvoker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityEvoker/a(int)", """

            // CraftBukkit start
            public int getSpell() {
                return this.datawatcher.get(EntityEvoker.a).intValue();
            }
            // CraftBukkit end
        """);
    }
}
