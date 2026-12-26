package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkShriekerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SculkShriekerBlock/stepOn(Level, BlockPos, BlockState, Entity)/call ifPresent", """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(player, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null).isCancelled()) return; // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.insert("before SculkShriekerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                    // CraftBukkit start - Delegate to getExpDrop
                }

                @Override
                public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience) {
            """);
            source.replace("SculkShriekerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/call of", """
                        return this.tryDropExperience(level, pos, tool, ConstantInt.of(5));
            """);
            source.insert("after SculkShriekerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                    return 0;
                    // CraftBukkit end
            """);
        }
    }
}
