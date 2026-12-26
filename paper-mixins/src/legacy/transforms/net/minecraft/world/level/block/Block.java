package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Block implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Block/descriptionId",
        //? if >= 1.21.1 {
            """
            // Paper start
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
            public co.aikar.timings.Timing timing;
            public co.aikar.timings.Timing getTiming() {
                if (timing == null) {
                    timing = co.aikar.timings.MinecraftTimings.getBlockTiming(this);
                }
                return timing;
            }
            // Paper end
        """);
        //?} else {
        /*    """
            // Paper start
            public final boolean isDestroyable() {
                return io.papermc.paper.configuration.GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits ||
                    this != Blocks.BEDROCK &&
                    this != Blocks.END_PORTAL_FRAME &&
                    this != Blocks.END_PORTAL &&
                    this != Blocks.END_GATEWAY &&
                    this != Blocks.COMMAND_BLOCK &&
                    this != Blocks.REPEATING_COMMAND_BLOCK &&
                    this != Blocks.CHAIN_COMMAND_BLOCK &&
                    this != Blocks.BARRIER &&
                    this != Blocks.STRUCTURE_BLOCK &&
                    this != Blocks.JIGSAW;
            }
            public co.aikar.timings.Timing timing;
            public co.aikar.timings.Timing getTiming() {
                if (timing == null) {
                    timing = co.aikar.timings.MinecraftTimings.getBlockTiming(this);
                }
                return timing;
            }
            // Paper end
        """);
        *///?}
        source.replace("head Block/isShapeFullBlock(VoxelShape)", "tail Block/isShapeFullBlock(VoxelShape)",
        //? if >= 1.21.1 {
            """
                return ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$isFullBlock(); // Paper - optimise collisions
        """);
        //?} else {
        /*    """
                return shape.isFullBlock(); // Paper - optimise collisions
        """);
        *///?}
        source.insert("before Block/dropResources(BlockState, Level, BlockPos, BlockEntity, Entity, ItemStack)", """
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
                dropResources(state, world, pos, blockEntity, entity, tool, true);
            }
            public static void dropResources(BlockState state, Level world, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity entity, ItemStack tool, boolean dropExperience) {
            // Paper end - Properly handle xp dropping
        """);
        source.replace("after Block/dropResources(BlockState, Level, BlockPos, BlockEntity, Entity, ItemStack)/call forEach", "after Block/dropResources(BlockState, Level, BlockPos, BlockEntity, Entity, ItemStack)/boolean_literal", """
                    state.spawnAfterBreak((ServerLevel) world, pos, tool, dropExperience); // Paper - Properly handle xp dropping
        """);
        source.insert("head Block/popExperience(ServerLevel, BlockPos, int)", """
                // Paper start - add entity parameter
                popExperience(world, pos, size, null);
            }
            public void popExperience(ServerLevel world, BlockPos pos, int size, net.minecraft.world.entity.Entity entity) {
                // Paper end - add entity parameter
        """);
        source.replace("Block/popExperience(ServerLevel, BlockPos, int)/call award", """
                    ExperienceOrb.award(world, Vec3.atCenterOf(pos), size, org.bukkit.entity.ExperienceOrb.SpawnReason.BLOCK_BREAK, entity); // Paper
        """);
        source.insert("before Block/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.insert("head Block/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", """
                // Paper start - fix drops not preventing stats/food exhaustion
                this.playerDestroy(world, player, pos, state, blockEntity, tool, true, true);
            }
            public void playerDestroy(Level world, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool, boolean includeDrops, boolean dropExp) {
                // Paper end - fix drops not preventing stats/food exhaustion
        """);
        source.replace("after Block/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/float_literal", "tail Block/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", """
                if (includeDrops) { // Paper - fix drops not preventing stats/food exhaustion
                Block.dropResources(state, world, pos, blockEntity, player, tool, dropExp); // Paper - Properly handle xp dropping
                } // Paper - fix drops not preventing stats/food exhaustion
        """);
    }
}
