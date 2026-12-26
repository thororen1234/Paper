package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GrowingPlantHeadBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)/pos", "after GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)/divide", """
                // Paper start
                final int modifier;
                if (state.is(Blocks.TWISTING_VINES) || state.is(Blocks.TWISTING_VINES_PLANT)) {
                    modifier = world.spigotConfig.twistingVinesModifier;
                } else if (state.is(Blocks.WEEPING_VINES) || state.is(Blocks.WEEPING_VINES_PLANT)) {
                    modifier = world.spigotConfig.weepingVinesModifier;
                } else if (state.is(Blocks.CAVE_VINES) || state.is(Blocks.CAVE_VINES_PLANT)) {
                    modifier = world.spigotConfig.caveVinesModifier;
                } else if (state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT)) {
                    modifier = world.spigotConfig.kelpModifier;
                } else {
                    modifier = 100; // Above cases are exhaustive as of 1.18
                }
                if ((Integer) state.getValue(GrowingPlantHeadBlock.AGE) < 25 && random.nextDouble() < (modifier / 100.0D) * this.growPerTickProbability) { // Spigot // Paper - fix growth modifier having the reverse effect
                    // Paper end
        """);
        source.replace("after GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)/call canGrowInto", "after GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)/expression_statement", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, pos, blockposition1, this.getGrowIntoState(state, world.random, world)); // CraftBukkit // Paper
        """);
        source.insert("after GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, Random)", """

            // Paper start
            protected BlockState getGrowIntoState(BlockState state, Random random, Level level) {
                return this.getGrowIntoState(state, random);
            }
            // Paper end
        """);
    }
}
