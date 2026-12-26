package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NavigationFlying implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NavigationFlying/a(Entity, int)/i", "tail NavigationFlying/a(Entity, int)", """
                return this.a(entity.getChunkCoordinates(), entity, i); // Paper - Forward target entity
        """);
    }
}
