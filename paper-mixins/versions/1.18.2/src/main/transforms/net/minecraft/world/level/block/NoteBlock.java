package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoteBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NoteBlock/playNote(Level, BlockPos, BlockState)/event", "before NoteBlock/playNote(Level, BlockPos, BlockState)/int_literal", """
                    // Paper start - move NotePlayEvent call to fix instrument/note changes
        """);
        source.replace("after NoteBlock/playNote(Level, BlockPos, BlockState)/int_literal", "after NoteBlock/playNote(Level, BlockPos, BlockState)/if [2/2]", """
                    // Paper end
        """);
        source.replace("NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/k", """
                // Paper start - move NotePlayEvent call to fix instrument/note changes
                org.bukkit.event.block.NotePlayEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callNotePlayEvent(world, pos, state.getValue(INSTRUMENT), state.getValue(NOTE));
                if (event.isCancelled()) return false;
                int k = event.getNote().getId();
        """);
        source.replace("before NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/null_literal", "before NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/plus", """
                world.playSound(null, pos, org.bukkit.craftbukkit.block.data.CraftBlockData.toNMS(event.getInstrument(), NoteBlockInstrument.class).getSoundEvent(), SoundSource.RECORDS, 3.0F, f);
                // Paper end
        """);
    }
}
