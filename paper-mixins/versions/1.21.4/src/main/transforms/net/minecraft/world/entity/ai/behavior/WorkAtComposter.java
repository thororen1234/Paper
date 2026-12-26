package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorkAtComposter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorkAtComposter/makeBread(ServerLevel, Villager)/use level", """
                            villager.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after WorkAtComposter/makeBread(ServerLevel, Villager)/use level", """
                            villager.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
    }
}
