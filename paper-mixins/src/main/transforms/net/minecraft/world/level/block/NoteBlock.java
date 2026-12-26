package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoteBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before NoteBlock/getStateForPlacement(BlockPlaceContext)/call getLevel", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) return this.defaultBlockState(); // Paper - place without considering instrument
        """);
        source.insert("before NoteBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/call getAxis", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) return state; // Paper - prevent noteblock instrument from updating
        """);
        source.replace("NoteBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/pos", """
                BlockState state, final Level level, final BlockPos pos, final Block block, final @Nullable Orientation orientation, final boolean movedByPiston // Paper - make state non-final
        """);
        source.insert("before NoteBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call hasNeighborSignal", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) return; // Paper - prevent noteblock powered-state from updating
        """);
        source.insert("after NoteBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call getValue", """
                    // Paper start - Call BlockRedstoneEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, signal)) {
                        return;
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("after NoteBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call playNote", """
                        state = level.getBlockState(pos); // CraftBukkit - SPIGOT-5617: update in case changed in event
        """);
        source.replace("NoteBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call cycle", """
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) state = state.cycle(NOTE); // Paper - prevent noteblock note from updating
        """);
        source.insert("before NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/pitch", """
                // Paper start - move NotePlayEvent call to fix instrument/note changes
                org.bukkit.event.block.NotePlayEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callNotePlayEvent(level, pos, instrument, state.getValue(NOTE));
                if (event.isCancelled()) return false;
                // Paper end - move NotePlayEvent call to fix instrument/note changes
        """);
        source.replace("NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/note", """
                    int note = event.getNote().getId(); // Paper - move NotePlayEvent call to fix instrument/note changes
        """);
        source.replace("NoteBlock/triggerEvent(BlockState, Level, BlockPos, int, int)/call getSoundEvent", """
                    soundEvent = org.bukkit.craftbukkit.block.data.CraftBlockData.toVanilla(event.getInstrument(), NoteBlockInstrument.class).getSoundEvent(); // Paper - move NotePlayEvent call to fix instrument/note changes
        """);
    }
}
