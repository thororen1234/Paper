package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityChicken implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EntityChicken/m()", """
                // CraftBukkit start
                if (this.isChickenJockey()) {
                    this.persistent = !this.isTypeNotPersistent();
                }
                // CraftBukkit end
        """);
    }
}
