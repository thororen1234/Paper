package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrittleIceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BrittleIceBlock/stepOn(Level, BlockPos, BlockState, Entity)/call slightlyMelt", """
                    if (this.slightlyMelt(onState, serverLevel, pos, entity)) { // Paper - Pass entity who triggered the melting for EntityChangeBlockEvent
        """);
        source.replace("BrittleIceBlock/stepOn(Level, BlockPos, BlockState, Entity)/call scheduleTick", """
                    serverLevel.scheduleTick(pos, this, this.getTickDelay(serverLevel.getRandom(), serverLevel)); // Paper - configurable tick delay
        """);
        source.replace("BrittleIceBlock/getTickDelay(RandomSource)/random", """
            protected int getTickDelay(final RandomSource random, final ServerLevel serverLevel) { // Paper - configurable tick delay
        """);
        source.insert("before BrittleIceBlock/melt(BlockState, Level, BlockPos)/call destroyBlock", """
                // Paper start - call BlockFadeEvent
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, this.meltsInto()).isCancelled()) {
                    return;
                }
                // Paper end - call BlockFadeEvent
        """);
    }
}
