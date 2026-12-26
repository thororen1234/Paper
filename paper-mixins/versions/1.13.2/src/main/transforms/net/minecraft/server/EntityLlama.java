package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLlama implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityLlama/createChild(EntityAgeable)", "after EntityLlama/createChild(EntityAgeable)/entityllama", """
                EntityLlama entityllama = EntityTypes.LLAMA.create(world); // Paper
        """);
        source.insert("before EntityLlama/em()", """
            public boolean inCaravan() { return this.em(); } // Paper - OBFHELPER
        """);
    }
}
