package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPainting implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.14.4 {
            "tail EntityPainting/<init>(EntityTypes<? extends EntityPainting>, World)",
            //?} else {
            /*"tail EntityPainting/<init>(World)",
            *///?}
            """
                // CraftBukkit start - generate a non-null painting
                List<Paintings> list = Lists.newArrayList(Paintings.a);
                this.art = (Paintings) list.get(this.random.nextInt(list.size()));
                // CraftBukkit end
        """);
    }
}
