package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseFireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access BlockGetter", """
        import net.minecraft.world.item.context.UseOnContext;
        """);
        source.insert("before BaseFireBlock/entityInside(BlockState, Level, BlockPos, Entity)/call fireImmune", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("BaseFireBlock/entityInside(BlockState, Level, BlockPos, Entity)/float_literal", """
                        // CraftBukkit start
                        org.bukkit.event.entity.EntityCombustEvent event = new org.bukkit.event.entity.EntityCombustByBlockEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), entity.getBukkitEntity(), 8.0F);
                        level.getCraftServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entity.igniteForSeconds(event.getDuration(), false);
                            // Paper start - fix EntityCombustEvent cancellation
                        } else {
                            entity.setRemainingFireTicks(entity.getRemainingFireTicks() - 1);
                            // Paper end - fix EntityCombustEvent cancellation
                        }
                        // CraftBukkit end
        """);
        source.replace("head BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)", "after BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/pos", """
            protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving, UseOnContext context) { // CraftBukkit - context
        """);
        source.replace("BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call get", """
                            optional.get().createPortalBlocks(level, (context == null) ? null : context.getPlayer()); // CraftBukkit - player
        """);
        source.replace("BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/boolean_literal", """
                        this.fireExtinguished(level, pos); // CraftBukkit - fuel block broke
        """);
        source.replace("head BaseFireBlock/inPortalDimension(Level)", "tail BaseFireBlock/inPortalDimension(Level)", """
                return level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.OVERWORLD || level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER; // CraftBukkit - getTypeKey()
        """);
        source.insert("tail BaseFireBlock", """

            // CraftBukkit start
            protected void fireExtinguished(net.minecraft.world.level.LevelAccessor world, BlockPos position) {
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, position, Blocks.AIR.defaultBlockState()).isCancelled()) {
                    world.removeBlock(position, false);
                }
            }
            // CraftBukkit end
        """);
    }
}
