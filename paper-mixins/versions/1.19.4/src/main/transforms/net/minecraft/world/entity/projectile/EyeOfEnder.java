package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EyeOfEnder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EyeOfEnder/signalTo(BlockPos)", """
                // Paper start
                this.signalTo(pos, true);
            }
            public void signalTo(BlockPos pos, boolean update) {
                // Paper end
        """);
        source.insert("before EyeOfEnder/signalTo(BlockPos)/access life", """
                if (update) { // Paper
        """);
        source.insert("tail EyeOfEnder/signalTo(BlockPos)", """
                } // Paper
        """);
    }
}
