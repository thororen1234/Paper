package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLlamaSpit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityLlamaSpit/tick()/not_equal_to", "tail EntityLlamaSpit/tick()/block [2/6]", """
                    this.preOnHit(movingobjectposition); // CraftBukkit - projectile hit event
        """);
    }
}
