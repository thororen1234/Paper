package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityRabbit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityRabbit/<init>(World)/type_cast", """
                this.initializePathFinderGoals(); // CraftBukkit - moved code
                this.b(0.0D);
            }

            // CraftBukkit start - code from constructor
            public void initializePathFinderGoals(){
        """);
        source.replace("before EntityRabbit/<init>(World)/call b", "tail EntityRabbit/<init>(World)", "");
        source.insert("after EntityRabbit/<init>(World)", """
            // CraftBukkit end
        """);
    }
}
