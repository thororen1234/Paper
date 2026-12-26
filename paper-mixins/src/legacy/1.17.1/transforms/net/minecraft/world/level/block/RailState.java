package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RailState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after RailState/connections", """

            // Paper start - prevent desync
            public boolean isValid() {
                return this.level.getBlockState(this.pos).getBlock() == this.state.getBlock();
            }
            // Paper end - prevent desync
        """);
        source.insert("head RailState/connectTo(RailState)", """
                // Paper start - prevent desync
                if (!this.isValid() || !placementHelper.isValid()) {
                    return;
                }
                // Paper end - prevent desync
        """);
        source.insert("after RailState/place(boolean, boolean, RailShape)/call setBlock", """
                    // Paper start - prevent desync
                    if (!this.isValid()) {
                        return this;
                    }
                    // Paper end - prevent desync
        """);
        source.replace("after RailState/place(boolean, boolean, RailShape)/call get", "before RailState/place(boolean, boolean, RailShape)/call removeSoftConnections", """
                        if (railState != null && railState.isValid()) { // Paper - prevent desync
        """);
        source.replace("head RailState/getState()", "tail RailState/getState()", """
                return this.level.getBlockState(this.pos); // Paper - prevent desync
        """);
    }
}
