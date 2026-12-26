package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RedStoneOreBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RedStoneOreBlock/attack(BlockState, Level, BlockPos, Player)/call interact", """
                interact(state, level, pos, player); // CraftBukkit - add player
        """);
        source.replace("RedStoneOreBlock/stepOn(Level, BlockPos, BlockState, Entity)/call interact", """
                    // CraftBukkit start
                    if (entity instanceof Player player) {
                        org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(player, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                        if (!event.isCancelled()) {
                            interact(level.getBlockState(pos), level, pos, entity); // add entity
                        }
                    } else {
                        org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos));
                        if (event.callEvent()) {
                            interact(level.getBlockState(pos), level, pos, entity); // add entity
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("RedStoneOreBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call interact", """
                    interact(state, level, pos, player); // CraftBukkit - add player
        """);
        source.replace("RedStoneOreBlock/interact(BlockState, Level, BlockPos)/pos", """
            private static void interact(final BlockState state, final Level level, final BlockPos pos, final Entity entity) { // CraftBukkit - add entity
        """);
        source.insert("before RedStoneOreBlock/interact(BlockState, Level, BlockPos)/call setValue", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, state.setValue(RedStoneOreBlock.LIT, true))) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before RedStoneOreBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setValue", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, state.setValue(RedStoneOreBlock.LIT, false)).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("before RedStoneOreBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                    // CraftBukkit start - Delegated to getExpDrop
                }

                @Override
                public int getExpDrop(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
            """);
            source.replace("RedStoneOreBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/call of", """
                        return this.tryDropExperience(level, pos, tool, UniformInt.of(1, 5));
            """);
            source.insert("after RedStoneOreBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """

                    return 0;
                    // CraftBukkit end
            """);
        }
    }
}
