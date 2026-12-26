package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "head IceBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "after IceBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/use state",
            //?} else if >= 1.21.1 {
            /*"head IceBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "before IceBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/call hasTag",
            *///?} else {
            /*"head IceBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "before IceBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/equal_to",
            *///?}
            """
            public void playerDestroy(Level world, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool, boolean includeDrops, boolean dropExp) { // Paper - fix drops not preventing stats/food exhaustion
                super.playerDestroy(world, player, pos, state, blockEntity, tool, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion
                // Paper start - Improve Block#breakNaturally API
                this.afterDestroy(world, pos, tool);
            }
            public void afterDestroy(Level world, BlockPos pos, ItemStack tool) {
                // Paper end - Improve Block#breakNaturally API
        """);
    }
}
