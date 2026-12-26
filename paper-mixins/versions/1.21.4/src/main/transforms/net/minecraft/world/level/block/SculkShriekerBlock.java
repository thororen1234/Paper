package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkShriekerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SculkShriekerBlock/stepOn(Level, BlockPos, BlockState, Entity)/sculkShrieker", """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(serverPlayer, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null).isCancelled()) return; // CraftBukkit
        """);
        source.insert("before SculkShriekerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                // CraftBukkit start - Delegate to getExpDrop
            }

            @Override
            public int getExpDrop(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience) {
        """);
        source.replace("SculkShriekerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/call of", """
                    return this.tryDropExperience(level, pos, stack, ConstantInt.of(5));
        """);
        source.insert("tail SculkShriekerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)", """
                return 0;
                // CraftBukkit end
        """);
    }
}
