package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Chicken implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Chicken/aiStep()/use serverLevel", """
                    this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after Chicken/aiStep()/if [4/4]", """
                    this.forceDrops = false; // CraftBukkit
        """);
    }
}
