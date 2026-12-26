package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GrowingPlantHeadBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use AGE", """
                // Spigot start
                int modifier = 100;
                if (this == Blocks.KELP) {
                    modifier = level.spigotConfig.kelpModifier;
                } else if (this == Blocks.TWISTING_VINES) {
                    modifier = level.spigotConfig.twistingVinesModifier;
                } else if (this == Blocks.WEEPING_VINES) {
                    modifier = level.spigotConfig.weepingVinesModifier;
                } else if (this == Blocks.CAVE_VINES) {
                    modifier = level.spigotConfig.caveVinesModifier;
                }
                if (state.getValue(AGE) < 25 && random.nextDouble() < ((modifier / 100.0D) * this.growPerTickProbability)) { // Spigot - SPIGOT-7159: Better modifier resolution
                    // Spigot end
        """);
        source.replace("GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/access random", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, this.getGrowIntoState(state, level.random, level)); // CraftBukkit // Paper - Fix Spigot growth modifiers
        """);
        source.insert("before GrowingPlantHeadBlock/getGrowIntoState(BlockState, RandomSource)", """
            // Paper start - Fix Spigot growth modifiers
            protected BlockState getGrowIntoState(BlockState state, RandomSource random, @javax.annotation.Nullable Level level) {
                return this.getGrowIntoState(state, random);
            }
            // Paper end - Fix Spigot growth modifiers

        """);
    }
}
