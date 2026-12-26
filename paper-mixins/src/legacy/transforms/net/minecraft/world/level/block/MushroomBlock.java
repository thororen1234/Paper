package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MushroomBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MushroomBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/blockposition2", """
                    final BlockPos sourcePos = pos; // Paper - Use correct source for mushroom block spread event
        """);
        source.replace(
            //? if >= 1.21.3 {
            "MushroomBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use org",
            //?} else {
            /*"MushroomBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call handleBlockSpreadEvent",
            *///?}
            """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, sourcePos, blockposition2, state, 2); // CraftBukkit // Paper - Use correct source for mushroom block spread event
        """);
    }
}
