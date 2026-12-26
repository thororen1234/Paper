package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrowableItemProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ThrowableItemProjectile/getItem()", """
            // CraftBukkit start
            public Item getDefaultItemPublic() {
                return this.getDefaultItem();
            }
            // CraftBukkit end

        """);
    }
}
