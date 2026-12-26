package io.papermc.paper.transforms.net.minecraft.world.entity.animal.happyghast;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HappyGhast implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before HappyGhast/removePassenger(Entity)/passenger", "after HappyGhast/removePassenger(Entity)/call removePassenger", """
            // Paper start - Force entity dismount during teleportation
            protected boolean removePassenger(final Entity passenger, final boolean suppressCancellation) {
                if (!super.removePassenger(passenger, suppressCancellation)) {
                    return false;
                }
                // Paper end - Force entity dismount during teleportation
        """);
        source.insert("tail HappyGhast/removePassenger(Entity)", "        return true; // Paper\n");
    }
}
