package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ButtonBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ButtonBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call press", """
                // Paper start - Call BlockRedstoneEvent
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, true)) {
                    return InteractionResult.SUCCESS;
                }
                // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("before ButtonBlock/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/call press", """
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, true)) { // Paper - Call BlockRedstoneEvent
        """);
        source.insert("after ButtonBlock/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/call press", """
                    } // Paper - Call BlockRedstoneEvent
        """);
        source.insert("before ButtonBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call getValue", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before ButtonBlock/checkPressed(BlockState, Level, BlockPos)/use wasPressed", """
                // CraftBukkit start - Call interact event when arrows turn on wooden buttons
                if (wasPressed != shouldBePressed && shouldBePressed) {
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                    org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(firstArrow.getBukkitEntity(), block);
                    if (!event.callEvent()) {
                        return;
                    }
                }
                // CraftBukkit end
        """);
        source.insert("before ButtonBlock/checkPressed(BlockState, Level, BlockPos)/call setValue", """
                    // Paper start - Call BlockRedstoneEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, shouldBePressed)) {
                        return;
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
    }
}
