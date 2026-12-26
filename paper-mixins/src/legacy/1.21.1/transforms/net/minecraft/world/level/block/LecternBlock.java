package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LecternBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "LecternBlock/placeBook(LivingEntity, Level, BlockPos, BlockState, ItemStack)/use stack",
            //?} else {
            /*"after LecternBlock/placeBook(LivingEntity, Level, BlockPos, BlockState, ItemStack)/instance_of", "after LecternBlock/placeBook(LivingEntity, Level, BlockPos, BlockState, ItemStack)/int_literal",
            *///?}
            """
                    // Paper start - Add PlayerInsertLecternBookEvent
                    ItemStack eventSourcedBookStack = null;
                    if (user instanceof final net.minecraft.server.level.ServerPlayer serverPlayer) {
                        final io.papermc.paper.event.player.PlayerInsertLecternBookEvent event = new io.papermc.paper.event.player.PlayerInsertLecternBookEvent(
                            serverPlayer.getBukkitEntity(),
                            org.bukkit.craftbukkit.block.CraftBlock.at(world, pos),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack.copyWithCount(1))
                        );
                        if (!event.callEvent()) return;
                        eventSourcedBookStack = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getBook());
                    }
                    if (eventSourcedBookStack == null) {
                        eventSourcedBookStack = stack.consumeAndReturn(1, user);
                    } else {
                        stack.consume(1, user);
                    }
                    tileentitylectern.setBook(eventSourcedBookStack);
                    // Paper end - Add PlayerInsertLecternBookEvent
        """);
        source.insert("head LecternBlock/changePowered(Level, BlockPos, BlockState, boolean)",
        //? if >= 1.21.3 {
            """
                // Paper start - Call BlockRedstoneEvent properly
                final int currentRedstoneLevel = state.getValue(LecternBlock.POWERED) ? 15 : 0, targetRedstoneLevel = powered ? 15 : 0;
                if (currentRedstoneLevel != targetRedstoneLevel) {
                    final org.bukkit.event.block.BlockRedstoneEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, pos, currentRedstoneLevel, targetRedstoneLevel);

                    if (event.getNewCurrent() != targetRedstoneLevel) {
                        return;
                    }
                }
                // Paper end - Call BlockRedstoneEvent properly
        """);
        //?} else {
        /*    """
                // Paper start - call BlockRedstoneEvents for lecterns
                final int currentRedstoneLevel = state.getValue(LecternBlock.POWERED) ? 15 : 0, targetRedstoneLevel = powered ? 15 : 0;
                if (currentRedstoneLevel != targetRedstoneLevel) {
                    final org.bukkit.event.block.BlockRedstoneEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, pos, currentRedstoneLevel, targetRedstoneLevel);

                    if (event.getNewCurrent() != targetRedstoneLevel) {
                        return;
                    }
                }
                // Paper end - call BlockRedstoneEvents for lecterns
        """);
        *///?}
        source.replace("before LecternBlock/openScreen(Level, BlockPos, Player)/if", "after LecternBlock/openScreen(Level, BlockPos, Player)/type_cast", """
                if (tileentity instanceof LecternBlockEntity && player.openMenu((LecternBlockEntity) tileentity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
