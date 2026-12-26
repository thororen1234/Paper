package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagerProfession implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head VillagerProfession/a(String, VillagePlaceType, ImmutableSet<Item>, ImmutableSet<Block>, SoundEffect)", """
                VillagePlaceType.professionCache = null; // Paper
        """);
    }
}
