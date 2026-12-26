package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DoublePlantBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DoublePlantBlock/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/block", """
                , boolean includeDrops, boolean dropExp // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace("DoublePlantBlock/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/call playerDestroy", """
                super.playerDestroy(level, player, pos, Blocks.AIR.defaultBlockState(), blockEntity, destroyedWith, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion;
        """);
        source.insert("before DoublePlantBlock/preventDropFromBottomPart(Level, BlockPos, BlockState, Player)/part", """
                // CraftBukkit start
                if (((net.minecraft.server.level.ServerLevel)level).hasPhysicsEvent && org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(level, pos).isCancelled()) { // Paper
                    return;
                }
                // CraftBukkit end
        """);
    }
}
