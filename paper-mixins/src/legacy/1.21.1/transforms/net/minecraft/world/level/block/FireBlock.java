package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before FireBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/call canSurvive",
            //?} else {
            /*"before FireBlock/updateShape(BlockState, Direction, BlockState, LevelAccessor, BlockPos, BlockPos)/call canSurvive",
            *///?}
            """
                if (!(world instanceof ServerLevel)) return this.canSurvive(state, world, pos) ? (BlockState) this.getStateWithAge(world, pos, (Integer) state.getValue(FireBlock.AGE)) : Blocks.AIR.defaultBlockState(); // Paper - don't fire events in world generation
        """);
        source.replace(
            //? if >= 1.21.3 {
            "FireBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/type_cast",
            //?} else {
            /*"FireBlock/updateShape(BlockState, Direction, BlockState, LevelAccessor, BlockPos, BlockPos)/call getValue",
            *///?}
            """
                return this.getStateWithAge(world, pos, (Integer) state.getValue(FireBlock.AGE)); // Paper - don't fire events in world generation; diff on change, see "don't fire events in world generation"
        """);
        source.replace(
            //? if >= 1.21.3 {
            "FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/use Block",
            //?} else {
            /*"after FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/pos", "before FireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call getBoolean",
            *///?}
            """
                world.scheduleTick(pos, (Block) this, FireBlock.getFireTickDelay(world)); // Paper - Add fire-tick-delay option
        """);
        source.replace("FireBlock/trySpread(Level, BlockPos, int, RandomSource, int, BlockPos)/boolean_literal", """
                        if(iblockdata.getBlock() != Blocks.TNT) world.removeBlock(blockposition, false); // Paper - TNTPrimeEvent; We might be cancelling it below, move the setAir down
        """);
        source.insert("before FireBlock/trySpread(Level, BlockPos, int, RandomSource, int, BlockPos)/call explode", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition);
                        if (!new com.destroystokyo.paper.event.block.TNTPrimeEvent(tntBlock, com.destroystokyo.paper.event.block.TNTPrimeEvent.PrimeReason.FIRE, null).callEvent()) {
                            return;
                        }
                        world.removeBlock(blockposition, false);
                        // Paper end - TNTPrimeEvent
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before FireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean, UseOnContext)/use this", "tail FireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean, UseOnContext)",
            //?} else {
            /*"before FireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean, UseOnContext)/type_cast", "tail FireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean, UseOnContext)",
            *///?}
            """
                world.scheduleTick(blockposition, (Block) this, FireBlock.getFireTickDelay(world)); // Paper - Add fire-tick-delay option
        """);
        source.replace("before FireBlock/getFireTickDelay(RandomSource)", "tail FireBlock/getFireTickDelay(RandomSource)", """
            private static int getFireTickDelay(Level world) { // Paper - Add fire-tick-delay option
                return world.paperConfig().environment.fireTickDelay + world.random.nextInt(10); // Paper - Add fire-tick-delay option
        """);
    }
}
