package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RailState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.3 {
        source.insert("before RailState/<init>(Level, BlockPos, BlockState)", """
            // Paper start - Fix some rails connecting improperly
            public boolean isValid() {
                return this.level.getBlockState(this.pos).getBlock() == this.state.getBlock();
            }
            // Paper end - Fix some rails connecting improperly

        """);
        //?} else {
        /*source.insert("after RailState/connections", """

            // Paper start - Fix some rails connecting improperly
            public boolean isValid() {
                return this.level.getBlockState(this.pos).getBlock() == this.state.getBlock();
            }
            // Paper end - Fix some rails connecting improperly
        """);
        *///?}
        source.insert("head RailState/connectTo(RailState)", """
                // Paper start - Fix some rails connecting improperly
                if (!this.isValid() || !placementHelper.isValid()) {
                    return;
                }
                // Paper end - Fix some rails connecting improperly
        """);
        source.insert("after RailState/place(boolean, boolean, RailShape)/call setBlock", """
                    // Paper start - Fix some rails connecting improperly
                    if (!this.isValid()) {
                        return this;
                    }
                    // Paper end - Fix some rails connecting improperly
        """);
        source.replace("after RailState/place(boolean, boolean, RailShape)/call get", "before RailState/place(boolean, boolean, RailShape)/call removeSoftConnections", """
                        if (railState != null && railState.isValid()) { // Paper - Fix some rails connecting improperly
        """);
        source.replace("head RailState/getState()", "tail RailState/getState()", """
                return this.level.getBlockState(this.pos); // Paper - Fix some rails connecting improperly
        """);
    }
}
