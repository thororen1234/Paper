package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityChicken implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EntityChicken/movementTick()", """
                // CraftBukkit start
                if (this.isChickenJockey()) {
                    this.persistent = !this.isTypeNotPersistent();
                }
                // CraftBukkit end
        """);
        source.insert("after EntityChicken/movementTick()/minus", """
                    this.forceDrops = true; // CraftBukkit
        """);
        source.insert("before EntityChicken/movementTick()/call nextInt", """
                    this.forceDrops = false; // CraftBukkit
        """);
        source.replace("head EntityChicken/createChild(EntityAgeable)", "tail EntityChicken/createChild(EntityAgeable)", """
                return EntityTypes.CHICKEN.create(world); // Paper
        """);
    }
}
