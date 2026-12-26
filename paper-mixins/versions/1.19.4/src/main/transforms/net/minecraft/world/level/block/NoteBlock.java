package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoteBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NoteBlock/playNote(Entity, BlockState, Level, BlockPos)/event", "after NoteBlock/playNote(Entity, BlockState, Level, BlockPos)/if [2/2]", """
                    // org.bukkit.event.block.NotePlayEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callNotePlayEvent(world, pos, state.getValue(NoteBlock.INSTRUMENT), state.getValue(NoteBlock.NOTE));
                    // if (event.isCancelled()) {
                    //     return;
                    // }
        """);
        source.insert("before NoteBlock/playNote(Entity, BlockState, Level, BlockPos)/int_literal", """
                    // Paper - TODO any way to cancel the game event?
        """);
        source.insert("before NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/f", """
                // Paper start - move NotePlayEvent call to fix instrument/note changes
                org.bukkit.event.block.NotePlayEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callNotePlayEvent(world, pos, blockpropertyinstrument, state.getValue(NOTE));
                if (event.isCancelled()) return false;
                // Paper end
        """);
        source.replace("NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/k", """
                    int k = event.getNote().getId(); // Paper
        """);
        source.replace("NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/call getSoundEvent", """
                    holder = org.bukkit.craftbukkit.block.data.CraftBlockData.toNMS(event.getInstrument(), NoteBlockInstrument.class).getSoundEvent(); // Paper
        """);
    }
}
