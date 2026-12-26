package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RedStoneOreBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RedStoneOreBlock/attack(BlockState, Level, BlockPos, Player)/block", "after RedStoneOreBlock/attack(BlockState, Level, BlockPos, Player)/use interact", """
                interact(state, level, pos, player); // CraftBukkit - add entityhuman
        """);
        source.replace("RedStoneOreBlock/stepOn(Level, BlockPos, BlockState, Entity)/use interact", """
                    // CraftBukkit start
                    if (entity instanceof Player) {
                        org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((Player) entity, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                        if (!event.isCancelled()) {
                            RedStoneOreBlock.interact(level.getBlockState(pos), level, pos, entity); // add entity
                        }
                    } else {
                        org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                        level.getCraftServer().getPluginManager().callEvent(event);
                        if (!event.isCancelled()) {
                            RedStoneOreBlock.interact(level.getBlockState(pos), level, pos, entity); // add entity
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("RedStoneOreBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/use state", """
                    interact(state, level, pos, player); // CraftBukkit - add entityhuman
        """);
        source.replace("before RedStoneOreBlock/interact(BlockState, Level, BlockPos)", "after RedStoneOreBlock/interact(BlockState, Level, BlockPos)/pos", """
            private static void interact(BlockState state, Level level, BlockPos pos, Entity entity) { // CraftBukkit - add Entity
        """);
        source.insert("before RedStoneOreBlock/interact(BlockState, Level, BlockPos)/int_literal", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, state.setValue(RedStoneOreBlock.LIT, true))) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before RedStoneOreBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use pos", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, state.setValue(RedStoneOreBlock.LIT, false)).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("before RedStoneOreBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", "after RedStoneOreBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/call of", """
                // CraftBukkit start - Delegated to getExpDrop
            }

            @Override
            public int getExpDrop(BlockState iblockdata, ServerLevel worldserver, BlockPos blockposition, ItemStack itemstack, boolean flag) {
                if (flag) {
                    return this.tryDropExperience(worldserver, blockposition, itemstack, UniformInt.of(1, 5));
        """);
        source.insert("tail RedStoneOreBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)", """

                return 0;
                // CraftBukkit end
        """);
    }
}
