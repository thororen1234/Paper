package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractSchoolingFish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head AbstractSchoolingFish/stopFollowing()", """
                if (this.leader == null) return; // Paper - Avoid NPE, plugins can now set the leader and certain fish goals might cause this method to be called
        """);
    }
}
