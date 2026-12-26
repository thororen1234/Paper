package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RedstoneTorchBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "RedstoneTorchBlock/use Map",
            //?} else {
            /*"after RedstoneTorchBlock/LIT", "after RedstoneTorchBlock/RECENT_TOGGLES",
            *///?}
            """
            // Paper - Faster redstone torch rapid clock removal; Move the mapped list to World
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/list", "after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call remove",
            //?} else {
            /*"after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/flag", "after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call remove",
            *///?}
            """
                // Paper start - Faster redstone torch rapid clock removal
                java.util.ArrayDeque<RedstoneTorchBlock.Toggle> redstoneUpdateInfos = world.redstoneUpdateInfos;
                if (redstoneUpdateInfos != null) {
                    RedstoneTorchBlock.Toggle curr;
                    while ((curr = redstoneUpdateInfos.peek()) != null && world.getGameTime() - curr.when > 60L) {
                        redstoneUpdateInfos.poll();
                    }
        """);
        source.insert("after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/while_loop", """
                // Paper end - Faster redstone torch rapid clock removal
        """);
        source.replace("head RedstoneTorchBlock/isToggledTooFrequently(Level, BlockPos, boolean)", "after RedstoneTorchBlock/isToggledTooFrequently(Level, BlockPos, boolean)/list", """
                // Paper start - Faster redstone torch rapid clock removal
                java.util.ArrayDeque<RedstoneTorchBlock.Toggle> list = world.redstoneUpdateInfos;
                if (list == null) {
                    list = world.redstoneUpdateInfos = new java.util.ArrayDeque<>();
                }
                // Paper end - Faster redstone torch rapid clock removal
        """);
    }
}
