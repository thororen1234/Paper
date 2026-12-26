package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UseRemainder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("UseRemainder/access STREAM_CODEC", """
                ItemStackTemplate.STREAM_CODEC.apply(net.minecraft.network.codec.ByteBufCodecs::increaseDepth), UseRemainder::convertInto, UseRemainder::new // Paper - Track codec depth
        """);
    }
}
