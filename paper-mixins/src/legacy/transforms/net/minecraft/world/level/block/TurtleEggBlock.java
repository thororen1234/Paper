package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TurtleEggBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "head TurtleEggBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "after TurtleEggBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/use tool",
            //?} else {
            /*"head TurtleEggBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "after TurtleEggBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/call playerDestroy",
            *///?}
            """
            public void playerDestroy(Level world, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool, boolean includeDrops, boolean dropExp) { // Paper - fix drops not preventing stats/food exhaustion
                super.playerDestroy(world, player, pos, state, blockEntity, tool, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion
        """);
    }
}
