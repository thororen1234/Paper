package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TripWireHookBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/wasPowered", """
                    boolean wasPowered = state.getOptionalValue(POWERED).orElse(false); // Paper - diff on change, for event below
        """);
        source.replace("TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/powered", """
                    boolean powered = false; // Paper - diff on change, for event below
        """);
        source.insert("after TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/call defaultBlockState", """
                    boolean cancelledEmitterHook = false, cancelledReceiverHook = false; // Paper - Call BlockRedstoneEvent
        """);
        source.insert("before TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/opposite", """
                        // Paper start - Call BlockRedstoneEvent
                        if (wasPowered != powered) {
                            cancelledReceiverHook = !org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, testPos, powered);
                        }
                        if (!cancelledReceiverHook) { // always trigger two events even when the first hook current change is cancelled
                        // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("after TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/call emitState [1/2]", """
                        } // Paper - Call BlockRedstoneEvent
                    }
                    // Paper start - Call BlockRedstoneEvent
                    if (wasPowered != powered) {
                        cancelledEmitterHook = !org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, powered);
        """);
        source.insert("after TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/if [7/13]", """
                    // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("before TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/call emitState [2/2]", """
                    if (!cancelledEmitterHook) { // Paper - Call BlockRedstoneEvent
        """);
        source.insert("before TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/call setValue [2/2]", """
                        if (io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.skipTripwireHookPlacementValidation || level.getBlockState(pos).is(Blocks.TRIPWIRE_HOOK)) // Paper - Validate tripwire hook placement before update
        """);
        source.insert("after TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/if [9/13]", """
                    } // Paper - Call BlockRedstoneEvent
        """);
        source.replace("TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/call trySetValue [2/2]", """
                                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates || !testPosState.is(Blocks.TRIPWIRE)) level.setBlockAndUpdate(testPos, wireData.trySetValue(ATTACHED, attached)); // Paper - prevent tripwire from updating
        """);
    }
}
