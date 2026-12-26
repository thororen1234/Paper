package io.papermc.paper.transforms.net.minecraft.world.damagesource;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityDamageSourceIndirect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityDamageSourceIndirect", """

            // CraftBukkit start
            public Entity getProximateDamageSource() {
                return super.getEntity();
            }
            // CraftBukkit end
        """);
    }
}
