package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkCatalystBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SculkCatalystBlockEntity/<init>(BlockPos, BlockState)/new BlockPositionSource", "tail SculkCatalystBlockEntity/<init>(BlockPos, BlockState)", "");
        source.insert("after SculkCatalystBlockEntity/<init>(BlockPos, BlockState)", """

            // Paper start - Fix NPE in SculkBloomEvent world access
            @Override
            public void setLevel(Level level) {
                super.setLevel(level);
                this.catalystListener.sculkSpreader.level = level;
            }
            // Paper end - Fix NPE in SculkBloomEvent world access
        """);
        source.replace("SculkCatalystBlockEntity/CatalystListener/level", "");
        source.replace("after SculkCatalystBlockEntity/CatalystListener/<init>(BlockState, PositionSource)/call createLevelSpreader", "tail SculkCatalystBlockEntity/CatalystListener/<init>(BlockState, PositionSource)", """
                    // this.sculkSpreader.level = this.level; // CraftBukkit // Paper - Fix NPE in SculkBloomEvent world access
        """);
    }
}
