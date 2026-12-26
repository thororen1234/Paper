package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BambooSaplingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BambooSaplingBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/if", "after BambooSaplingBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", """
                if (random.nextFloat() < (level.spigotConfig.bambooModifier / (100.0f * 3)) && level.isEmptyBlock(pos.above()) && level.getRawBrightness(pos.above(), 0) >= 9) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
        source.replace("head BambooSaplingBlock/growBamboo(Level, BlockPos)", "tail BambooSaplingBlock/growBamboo(Level, BlockPos)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, state, state.above(), Blocks.BAMBOO.defaultBlockState().setValue(BambooStalkBlock.LEAVES, BambooLeaves.SMALL), 3); // CraftBukkit - BlockSpreadEvent
        """);
    }
}
