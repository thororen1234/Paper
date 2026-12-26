package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Marker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Marker/addPassenger(Entity)", "tail Marker/addPassenger(Entity)", """
            protected boolean addPassenger(Entity passenger) { // Paper - fix return type
                return false; // Paper
        """);
    }
}
