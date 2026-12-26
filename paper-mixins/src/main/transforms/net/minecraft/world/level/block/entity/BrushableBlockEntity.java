package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrushableBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BrushableBlockEntity/brush(long, ServerLevel, LivingEntity, Direction, ItemStack)/call unpackLootTable", """
                // Paper start - EntityChangeBlockEvent
                // The vanilla logic here is *so* backwards, we'd be moving basically *all* following calls down.
                // Instead, compute vanilla ourselves up here and just replace the below usages with our computed values for a free diff-on-change.
                final int currentCompletionStage = this.getCompletionState();
                final boolean enoughBrushesToBreak = ++this.brushCount >= REQUIRED_BRUSHES_TO_BREAK;
                final int nextCompletionStage = this.getCompletionState();
                final boolean differentCompletionStages = currentCompletionStage != nextCompletionStage;
                final BlockState nextBrokenBlockState = this.getBlockState().setValue(BlockStateProperties.DUSTED, nextCompletionStage);
                if (enoughBrushesToBreak || differentCompletionStages) {
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(
                        user, this.worldPosition, enoughBrushesToBreak ? this.computeTurnsTo().defaultBlockState() : nextBrokenBlockState
                    )) {
                        this.brushCount--;
                        return false;
                    }
                }
                // Paper end - EntityChangeBlockEvent
        """);
        source.replace("before BrushableBlockEntity/brush(long, ServerLevel, LivingEntity, Direction, ItemStack)/previousCompletionState", "after BrushableBlockEntity/brush(long, ServerLevel, LivingEntity, Direction, ItemStack)/prefix_increment", """
                int previousCompletionState = currentCompletionStage; // Paper - EntityChangeBlockEvent - use precomputed - diff on change
                if (enoughBrushesToBreak) { // Paper - EntityChangeBlockEvent - use precomputed - diff on change
        """);
        source.replace("BrushableBlockEntity/brush(long, ServerLevel, LivingEntity, Direction, ItemStack)/call setValue", """
                    BlockState state = nextBrokenBlockState; // Paper - EntityChangeBlockEvent - use precomputed - diff on change
        """);
        source.insert("before BrushableBlockEntity/brushingCompleted(ServerLevel, LivingEntity, ItemStack)/turnsInto", """
            // Paper start - EntityChangeEvent - extract result block logic
                this.brushingCompleteUpdateBlock(this.computeTurnsTo());
            }

            private Block computeTurnsTo() {
            // Paper end - EntityChangeEvent - extract result block logic
        """);
        source.insert("before BrushableBlockEntity/brushingCompleted(ServerLevel, LivingEntity, ItemStack)/call setBlockAndUpdate", """
            // Paper start - EntityChangeEvent - extract result block logic
                return turnsInto;
            }

            public void brushingCompleteUpdateBlock(final Block turnsInto) {
            // Paper end - EntityChangeEvent - extract result block logic
        """);
        source.replace("BrushableBlockEntity/dropContent(ServerLevel, LivingEntity, ItemStack)/call addFreshEntity", """
                    // CraftBukkit start
                    if (user instanceof final ServerPlayer serverPlayer) {
                        org.bukkit.block.Block bblock = org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.worldPosition);
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDropItemEvent(bblock, bblock.getState(), serverPlayer, java.util.List.of(entity));
                    }
                    // CraftBukkit end
        """);
    }
}
