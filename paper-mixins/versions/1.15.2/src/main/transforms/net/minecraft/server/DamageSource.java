package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DamageSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DamageSource/translationIndex", """
            // CraftBukkit start
            private boolean sweep;

            public boolean isSweep() {
                return sweep;
            }

            public DamageSource sweep() {
                this.sweep = true;
                return this;
            }
            // CraftBukkit end
        """);
    }
}
