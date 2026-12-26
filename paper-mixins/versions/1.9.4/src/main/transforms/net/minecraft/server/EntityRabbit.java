package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityRabbit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityRabbit/<init>(World)/call c", """
                this.initializePathFinderGoals(); // CraftBukkit - moved code
            }

            // CraftBukkit start - code from constructor
            public void initializePathFinderGoals(){
        """);
        source.insert("after EntityRabbit/<init>(World)", """
            // CraftBukkit end
        """);
    }
}
