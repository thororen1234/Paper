package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LecternBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LecternBlock/placeBook(LivingEntity, Level, BlockPos, BlockState, ItemStack)/use stack", """
                    // Paper start - Add PlayerInsertLecternBookEvent
                    ItemStack eventSourcedBookStack = null;
                    if (entity instanceof final net.minecraft.server.level.ServerPlayer serverPlayer) {
                        final io.papermc.paper.event.player.PlayerInsertLecternBookEvent event = new io.papermc.paper.event.player.PlayerInsertLecternBookEvent(
                            serverPlayer.getBukkitEntity(),
                            org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack.copyWithCount(1))
                        );
                        if (!event.callEvent()) return;
                        eventSourcedBookStack = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getBook());
                    }
                    if (eventSourcedBookStack == null) {
                        eventSourcedBookStack = stack.consumeAndReturn(1, entity);
                    } else {
                        stack.consume(1, entity);
                    }
                    lecternBlockEntity.setBook(eventSourcedBookStack);
                    // Paper end - Add PlayerInsertLecternBookEvent
        """);
        source.insert("head LecternBlock/changePowered(Level, BlockPos, BlockState, boolean)", """
                // Paper start - Call BlockRedstoneEvent properly
                final int currentRedstoneLevel = state.getValue(LecternBlock.POWERED) ? 15 : 0, targetRedstoneLevel = powered ? 15 : 0;
                if (currentRedstoneLevel != targetRedstoneLevel) {
                    final org.bukkit.event.block.BlockRedstoneEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, currentRedstoneLevel, targetRedstoneLevel);

                    if (event.getNewCurrent() != targetRedstoneLevel) {
                        return;
                    }
                }
                // Paper end - Call BlockRedstoneEvent properly
        """);
        source.replace("head LecternBlock/popBook(BlockState, Level, BlockPos)", "after LecternBlock/popBook(BlockState, Level, BlockPos)/instance_of", """
                if (level.getBlockEntity(pos, false) instanceof LecternBlockEntity lecternBlockEntity) { // CraftBukkit - don't validate, type may be changed already
        """);
        source.insert("before LecternBlock/popBook(BlockState, Level, BlockPos)/f", """
                    if (itemStack.isEmpty()) return; // CraftBukkit - SPIGOT-5500
        """);
        source.replace("before LecternBlock/openScreen(Level, BlockPos, Player)/if", "after LecternBlock/openScreen(Level, BlockPos, Player)/type_cast", """
                if (blockEntity instanceof LecternBlockEntity lecternBlockEntity && player.openMenu(lecternBlockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
