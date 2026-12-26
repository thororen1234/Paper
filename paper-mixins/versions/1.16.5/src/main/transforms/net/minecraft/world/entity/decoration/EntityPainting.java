package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPainting implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityPainting/<init>(EntityTypes<? extends EntityPainting>, World)", """
                // CraftBukkit start - generate a non-null painting
                List<Paintings> list = Lists.newArrayList(Paintings.a);
                this.art = (Paintings) list.get(this.random.nextInt(list.size()));
                // CraftBukkit end
        """);
    }
}
