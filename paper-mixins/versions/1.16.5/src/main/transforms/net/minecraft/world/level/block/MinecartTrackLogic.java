package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartTrackLogic implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MinecartTrackLogic/a", "after MinecartTrackLogic/b", """
            private final World a; public final World getWorld() { return this.a; } // Paper - OBFHELPER
            private final BlockPosition b; public final BlockPosition getPos() { return this.b; } // Paper - OBFHELPER
        """);
        source.replace("after MinecartTrackLogic/c", "after MinecartTrackLogic/d", """
            private IBlockData d; public final IBlockData getRailState() { return this.d; } // Paper - OBFHELPER
        """);
        source.insert("after MinecartTrackLogic/f", """

            // Paper start - prevent desync
            public boolean isValid() {
                return this.getWorld().getType(this.getPos()).getBlock() == this.getRailState().getBlock();
            }
            // Paper end - prevent desync
        """);
        source.insert("head MinecartTrackLogic/c(MinecartTrackLogic)", """
                // Paper start - prevent desync
                if (!this.isValid() || !minecarttracklogic.isValid()) {
                    return;
                }
                // Paper end - prevent desync
        """);
        source.insert("after MinecartTrackLogic/a(boolean, boolean, BlockPropertyTrackPosition)/call setTypeAndData", """
                    // Paper start - prevent desync
                    if (!this.isValid()) {
                        return this;
                    }
                    // Paper end - prevent desync
        """);
        source.replace("before MinecartTrackLogic/a(boolean, boolean, BlockPropertyTrackPosition)/if [30/31]", "head MinecartTrackLogic/a(boolean, boolean, BlockPropertyTrackPosition)/block [33/34]", """
                        if (minecarttracklogic != null && minecarttracklogic.isValid()) { // Paper - prevent desync
        """);
        source.replace("head MinecartTrackLogic/c()", "tail MinecartTrackLogic/c()", """
                return this.getWorld().getType(this.getPos()); // Paper - prevent desync
        """);
    }
}
