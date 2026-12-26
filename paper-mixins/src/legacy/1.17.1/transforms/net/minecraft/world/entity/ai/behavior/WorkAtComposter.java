package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorkAtComposter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WorkAtComposter/makeBread(Villager)/call isEmpty", """
                            entity.forceDrops = true; // Paper
        """);
        source.insert("after WorkAtComposter/makeBread(Villager)/float_literal", """
                            entity.forceDrops = false; // Paper
        """);
    }
}
