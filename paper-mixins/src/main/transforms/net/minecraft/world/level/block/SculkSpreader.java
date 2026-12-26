package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkSpreader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SculkSpreader/cursors", "    public net.minecraft.world.level.Level level; // CraftBukkit\n");
        source.replace("SculkSpreader/load(ValueInput)/call of", """
                input.read("cursors", SculkSpreader.ChargeCursor.CODEC.sizeLimitedListOf(32)).orElse(List.of()).forEach((cursor) -> this.addCursor(cursor, false)); // Paper - don't fire event for block entity loading
        """);
        source.replace("SculkSpreader/addCursors(BlockPos, int)/call addCursor", """
                    this.addCursor(new SculkSpreader.ChargeCursor(startPos, currentCharge), true); // Paper - allow firing event for other causes
        """);
        source.replace("SculkSpreader/addCursor(SculkSpreader.ChargeCursor)/cursor", """
            private void addCursor(final SculkSpreader.ChargeCursor cursor, boolean fireEvent) { // Paper - add boolean to conditionally fire SculkBloomEvent
        """);
        source.insert("before SculkSpreader/addCursor(SculkSpreader.ChargeCursor)/call add", """
                    // CraftBukkit start
                    if (!this.isWorldGeneration() && fireEvent) { // CraftBukkit - SPIGOT-7475: Don't call event during world generation // Paper - add boolean to conditionally fire SculkBloomEvent
                        org.bukkit.craftbukkit.block.CraftBlock bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(this.level, cursor.pos);
                        org.bukkit.event.block.SculkBloomEvent event = new org.bukkit.event.block.SculkBloomEvent(bukkitBlock, cursor.getCharge());
                        if (!event.callEvent()) {
                            return;
                        }

                        cursor.charge = event.getCharge();
                    }
                    // CraftBukkit end
        """);
    }
}
