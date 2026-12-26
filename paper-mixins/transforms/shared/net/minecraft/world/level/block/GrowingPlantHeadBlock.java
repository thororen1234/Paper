package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GrowingPlantHeadBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call getValue", """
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
                    if (state.getValue(AGE) < 25 && random.nextDouble() < ((modifier / 100.0) * this.growPerTickProbability)) { // Spigot - SPIGOT-7159: Better modifier resolution
                        // Spigot end
            """);
        } else {
            source.replace("GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call getValue", """
                    // Spigot start
                    int modifier = 100;
                    if (this == Blocks.KELP) {
                        modifier = level.paperConfig().growthModifiers.kelp;
                    } else if (this == Blocks.TWISTING_VINES) {
                        modifier = level.paperConfig().growthModifiers.twistingVines;
                    } else if (this == Blocks.WEEPING_VINES) {
                        modifier = level.paperConfig().growthModifiers.weepingVines;
                    } else if (this == Blocks.CAVE_VINES) {
                        modifier = level.paperConfig().growthModifiers.caveVines;
                    }
                    if (state.getValue(AGE) < 25 && random.nextDouble() < ((modifier / 100.0) * this.growPerTickProbability)) { // Spigot - SPIGOT-7159: Better modifier resolution
                        // Spigot end
            """);
        }
        source.replace("GrowingPlantHeadBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call getRandom", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, growthPos, this.getGrowIntoState(state, level.getRandom(), level), Block.UPDATE_ALL); // CraftBukkit // Paper - Fix Spigot growth modifiers
        """);
        source.insert("before GrowingPlantHeadBlock/getGrowIntoState(BlockState, RandomSource)", """
            // Paper start - Fix Spigot growth modifiers
            protected BlockState getGrowIntoState(BlockState state, RandomSource random, @org.jspecify.annotations.Nullable Level level) {
                return this.getGrowIntoState(state, random);
            }
            // Paper end - Fix Spigot growth modifiers

        """);
    }
}
