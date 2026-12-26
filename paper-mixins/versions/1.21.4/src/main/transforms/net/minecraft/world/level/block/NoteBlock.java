package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoteBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head NoteBlock/getStateForPlacement(BlockPlaceContext)/block", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) return this.defaultBlockState(); // Paper - place without considering instrument
        """);
        source.insert("head NoteBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/block", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) return state; // Paper - prevent noteblock instrument from updating
        """);
        source.insert("before NoteBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/hasNeighborSignal", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) return; // Paper - prevent noteblock powered-state from updating
        """);
        source.insert("after NoteBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/use this", """
                        state = level.getBlockState(pos); // CraftBukkit - SPIGOT-5617: update in case changed in event
        """);
        source.insert("before NoteBlock/playNote(Entity, BlockState, Level, BlockPos)/use this", """
                    // CraftBukkit start
                    // org.bukkit.event.block.NotePlayEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callNotePlayEvent(world, pos, state.getValue(NoteBlock.INSTRUMENT), state.getValue(NoteBlock.NOTE));
                    // if (event.isCancelled()) {
                    //     return;
                    // }
                    // CraftBukkit end
                    // Paper - move NotePlayEvent call to fix instrument/note changes; TODO any way to cancel the game event?
        """);
        source.replace("NoteBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use NOTE", """
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) state = state.cycle(NoteBlock.NOTE); // Paper - prevent noteblock note from updating
        """);
        source.insert("before NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/pitchFromNote", """
                // Paper start - move NotePlayEvent call to fix instrument/note changes
                org.bukkit.event.block.NotePlayEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callNotePlayEvent(level, pos, noteBlockInstrument, state.getValue(NOTE));
                if (event.isCancelled()) return false;
                // Paper end - move NotePlayEvent call to fix instrument/note changes
        """);
        source.replace("NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/use NOTE", """
                    int noteValue = event.getNote().getId(); // Paper - move NotePlayEvent call to fix instrument/note changes
        """);
        source.replace("NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/call getSoundEvent", """
                    holder = org.bukkit.craftbukkit.block.data.CraftBlockData.toNMS(event.getInstrument(), NoteBlockInstrument.class).getSoundEvent(); // Paper - move NotePlayEvent call to fix instrument/note changes
        """);
    }
}
