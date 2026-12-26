package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RailState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RailState/<init>(Level, BlockPos, BlockState)", """
            // Paper start - Fix some rails connecting improperly
            public boolean isValid() {
                return this.level.getBlockState(this.pos).getBlock() == this.state.getBlock();
            }
            // Paper end - Fix some rails connecting improperly

        """);
        source.insert("before RailState/connectTo(RailState)/call add", """
                // Paper start - Fix some rails connecting improperly
                if (!this.isValid() || !rail.isValid()) {
                    return;
                }
                // Paper end - Fix some rails connecting improperly
        """);
        source.insert("after RailState/place(boolean, boolean, RailShape)/call setBlockAndUpdate", """
                    // Paper start - Fix some rails connecting improperly
                    if (!this.isValid()) {
                        return this;
                    }
                    // Paper end - Fix some rails connecting improperly
        """);
        source.replace("RailState/place(boolean, boolean, RailShape)/not_equal_to [2/2]", """
                        if (neighbor != null && neighbor.isValid()) { // Paper - Fix some rails connecting improperly
        """);
        source.replace("RailState/getState()/use this", "        return this.level.getBlockState(this.pos); // Paper - Fix some rails connecting improperly\n");
    }
}
