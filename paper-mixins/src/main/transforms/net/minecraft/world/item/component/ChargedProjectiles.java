package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChargedProjectiles implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChargedProjectiles/call list", "        .apply(ByteBufCodecs::increaseDepth) // Paper - Track codec depth\n");
    }
}
