package io.papermc.paper.transforms.net.minecraft.world.entity.monster.warden;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AngerManagement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after AngerManagement/increaseAnger(Entity, int)/anger", "after AngerManagement/increaseAnger(Entity, int)/plus", """
                    return Math.min(150, (anger == null ? 0 : anger) + amount); // Paper - diff on change
        """);
    }
}
