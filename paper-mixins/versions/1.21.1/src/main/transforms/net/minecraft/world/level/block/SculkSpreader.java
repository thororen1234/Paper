package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkSpreader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SculkSpreader/load(CompoundTag)/j", "after SculkSpreader/load(CompoundTag)/call get", """
                        this.addCursor((SculkSpreader.ChargeCursor) list.get(j), false); // Paper - don't fire event for block entity loading
        """);
        source.replace("SculkSpreader/addCursors(BlockPos, int)/call addCursor", """
                    this.addCursor(new SculkSpreader.ChargeCursor(pos, j), true); // Paper - allow firing event for other causes
        """);
        source.replace("before SculkSpreader/addCursor(SculkSpreader.ChargeCursor)", "head SculkSpreader/addCursor(SculkSpreader.ChargeCursor)", """
            private void addCursor(SculkSpreader.ChargeCursor cursor, boolean fireEvent) { // Paper - add boolean to conditionally fire SculkBloomEvent
        """);
        source.replace("before SculkSpreader/addCursor(SculkSpreader.ChargeCursor)/logical_complement", "before SculkSpreader/addCursor(SculkSpreader.ChargeCursor)/call at", """
                    if (!this.isWorldGeneration() && fireEvent) { // CraftBukkit - SPIGOT-7475: Don't call event during world generation // Paper - add boolean to conditionally fire SculkBloomEvent
        """);
    }
}
