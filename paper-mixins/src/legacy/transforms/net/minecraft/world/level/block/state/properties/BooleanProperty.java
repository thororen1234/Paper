package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BooleanProperty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BooleanProperty/values", """

            // Paper start - optimise iblockdata state lookup
            @Override
            public final int getIdFor(final Boolean value) {
                return value.booleanValue() ? 1 : 0;
            }
            // Paper end - optimise iblockdata state lookup
        """);
        source.replace("before BooleanProperty/equals(Object)", "after BooleanProperty/equals(Object)/object",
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
