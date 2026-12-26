package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DoublePlantBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head DoublePlantBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "tail DoublePlantBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", """
            public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity te, ItemStack stack, boolean includeDrops, boolean dropExp) { // Paper - fix drops not preventing stats/food exhaustion
                super.playerDestroy(level, player, pos, Blocks.AIR.defaultBlockState(), te, stack, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion;
        """);
        source.insert("head DoublePlantBlock/preventDropFromBottomPart(Level, BlockPos, BlockState, Player)", """
                // CraftBukkit start
                if (((net.minecraft.server.level.ServerLevel)level).hasPhysicsEvent && org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(level, pos).isCancelled()) { // Paper
                    return;
                }
                // CraftBukkit end
        """);
    }
}
