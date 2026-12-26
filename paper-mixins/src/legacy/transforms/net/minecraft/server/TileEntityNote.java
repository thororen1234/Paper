package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityNote implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TileEntityNote/play(World, BlockPosition)/call playBlockAction", """
                    // CraftBukkit start
                    org.bukkit.event.block.NotePlayEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callNotePlayEvent(this.world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), b0, this.note);
                    if (!event.isCancelled()) {
                        world.playBlockAction(blockposition, Blocks.NOTEBLOCK, event.getInstrument().getType(), event.getNote().getId());
                    }
                    // CraftBukkit end
        """);
    }
}
