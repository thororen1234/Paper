package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RedstoneTorchBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RedstoneTorchBlock/RECENT_TOGGLES", "    // Paper - Faster redstone torch rapid clock removal; Move the mapped list to World\n");
        source.replace("before RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/toggles", "after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call remove", """
                // Paper start - Faster redstone torch rapid clock removal
                java.util.ArrayDeque<RedstoneTorchBlock.Toggle> toggles = level.redstoneUpdateInfos;
                if (toggles != null) {
                    RedstoneTorchBlock.Toggle curr;
                    while ((curr = toggles.peek()) != null && level.getGameTime() - curr.when > 60L) {
                        toggles.poll();
                    }
        """);
        source.insert("after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/while_loop", """
                // Paper end - Faster redstone torch rapid clock removal
        """);
        source.insert("before RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call setValue [1/2]", """
                        // Paper start - Call BlockRedstoneEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, false)) {
                            return;
                        }
                        // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("before RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call setValue [2/2]", """
                    // Paper start - Call BlockRedstoneEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, true)) {
                        return;
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("RedstoneTorchBlock/isToggledTooFrequently(Level, BlockPos, boolean)/call newArrayList", """
                    // Paper start - Faster redstone torch rapid clock removal
                    java.util.ArrayDeque<RedstoneTorchBlock.Toggle> toggles = level.redstoneUpdateInfos;
                    if (toggles == null) {
                        toggles = level.redstoneUpdateInfos = new java.util.ArrayDeque<>();
                    }
                    // Paper end - Faster redstone torch rapid clock removal
            """);
        } else {
            source.replace("RedstoneTorchBlock/isToggledTooFrequently(Level, BlockPos, boolean)/call computeIfAbsent", """
                    // Paper start - Faster redstone torch rapid clock removal
                    java.util.ArrayDeque<RedstoneTorchBlock.Toggle> toggles = level.redstoneUpdateInfos;
                    if (toggles == null) {
                        toggles = level.redstoneUpdateInfos = new java.util.ArrayDeque<>();
                    }
                    // Paper end - Faster redstone torch rapid clock removal
            """);
        }
    }
}
