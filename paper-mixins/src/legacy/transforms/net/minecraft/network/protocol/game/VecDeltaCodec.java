package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VecDeltaCodec implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VecDeltaCodec/base", """
            public Vec3 base = Vec3.ZERO; // Paper
        """);
        source.replace("head VecDeltaCodec/encode(double)/block", "tail VecDeltaCodec/encode(double)", """
                return Math.round(value * 4096.0); // Paper - Fix MC-4; diff on change
        """);
        source.replace("head VecDeltaCodec/decode(long)/block", "tail VecDeltaCodec/decode(long)", """
                return value / 4096.0; // Paper - Fix MC-4; diff on change
        """);
    }
}
