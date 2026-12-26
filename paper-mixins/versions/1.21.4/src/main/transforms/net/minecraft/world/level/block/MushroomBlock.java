package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MushroomBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MushroomBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", """
                if (random.nextFloat() < (level.spigotConfig.mushroomModifier / (100.0f * 25))) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
        source.insert("after MushroomBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/blockPos1", """
                    final BlockPos sourcePos = pos; // Paper - Use correct source for mushroom block spread event
        """);
        source.replace("MushroomBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, sourcePos, blockPos1, state, 2); // CraftBukkit // Paper - Use correct source for mushroom block spread event
        """);
        source.insert("before MushroomBlock/growMushroom(ServerLevel, BlockPos, BlockState, RandomSource)/call place", """
                    SaplingBlock.treeType = (this == Blocks.BROWN_MUSHROOM) ? org.bukkit.TreeType.BROWN_MUSHROOM : org.bukkit.TreeType.RED_MUSHROOM; // CraftBukkit
        """);
    }
}
