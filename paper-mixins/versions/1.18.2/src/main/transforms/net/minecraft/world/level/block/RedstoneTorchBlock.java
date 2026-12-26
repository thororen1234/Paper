package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RedstoneTorchBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RedstoneTorchBlock/LIT", "after RedstoneTorchBlock/RECENT_TOGGLES", """
            // Paper - Move the mapped list to World
        """);
        source.replace("after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, Random)/flag", "after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, Random)/call remove", """
                // Paper start
                java.util.ArrayDeque<RedstoneTorchBlock.Toggle> redstoneUpdateInfos = world.redstoneUpdateInfos;
                if (redstoneUpdateInfos != null) {
                    RedstoneTorchBlock.Toggle curr;
                    while ((curr = redstoneUpdateInfos.peek()) != null && world.getGameTime() - curr.when > 60L) {
                        redstoneUpdateInfos.poll();
                    }
        """);
        source.insert("after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, Random)/while_loop", """
                // Paper end
        """);
        source.insert("before RedstoneTorchBlock/animateTick(BlockState, Level, BlockPos, Random)", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public boolean isSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return dir != Direction.UP;
            }

            @Override
            public boolean isDirectSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return dir == Direction.DOWN;
            }
            // Paper end

        """);
        source.replace("head RedstoneTorchBlock/isToggledTooFrequently(Level, BlockPos, boolean)", "after RedstoneTorchBlock/isToggledTooFrequently(Level, BlockPos, boolean)/list", """
                // Paper start
                java.util.ArrayDeque<RedstoneTorchBlock.Toggle> list = world.redstoneUpdateInfos;
                if (list == null) {
                    list = world.redstoneUpdateInfos = new java.util.ArrayDeque<>();
                }

        """);
        source.replace("before RedstoneTorchBlock/isToggledTooFrequently(Level, BlockPos, boolean)/j", "before RedstoneTorchBlock/isToggledTooFrequently(Level, BlockPos, boolean)/call equals", """
                for (java.util.Iterator<RedstoneTorchBlock.Toggle> iterator = list.iterator(); iterator.hasNext();) {
                    RedstoneTorchBlock.Toggle blockredstonetorch_redstoneupdateinfo = iterator.next();
                    // Paper end
        """);
    }
}
