package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VecDeltaCodec implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VecDeltaCodec/base", "    public Vec3 base = Vec3.ZERO; // Paper\n");
    }
}
