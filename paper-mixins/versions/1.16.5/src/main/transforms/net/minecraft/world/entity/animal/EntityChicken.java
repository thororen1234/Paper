package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityChicken implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityChicken/movementTick()/modifiers", """
                // CraftBukkit start
                if (this.isChickenJockey()) {
                    this.persistent = !this.isTypeNotPersistent(0);
                }
                // CraftBukkit end
        """);
        source.insert("after EntityChicken/movementTick()/minus", """
                    this.forceDrops = true; // CraftBukkit
        """);
        source.insert("before EntityChicken/movementTick()/call nextInt", """
                    this.forceDrops = false; // CraftBukkit
        """);
    }
}
