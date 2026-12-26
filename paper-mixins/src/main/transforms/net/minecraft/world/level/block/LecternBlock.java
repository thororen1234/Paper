package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LecternBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LecternBlock/placeBook(LivingEntity, Level, BlockPos, BlockState, ItemStack)/call setBook", """
                    // Paper start - Add PlayerInsertLecternBookEvent
                    ItemStack eventSourcedBookStack = null;
                    if (sourceEntity instanceof final net.minecraft.server.level.ServerPlayer serverPlayer) {
                        final io.papermc.paper.event.player.PlayerInsertLecternBookEvent event = new io.papermc.paper.event.player.PlayerInsertLecternBookEvent(
                            serverPlayer.getBukkitEntity(),
                            org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(book.copyWithCount(1))
                        );
                        if (!event.callEvent()) return;
                        eventSourcedBookStack = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getBook());
                    }
                    if (eventSourcedBookStack == null) {
                        eventSourcedBookStack = book.consumeAndReturn(1, sourceEntity);
                    } else {
                        book.consume(1, sourceEntity);
                    }
                    lectern.setBook(eventSourcedBookStack);
                    // Paper end - Add PlayerInsertLecternBookEvent
        """);
        source.insert("before LecternBlock/changePowered(Level, BlockPos, BlockState, boolean)/call setValue", """
                // Paper start - Call BlockRedstoneEvent
                if (state.getValue(POWERED) != isPowered) {
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, isPowered)) {
                        return;
                    }
                }
                // Paper end - Call BlockRedstoneEvent
        """);
        source.replace("before LecternBlock/openScreen(Level, BlockPos, Player)/call getBlockEntity", "after LecternBlock/openScreen(Level, BlockPos, Player)/call openMenu", """
                if (level.getBlockEntity(pos) instanceof LecternBlockEntity lecternBlockEntity && player.openMenu(lecternBlockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
