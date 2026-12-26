package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityChicken implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EntityChicken/n()", """
                // CraftBukkit start
                if (this.isChickenJockey()) {
                    this.persistent = !this.isTypeNotPersistent();
                }
                // CraftBukkit end
        """);
        source.insert("after EntityChicken/n()/minus", """
                    this.forceDrops = true; // CraftBukkit
        """);
        source.insert("before EntityChicken/n()/call nextInt", """
                    this.forceDrops = false; // CraftBukkit
        """);
    }
}
