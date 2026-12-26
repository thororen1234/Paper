package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseFireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BaseFireBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/access CLEAR_FREEZE", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
                final BlockPos savedPos = pos.immutable(); // Paper - track fire contact
        """);
        source.replace("BaseFireBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call hurt", """
                effectApplier.runAfter(InsideBlockEffectType.FIRE_IGNITE, e -> e.hurt(e.level().damageSources().inFire().eventBlockDamager(level, savedPos), this.fireDamage)); // Paper
        """);
        source.replace("BaseFireBlock/fireIgnite(Entity)/entity", """
            public static void fireIgnite(final Entity entity, BlockPos pos) { // Paper - track position inside effect was triggered on
        """);
        source.replace("BaseFireBlock/fireIgnite(Entity)/call igniteForSeconds", """
                        // CraftBukkit start
                        org.bukkit.event.entity.EntityCombustEvent event = new org.bukkit.event.entity.EntityCombustByBlockEvent(org.bukkit.craftbukkit.block.CraftBlock.at(entity.level(), pos), entity.getBukkitEntity(), 8.0F);
                        entity.level().getCraftServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entity.igniteForSeconds(event.getDuration(), false);
                            // Paper start - fix EntityCombustEvent cancellation
                        } else {
                            entity.setRemainingFireTicks(entity.getRemainingFireTicks() - 1);
                            // Paper end - fix EntityCombustEvent cancellation
                        }
                        // CraftBukkit end
        """);
        source.replace("BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/pos", """
            protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston, net.minecraft.world.item.context.UseOnContext context) { // CraftBukkit - context
        """);
        source.replace("BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call get", """
                            optionalShape.get().createPortalBlocks(level, (context == null) ? null : context.getPlayer()); // CraftBukkit - player
        """);
        source.replace("BaseFireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/call removeBlock", """
                        this.fireExtinguished(level, pos); // CraftBukkit - fuel block broke
        """);
        source.replace("BaseFireBlock/inPortalDimension(Level)/call dimension", """
                return level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.OVERWORLD || level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER; // CraftBukkit - getTypeKey()
        """);
        source.insert("after BaseFireBlock/isPortal(Level, BlockPos, Direction)", """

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
