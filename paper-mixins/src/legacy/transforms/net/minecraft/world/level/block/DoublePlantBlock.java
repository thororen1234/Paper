package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DoublePlantBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head DoublePlantBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "tail DoublePlantBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", """
            public void playerDestroy(Level world, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool, boolean includeDrops, boolean dropExp) { // Paper - fix drops not preventing stats/food exhaustion
                super.playerDestroy(world, player, pos, Blocks.AIR.defaultBlockState(), blockEntity, tool, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace(
            //? if >= 1.21.3 {
            "DoublePlantBlock/preventDropFromBottomPart(Level, BlockPos, BlockState, Player)/use org",
            //?} else {
            /*"before DoublePlantBlock/preventDropFromBottomPart(Level, BlockPos, BlockState, Player)/call isCancelled", "before DoublePlantBlock/preventDropFromBottomPart(Level, BlockPos, BlockState, Player)/return",
            *///?}
            """
                if (((net.minecraft.server.level.ServerLevel)world).hasPhysicsEvent && org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(world, pos).isCancelled()) { // Paper
        """);
    }
}
