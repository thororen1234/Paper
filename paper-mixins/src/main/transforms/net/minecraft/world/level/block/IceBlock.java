package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after IceBlock/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/destroyedWith", """
                , boolean includeDrops, boolean dropExp // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace("IceBlock/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/call playerDestroy", """
                super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion
                // Paper start - Improve Block#breakNaturally API
                this.afterDestroy(level, pos, destroyedWith);
            }
            public void afterDestroy(Level level, BlockPos pos, ItemStack destroyedWith) {
                // Paper end - Improve Block#breakNaturally API
        """);
        if (source.version().equals("26.3")) {
            source.replace("IceBlock/melt(BlockState, Level, BlockPos)/call getValue", """
                    // Paper start - call BlockFadeEvent
                    final boolean waterEvaporates = level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos);
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, waterEvaporates ? Blocks.AIR.defaultBlockState() : Blocks.WATER.defaultBlockState()).isCancelled()) {
                        return;
                    }
                    if (waterEvaporates) {
                        // Paper end - call BlockFadeEvent
            """);
        } else {
            source.insert("before IceBlock/melt(BlockState, Level, BlockPos)/call of", """
                    // Paper start - call BlockFadeEvent
                    final boolean waterEvaporates = level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos);
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, waterEvaporates ? Blocks.AIR.defaultBlockState() : this.meltsInto()).isCancelled()) {
                        return;
                    }
            """);
            source.replace("IceBlock/melt(BlockState, Level, BlockPos)/call getValue", """
                    if (waterEvaporates) {
                        // Paper end - call BlockFadeEvent
            """);
        }
    }
}
