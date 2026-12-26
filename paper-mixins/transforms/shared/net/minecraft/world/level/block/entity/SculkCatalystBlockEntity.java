package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkCatalystBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SculkCatalystBlockEntity/serverTick(Level, BlockPos, BlockState, SculkCatalystBlockEntity)", """
            // Paper start - Fix NPE in SculkBloomEvent world access
            @Override
            public void setLevel(Level level) {
                super.setLevel(level);
                this.catalystListener.sculkSpreader.level = level;
            }
            // Paper end - Fix NPE in SculkBloomEvent world access

        """);
        source.insert("before SculkCatalystBlockEntity/serverTick(Level, BlockPos, BlockState, SculkCatalystBlockEntity)/call getRandom", """
                org.bukkit.craftbukkit.event.CraftEventFactory.sourceBlockOverride = pos; // CraftBukkit - SPIGOT-7068: Add source block override, not the most elegant way but better than passing down a BlockPos up to five methods deep.
        """);
        source.insert("after SculkCatalystBlockEntity/serverTick(Level, BlockPos, BlockState, SculkCatalystBlockEntity)/call getRandom", """
                org.bukkit.craftbukkit.event.CraftEventFactory.sourceBlockOverride = null; // CraftBukkit
        """);
    }
}
