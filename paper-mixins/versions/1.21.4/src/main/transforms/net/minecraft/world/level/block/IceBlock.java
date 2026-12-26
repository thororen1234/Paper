package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head IceBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "after IceBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/use te", """
            public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity te, ItemStack stack, boolean includeDrops, boolean dropExp) { // Paper - fix drops not preventing stats/food exhaustion
                super.playerDestroy(level, player, pos, state, te, stack, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion
                // Paper start - Improve Block#breakNaturally API
                this.afterDestroy(level, pos, stack);
            }
            public void afterDestroy(Level level, BlockPos pos, ItemStack stack) {
                // Paper end - Improve Block#breakNaturally API
        """);
        source.insert("head IceBlock/melt(BlockState, Level, BlockPos)", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, level.dimensionType().ultraWarm() ? Blocks.AIR.defaultBlockState() : Blocks.WATER.defaultBlockState()).isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
