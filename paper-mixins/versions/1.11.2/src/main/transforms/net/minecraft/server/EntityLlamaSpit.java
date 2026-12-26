package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLlamaSpit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityLlamaSpit/shooter", "before EntityLlamaSpit/b", """
            public EntityLiving shooter; // CraftBukkit - type
        """);
    }
}
