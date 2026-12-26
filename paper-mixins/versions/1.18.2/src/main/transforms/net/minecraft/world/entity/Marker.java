package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Marker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Marker/addPassenger(Entity)", "head Marker/addPassenger(Entity)/block", """
            protected boolean addPassenger(Entity passenger) { // Paper - fix upstream
        """);
        source.insert("tail Marker/addPassenger(Entity)", """
                return false; // Paper - fix upstream
        """);
    }
}
