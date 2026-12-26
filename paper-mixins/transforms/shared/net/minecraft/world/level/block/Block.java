package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Block implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Block/UPDATE_NEIGHBORS", "after Block/UPDATE_SKIP_ALL_SIDEEFFECTS", """
            // Paper start - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_NEIGHBORS = 1; // Paper - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_CLIENTS = 2; // Paper - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_INVISIBLE = 4; // Paper - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_IMMEDIATE = 8; // Paper - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_KNOWN_SHAPE = 16; // Paper - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_SUPPRESS_DROPS = 32; // Paper - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_MOVE_BY_PISTON = 64; // Paper - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_SKIP_SHAPE_UPDATE_ON_WIRE = 128; // Paper - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS = 256; // Paper - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_SKIP_ON_PLACE = 512; // Paper - diff on change - all listed in UpdateFlags annotation
            public static final int UPDATE_SKIP_POI = 4096; // Paper - temporary flag until ItemStack cleanup is merged
            // Paper end - diff on change - all listed in UpdateFlags annotation
            public static final @Block.UpdateFlags int UPDATE_NONE = UPDATE_INVISIBLE | UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS; // Paper - help unpick a bit
            public static final @Block.UpdateFlags int UPDATE_ALL = UPDATE_NEIGHBORS | UPDATE_CLIENTS; // Paper - help unpick a bit
            public static final @Block.UpdateFlags int UPDATE_ALL_IMMEDIATE = UPDATE_NEIGHBORS | UPDATE_CLIENTS | UPDATE_IMMEDIATE; // Paper - help unpick a bit
            public static final @Block.UpdateFlags int UPDATE_SKIP_ALL_SIDEEFFECTS = UPDATE_KNOWN_SHAPE | UPDATE_SUPPRESS_DROPS | UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS | UPDATE_SKIP_ON_PLACE; // Paper - help unpick a bit
        """);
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
        source.replace("Block/isShapeFullBlock(VoxelShape)/call getUnchecked", """
                return ((ca.spottedleaf.moonrise.patches.collisions.shape.CollisionVoxelShape)shape).moonrise$isFullBlock(); // Paper - optimise collisions
        """);
        if (source.version().equals("26.3")) {
            source.insert("before Block/dropResources(BlockState, Level, BlockPos)", """
                // Paper start - Add BlockBreakBlockEvent
                public static boolean dropResources(final BlockState state, final Level level, final BlockPos pos, final @Nullable BlockEntity blockEntity, final BlockPos source) {
                    if (level instanceof ServerLevel serverLevel) {
                        List<org.bukkit.inventory.ItemStack> items = new java.util.ArrayList<>();
                        for (ItemStack drop : Block.getDrops(state, serverLevel, pos, blockEntity)) {
                            items.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(drop));
                        }
                        Block block = state.getBlock(); // Paper - Properly handle xp dropping
                        io.papermc.paper.event.block.BlockBreakBlockEvent event = new io.papermc.paper.event.block.BlockBreakBlockEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), org.bukkit.craftbukkit.block.CraftBlock.at(level, source), items);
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
        } else {
            source.insert("before Block/dropResources(BlockState, Level, BlockPos)", """
                // Paper start - Add BlockBreakBlockEvent
                public static boolean dropResources(
                    final BlockState state,
                    final Level level,
                    final BlockPos pos,
                    final @Nullable BlockEntity blockEntity,
                    final BlockPos source
                ) {
                    if (level instanceof ServerLevel serverLevel) {
                        List<org.bukkit.inventory.ItemStack> items = new java.util.ArrayList<>();
                        for (ItemStack drop : Block.getDrops(state, serverLevel, pos, blockEntity, null, ItemStack.EMPTY)) {
                            items.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(drop));
                        }
                        Block block = state.getBlock(); // Paper - Properly handle xp dropping
                        io.papermc.paper.event.block.BlockBreakBlockEvent event = new io.papermc.paper.event.block.BlockBreakBlockEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), org.bukkit.craftbukkit.block.CraftBlock.at(level, source), items);
                        event.setExpToDrop(block.getExpDrop(state, serverLevel, pos, net.minecraft.world.item.ItemStack.EMPTY, true)); // Paper - Properly handle xp dropping
                        event.callEvent();
                        for (org.bukkit.inventory.ItemStack drop : event.getDrops()) {
                            popResource(serverLevel, pos, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(drop));
                        }
                        state.spawnAfterBreak(serverLevel, pos, ItemStack.EMPTY, false, null); // Paper - Properly handle xp dropping
                        block.popExperience(serverLevel, pos, event.getExpToDrop()); // Paper - Properly handle xp dropping
                    }
                    return true;
                }
                // Paper end - Add BlockBreakBlockEvent

            """);
        }
        source.insert("before Block/dropResources(BlockState, Level, BlockPos, BlockEntity, Entity, ItemStack)", """
            // Paper start - Properly handle xp dropping
            public static void dropResources(final BlockState state, final Level level, final BlockPos pos, final @Nullable BlockEntity blockEntity, final @Nullable Entity breaker, final ItemStack tool) {
                dropResources(state, level, pos, blockEntity, breaker, tool, true);
            }
            // Paper end - Properly handle xp dropping

        """);
        source.insert("after Block/dropResources(BlockState, Level, BlockPos, BlockEntity, Entity, ItemStack)/tool", """
                , final boolean dropExperience // Paper - Properly handle xp dropping
        """);
        if (source.version().equals("26.3")) {
            source.replace("Block/dropResources(BlockState, Level, BlockPos, BlockEntity, Entity, ItemStack)/call spawnAfterBreak", """
                        state.spawnAfterBreak(serverLevel, pos, tool, dropExperience); // Paper - Properly handle xp dropping
            """);
        } else {
            source.replace("Block/dropResources(BlockState, Level, BlockPos, BlockEntity, Entity, ItemStack)/call spawnAfterBreak", """
                        state.spawnAfterBreak(serverLevel, pos, tool, dropExperience, breaker); // Paper - Properly handle xp dropping
            """);
        }
        source.replace("Block/popResource(Level, Supplier<ItemEntity>, ItemStack)/call addFreshEntity", """
                    // CraftBukkit start
                    if (level.captureDrops != null) {
                        level.captureDrops.add(entity);
                    } else {
                        level.addFreshEntity(entity);
                    }
                    // CraftBukkit end
        """);
        source.insert("before Block/popExperience(ServerLevel, BlockPos, int)/call get", """
                // Paper start - add entity parameter
                this.popExperience(level, pos, amount, null);
            }

            public void popExperience(ServerLevel level, BlockPos pos, int amount, net.minecraft.world.entity.@Nullable Entity entity) {
                // Paper end - add entity parameter
        """);
        source.replace("Block/popExperience(ServerLevel, BlockPos, int)/call award", """
                    ExperienceOrb.awardWithDirection(level, Vec3.atCenterOf(pos), net.minecraft.world.phys.Vec3.ZERO, amount, org.bukkit.entity.ExperienceOrb.SpawnReason.BLOCK_BREAK, entity, null); // Paper
        """);
        source.insert("before Block/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)", """
            // Paper start - fix drops not preventing stats/food exhaustion
            @Deprecated @io.papermc.paper.annotation.DoNotUse
            public void playerDestroy(final ServerLevel level, final ServerPlayer player, final BlockPos pos, final BlockState state, final @Nullable BlockEntity blockEntity, final ItemStack destroyedWith) {
                playerDestroy(level, player, pos, state, blockEntity, destroyedWith, true, true);
            }
            // Paper end - fix drops not preventing stats/food exhaustion

        """);
        source.insert("before Block/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/block", """
                , final boolean includeDrops, final boolean dropExp // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace("before Block/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/call causeFoodExhaustion", "after Block/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/call dropResources", """
                player.causeFoodExhaustion(0.005F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.BLOCK_MINED); // CraftBukkit - EntityExhaustionEvent
                if (includeDrops) { // Paper - fix drops not preventing stats/food exhaustion
                dropResources(state, level, pos, blockEntity, player, destroyedWith, dropExp); // Paper - Properly handle xp dropping
                } // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace("Block/tryDropExperience(ServerLevel, BlockPos, ItemStack, IntProvider)/pos", """
            protected int tryDropExperience(final ServerLevel level, final BlockPos pos, final ItemStack tool, final IntProvider xpRange) { // CraftBukkit
        """);
        source.replace("Block/tryDropExperience(ServerLevel, BlockPos, ItemStack, IntProvider)/call popExperience", """
                    // CraftBukkit start
                    // this.popExperience(level, pos, experience);
                    return experience;
        """);
        source.insert("after Block/tryDropExperience(ServerLevel, BlockPos, ItemStack, IntProvider)/if", """
                return 0;
            }

            public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience) {
                return 0;
        """);
        source.insert("after Block/tryDropExperience(ServerLevel, BlockPos, ItemStack, IntProvider)", "    // CraftBukkit end\n");
        source.insert("after Block/UpdateFlags/use Target", """
            @org.intellij.lang.annotations.MagicConstant(flags = {UPDATE_NEIGHBORS, UPDATE_CLIENTS, UPDATE_INVISIBLE, UPDATE_IMMEDIATE, UPDATE_KNOWN_SHAPE, UPDATE_SUPPRESS_DROPS, UPDATE_MOVE_BY_PISTON, UPDATE_SKIP_SHAPE_UPDATE_ON_WIRE, UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS, UPDATE_SKIP_ON_PLACE}) // Paper - add back source-retention annotation for IDE
        """);
    }
}
