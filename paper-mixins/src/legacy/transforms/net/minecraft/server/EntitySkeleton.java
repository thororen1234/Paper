package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntitySkeleton/die(DamageSource)", "after EntitySkeleton/die(DamageSource)/call die", """
                // super.die(damagesource); // CraftBukkit
        """);
        source.insert("after EntitySkeleton/die(DamageSource)/if [1/2]", """
                super.die(damagesource); // CraftBukkit - moved from above
        """);
    }
}
