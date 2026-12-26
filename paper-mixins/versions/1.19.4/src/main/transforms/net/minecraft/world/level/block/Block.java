package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Block implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Block/descriptionId", """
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
        source.insert("after Block/dropResources(BlockState, LevelAccessor, BlockPos, BlockEntity)", """
            // Paper start
            public static boolean dropResources(BlockState state, LevelAccessor world, BlockPos pos, @Nullable BlockEntity blockEntity, BlockPos source) {
                if (world instanceof ServerLevel) {
                    List<org.bukkit.inventory.ItemStack> items = com.google.common.collect.Lists.newArrayList();
                    for (net.minecraft.world.item.ItemStack drop : net.minecraft.world.level.block.Block.getDrops(state, world.getMinecraftWorld(), pos, blockEntity)) {
                        items.add(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(drop));
                    }
                    io.papermc.paper.event.block.BlockBreakBlockEvent event = new io.papermc.paper.event.block.BlockBreakBlockEvent(org.bukkit.craftbukkit.block.CraftBlock.at(world, pos), org.bukkit.craftbukkit.block.CraftBlock.at(world, source), items);
                    event.callEvent();
                    for (var drop : event.getDrops()) {
                        popResource(world.getMinecraftWorld(), pos, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(drop));
                    }
                    state.spawnAfterBreak(world.getMinecraftWorld(), pos, ItemStack.EMPTY, true);
                }
                return true;
            }
            // Paper end
        """);
        source.insert("head Block/popExperience(ServerLevel, BlockPos, int)", """
                // Paper start - add player parameter
                popExperience(world, pos, size, null);
            }
            public void popExperience(ServerLevel world, BlockPos pos, int size, net.minecraft.server.level.ServerPlayer player) {
                // Paper end - add player parameter
        """);
        source.replace("Block/popExperience(ServerLevel, BlockPos, int)/call award", """
                    ExperienceOrb.award(world, Vec3.atCenterOf(pos), size, org.bukkit.entity.ExperienceOrb.SpawnReason.BLOCK_BREAK, player); // Paper
        """);
    }
}
