package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IntegerProperty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after IntegerProperty/max", """

            // Paper start - optimise iblockdata state lookup
            @Override
            public final int getIdFor(final Integer value) {
                final int val = value.intValue();
                final int ret = val - this.min;

                return ret | ((this.max - ret) >> 31);
            }
            // Paper end - optimise iblockdata state lookup
        """);
        source.replace("before IntegerProperty/equals(Object)", "after IntegerProperty/equals(Object)/object",
        //? if >= 1.20.4 {
            """
            public boolean equals_unused(Object object) { // Paper - Perf: Optimize hashCode/equals
        """);
        //?} else {
        /*    """
            public boolean equals_unused(Object object) { // Paper
        """);
        *///?}
    }
}
