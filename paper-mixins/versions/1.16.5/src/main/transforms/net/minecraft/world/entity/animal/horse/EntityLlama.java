package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLlama implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityLlama/fC()", """
            public final boolean inCaravan() { return this.fC(); } // Paper - OBFHELPER
        """);
    }
}
