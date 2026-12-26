package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BambooSaplingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("BambooSaplingBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                    if (random.nextFloat() < (level.spigotConfig.bambooModifier / (100.0F * 3)) && level.isEmptyBlock(pos.above()) && level.getRawBrightness(pos.above(), 0) >= 9) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        } else {
            source.replace("BambooSaplingBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                    if (random.nextFloat() < (level.paperConfig().growthModifiers.bamboo / (100.0F * 3)) && level.isEmptyBlock(pos.above()) && level.getRawBrightness(pos.above(), 0) >= 9) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        }
        source.replace("BambooSaplingBlock/growBamboo(Level, BlockPos)/call above", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, pos.above(), Blocks.BAMBOO.defaultBlockState().setValue(BambooStalkBlock.LEAVES, BambooLeaves.SMALL), Block.UPDATE_ALL); // CraftBukkit - BlockSpreadEvent
        """);
    }
}
