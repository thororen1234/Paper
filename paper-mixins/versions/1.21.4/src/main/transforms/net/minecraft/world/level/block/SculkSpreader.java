package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkSpreader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SculkSpreader/LOGGER", """
            public net.minecraft.world.level.Level level; // CraftBukkit
        """);
        source.replace("SculkSpreader/load(CompoundTag)/call get", """
                        this.addCursor(list.get(i), false); // Paper - don't fire event for block entity loading
        """);
        source.replace("SculkSpreader/addCursors(BlockPos, int)/use pos", """
                    this.addCursor(new SculkSpreader.ChargeCursor(pos, min), true); // Paper - allow firing event for other causes
        """);
        source.replace("before SculkSpreader/addCursor(SculkSpreader.ChargeCursor)", "after SculkSpreader/addCursor(SculkSpreader.ChargeCursor)/cursor", """
            private void addCursor(SculkSpreader.ChargeCursor cursor, boolean fireEvent) { // Paper - add boolean to conditionally fire SculkBloomEvent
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
