package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GrowingPlantHeadBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call canGrowInto", "after GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call getGrowIntoState", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, pos, blockposition1, this.getGrowIntoState(state, world.random, world)); // CraftBukkit // Paper - Fix Spigot growth modifiers
        """);
        source.insert("after GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)", """

            // Paper start - Fix Spigot growth modifiers
            protected BlockState getGrowIntoState(BlockState state, RandomSource random, @javax.annotation.Nullable Level level) {
                return this.getGrowIntoState(state, random);
            }
            // Paper end - Fix Spigot growth modifiers
        """);
    }
}
