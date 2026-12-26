package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderSignal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityEnderSignal/a", "after EntityEnderSignal/e", """
            public double a; // CraftBukkit private -> public // PAIL rename targetX
            public double b; // CraftBukkit private -> public // PAIL rename targetY
            public double c; // CraftBukkit private -> public // PAIL rename targetZ
            public int d; // CraftBukkit private -> public // PAIL rename despawnTimer
            public boolean e; // CraftBukkit private -> public // PAIL rename shouldDropItem
        """);
    }
}
