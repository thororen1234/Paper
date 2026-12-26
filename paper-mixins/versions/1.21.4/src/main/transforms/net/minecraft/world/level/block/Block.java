package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Block implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Block/item", """
            // Paper start - Protect Bedrock and End Portal/Frames from being destroyed
            public final boolean isDestroyable() {
                return io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits ||
                    this != Blocks.BARRIER &&
                    this != Blocks.BEDROCK &&
                    this != Blocks.END_PORTAL_FRAME &&
                    this != Blocks.END_PORTAL &&
                    this != Blocks.END_GATEWAY &&
                    this != Blocks.COMMAND_BLOCK &&
                    this != Blocks.REPEATING_COMMAND_BLOCK &&
                    this != Blocks.CHAIN_COMMAND_BLOCK &&
                    this != Blocks.STRUCTURE_BLOCK &&
                    this != Blocks.JIGSAW;
            }
            // Paper end - Protect Bedrock and End Portal/Frames from being destroyed
        """);
        source.replace("head Block/isShapeFullBlock(VoxelShape)", "tail Block/isShapeFullBlock(VoxelShape)", """
                return ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$isFullBlock(); // Paper - optimise collisions
        """);
        source.insert("before Block/dropResources(BlockState, Level, BlockPos)", """
            // Paper start - Add BlockBreakBlockEvent
            public static boolean dropResources(BlockState state, LevelAccessor levelAccessor, BlockPos pos, @Nullable BlockEntity blockEntity, BlockPos source) {
                if (levelAccessor instanceof ServerLevel serverLevel) {
                    List<org.bukkit.inventory.ItemStack> items = new java.util.ArrayList<>();
                    for (ItemStack drop : Block.getDrops(state, serverLevel, pos, blockEntity)) {
                        items.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(drop));
                    }
                    Block block = state.getBlock(); // Paper - Properly handle xp dropping
                    io.papermc.paper.event.block.BlockBreakBlockEvent event = new io.papermc.paper.event.block.BlockBreakBlockEvent(org.bukkit.craftbukkit.block.CraftBlock.at(levelAccessor, pos), org.bukkit.craftbukkit.block.CraftBlock.at(levelAccessor, source), items);
                    event.setExpToDrop(block.getExpDrop(state, serverLevel, pos, net.minecraft.world.item.ItemStack.EMPTY, true)); // Paper - Properly handle xp dropping
                    event.callEvent();
                    for (org.bukkit.inventory.ItemStack drop : event.getDrops()) {
                        popResource(serverLevel, pos, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(drop));
                    }
                    state.spawnAfterBreak(serverLevel, pos, ItemStack.EMPTY, false); // Paper - Properly handle xp dropping
                    block.popExperience(serverLevel, pos, event.getExpToDrop()); // Paper - Properly handle xp dropping
                }
                return true;
            }
            // Paper end - Add BlockBreakBlockEvent

        """);
        source.insert("head Block/dropResources(BlockState, Level, BlockPos, BlockEntity, Entity, ItemStack)", """
            // Paper start - Properly handle xp dropping
                dropResources(state, level, pos, blockEntity, entity, tool, true);
            }
            public static void dropResources(BlockState state, Level level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity entity, ItemStack tool, boolean dropExperience) {
            // Paper end - Properly handle xp dropping
        """);
        source.replace("Block/dropResources(BlockState, Level, BlockPos, BlockEntity, Entity, ItemStack)/boolean_literal", """
                    state.spawnAfterBreak((ServerLevel) level, pos, tool, dropExperience); // Paper - Properly handle xp dropping
        """);
        source.replace("Block/popResource(Level, Supplier<ItemEntity>, ItemStack)/call addFreshEntity", """
                    // CraftBukkit start
                    if (level.captureDrops != null) {
                        level.captureDrops.add(itemEntity);
                    } else {
                        level.addFreshEntity(itemEntity);
                    }
                    // CraftBukkit end
        """);
        source.insert("head Block/popExperience(ServerLevel, BlockPos, int)", """
                // Paper start - add entity parameter
                popExperience(level, pos, amount, null);
            }
            public void popExperience(ServerLevel level, BlockPos pos, int amount, net.minecraft.world.entity.Entity entity) {
                // Paper end - add entity parameter
        """);
        source.replace("Block/popExperience(ServerLevel, BlockPos, int)/use pos", """
                    ExperienceOrb.award(level, Vec3.atCenterOf(pos), amount, org.bukkit.entity.ExperienceOrb.SpawnReason.BLOCK_BREAK, entity); // Paper
        """);
        source.insert("before Block/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.insert("head Block/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", """
            // Paper start - fix drops not preventing stats/food exhaustion
                this.playerDestroy(level, player, pos, state, blockEntity, tool, true, true);
            }
            public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool, boolean includeDrops, boolean dropExp) {
            // Paper end - fix drops not preventing stats/food exhaustion
        """);
        source.replace("before Block/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/float_literal", "tail Block/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", """
                player.causeFoodExhaustion(0.005F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.BLOCK_MINED); // CraftBukkit - EntityExhaustionEvent
                if (includeDrops) { // Paper - fix drops not preventing stats/food exhaustion
                Block.dropResources(state, level, pos, blockEntity, player, tool, dropExp); // Paper - Properly handle xp dropping
                } // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace("before Block/tryDropExperience(ServerLevel, BlockPos, ItemStack, IntProvider)", "after Block/tryDropExperience(ServerLevel, BlockPos, ItemStack, IntProvider)/pos", """
            protected int tryDropExperience(ServerLevel level, BlockPos pos, ItemStack heldItem, IntProvider amount) { // CraftBukkit
        """);
        source.replace("Block/tryDropExperience(ServerLevel, BlockPos, ItemStack, IntProvider)/use pos", """
                    // CraftBukkit start
                    //this.popExperience(level, pos, i);
                    return i;
                    // CraftBukkit end
                }
                return 0; // CraftBukkit
            }
            // CraftBukkit start
            public int getExpDrop(BlockState iblockdata, ServerLevel worldserver, BlockPos blockposition, ItemStack itemstack, boolean flag) {
                return 0;
            }
            // CraftBukkit end

            // Spigot start
            public static float range(float min, float value, float max) {
                if (value < min) {
                    return min;
                }
                if (value > max) {
                    return max;
        """);
        source.insert("tail Block/tryDropExperience(ServerLevel, BlockPos, ItemStack, IntProvider)", """
                return value;
        """);
        source.insert("after Block/tryDropExperience(ServerLevel, BlockPos, ItemStack, IntProvider)", """
            // Spigot end
        """);
    }
}
