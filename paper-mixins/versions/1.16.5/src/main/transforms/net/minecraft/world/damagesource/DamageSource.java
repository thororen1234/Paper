package io.papermc.paper.transforms.net.minecraft.world.damagesource;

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
        source.insert("before DamageSource/c(Entity, Entity)", """
            public static DamageSource indirectMagic(Entity target, Entity cause) { return c(target, cause); } // Paper - OBFHELPER
        """);
    }
}
