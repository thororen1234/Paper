package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPainting implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityPainting/<init>(World)", """
                this.art = EnumArt.values()[this.random.nextInt(EnumArt.values().length)]; // CraftBukkit - generate a non-null painting
        """);
    }
}
