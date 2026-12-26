package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access item", """
        import net.minecraft.world.item.context.UseOnContext;
        """);
        source.insert("before FireBlock/updateShape(BlockState, Direction, BlockState, LevelAccessor, BlockPos, BlockPos)/call canSurvive", """
                if (!(world instanceof ServerLevel)) return this.canSurvive(state, world, pos) ? (BlockState) this.getStateWithAge(world, pos, (Integer) state.getValue(FireBlock.AGE)) : Blocks.AIR.defaultBlockState(); // Paper - don't fire events in world generation
        """);
        source.replace("FireBlock/updateShape(BlockState, Direction, BlockState, LevelAccessor, BlockPos, BlockPos)/call getValue", """
                return this.getStateWithAge(world, pos, (Integer) state.getValue(FireBlock.AGE)); // Paper - diff on change, see "don't fire events in world generation"
        """);
        source.replace("after FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/pos", "before FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call getBoolean", """
                world.scheduleTick(pos, (Block) this, FireBlock.getFireTickDelay(world)); // Paper
        """);
        source.replace("FireBlock/trySpread(Level, BlockPos, int, RandomSource, int, BlockPos)/boolean_literal", """
                        if(iblockdata.getBlock() != Blocks.TNT) world.removeBlock(blockposition, false); // Paper - TNTPrimeEvent - We might be cancelling it below, move the setAir down
        """);
        source.insert("before FireBlock/trySpread(Level, BlockPos, int, RandomSource, int, BlockPos)/call explode", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = io.papermc.paper.util.MCUtil.toBukkitBlock(world, blockposition);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.FIRE, null).callEvent()) {
                            return;
                        }
                        world.removeBlock(blockposition, false);
                        // Paper end
        """);
        source.replace("head FireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", "tail FireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", """
            // Paper start - ItemActionContext param
            public void onPlace(BlockState iblockdata, Level world, BlockPos blockposition, BlockState iblockdata1, boolean flag, UseOnContext itemActionContext) {
                super.onPlace(iblockdata, world, blockposition, iblockdata1, flag, itemActionContext);
                // Paper end
                world.scheduleTick(blockposition, this, getFireTickDelay(world)); // Paper
        """);
        source.replace("before FireBlock/getFireTickDelay(RandomSource)", "tail FireBlock/getFireTickDelay(RandomSource)", """
            // Paper start - customisable fire tick delay
            private static int getFireTickDelay(Level world) {
                return world.paperConfig().environment.fireTickDelay + world.random.nextInt(10);
            // Paper end
        """);
    }
}
