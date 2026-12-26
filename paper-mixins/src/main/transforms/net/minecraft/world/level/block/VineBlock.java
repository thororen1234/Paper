package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VineBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                        if (random.nextFloat() < (level.spigotConfig.vineModifier / (100.0F * 4))) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        } else {
            source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt", """
                        if (random.nextFloat() < (level.paperConfig().growthModifiers.vine / (100.0F * 4))) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        }
        source.insert("after VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/ccwTestPos", """
                                    // CraftBukkit start - Call BlockSpreadEvent
                                    BlockPos source = pos;
        """);
        source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [1/9]", """
                                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, testPos, this.defaultBlockState().setValue(getPropertyForFace(cwDirection), true), Block.UPDATE_CLIENTS);
        """);
        source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [2/9]", """
                                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, testPos, this.defaultBlockState().setValue(getPropertyForFace(ccwDirection), true), Block.UPDATE_CLIENTS);
        """);
        source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [3/9]", """
                                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, cwTestPos, this.defaultBlockState().setValue(getPropertyForFace(opposite), true), Block.UPDATE_CLIENTS);
        """);
        source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [4/9]", """
                                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, ccwTestPos, this.defaultBlockState().setValue(getPropertyForFace(opposite), true), Block.UPDATE_CLIENTS);
        """);
        source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [5/9]", """
                                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, source, testPos, this.defaultBlockState().setValue(UP, true), Block.UPDATE_CLIENTS);
        """);
        source.insert("after VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/if [7/17]", "                                // CraftBukkit end\n");
        source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [6/9]", """
                                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state.setValue(VineBlock.getPropertyForFace(testDirection), true), Block.UPDATE_CLIENTS); // CraftBukkit
        """);
        source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [7/9]", """
                                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state.setValue(UP, true), Block.UPDATE_CLIENTS); // CraftBukkit
        """);
        source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [8/9]", """
                                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, abovePos, aboveState, Block.UPDATE_CLIENTS); // CraftBukkit
        """);
        source.replace("VineBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [9/9]", """
                                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, belowPos, after, Block.UPDATE_CLIENTS); // CraftBukkit
        """);
    }
}
