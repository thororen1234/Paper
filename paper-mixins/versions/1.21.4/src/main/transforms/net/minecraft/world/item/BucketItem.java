package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BucketItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BucketItem", """
            private static @Nullable ItemStack itemLeftInHandAfterPlayerBucketEmptyEvent = null; // Paper - Fix PlayerBucketEmptyEvent result itemstack
        """);
        source.insert("before BucketItem/use(Level, Player, InteractionHand)/call pickupBlock", """
                            // CraftBukkit start
                            ItemStack dummyFluid = bucketPickup.pickupBlock(player, org.bukkit.craftbukkit.util.DummyGeneratorAccess.INSTANCE, blockPos, blockState);
                            if (dummyFluid.isEmpty()) return InteractionResult.FAIL; // Don't fire event if the bucket won't be filled.
                            org.bukkit.event.player.PlayerBucketFillEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketFillEvent((net.minecraft.server.level.ServerLevel) level, player, blockPos, blockPos, playerPovHitResult.getDirection(), itemInHand, dummyFluid.getItem(), hand);

                            if (event.isCancelled()) {
                                // ((ServerPlayer) user).connection.send(new ClientboundBlockUpdatePacket(level, blockPos)); // SPIGOT-5163 (see PlayerInteractManager) // Paper - Don't resend blocks
                                ((ServerPlayer) player).getBukkitEntity().updateInventory(); // SPIGOT-4541
                                return InteractionResult.FAIL;
                            }
                            // CraftBukkit end
        """);
        source.replace("BucketItem/use(Level, Player, InteractionHand)/itemStack1", """
                                ItemStack itemStack1 = ItemUtils.createFilledResult(itemInHand, player, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack())); // CraftBukkit
        """);
        source.replace("BucketItem/use(Level, Player, InteractionHand)/call emptyContents", """
                        if (this.emptyContents(player, level, blockPos2, playerPovHitResult, playerPovHitResult.getDirection(), blockPos, itemInHand, hand)) { // CraftBukkit
        """);
        source.insert("head BucketItem/getEmptySuccessItem(ItemStack, Player)", """
                // Paper start - Fix PlayerBucketEmptyEvent result itemstack
                if (itemLeftInHandAfterPlayerBucketEmptyEvent != null) {
                    ItemStack itemInHand = itemLeftInHandAfterPlayerBucketEmptyEvent;
                    itemLeftInHandAfterPlayerBucketEmptyEvent = null;
                    return itemInHand;
                }
                // Paper end - Fix PlayerBucketEmptyEvent result itemstack
        """);
        source.insert("before BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult)/flowingFluid", """
                // CraftBukkit start
                return this.emptyContents(player, level, pos, result, null, null, null, InteractionHand.MAIN_HAND);
            }

            public boolean emptyContents(@Nullable Player player, Level level, BlockPos pos, @Nullable BlockHitResult result, Direction enumdirection, BlockPos clicked, ItemStack itemstack, InteractionHand enumhand) {
                // CraftBukkit end
        """);
        source.insert("before BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult)/use flag", """
                    // CraftBukkit start
                    if (flag && player != null) {
                        org.bukkit.event.player.PlayerBucketEmptyEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketEmptyEvent((net.minecraft.server.level.ServerLevel) level, player, pos, clicked, enumdirection, itemstack, enumhand);
                        if (event.isCancelled()) {
                            // ((ServerPlayer) player).connection.send(new ClientboundBlockUpdatePacket(level, pos)); // SPIGOT-4238: needed when looking through entity // Paper - Don't resend blocks
                            ((ServerPlayer) player).getBukkitEntity().updateInventory(); // SPIGOT-4541
                            return false;
                        }
                        itemLeftInHandAfterPlayerBucketEmptyEvent = event.getItemStack() != null ? event.getItemStack().equals(org.bukkit.craftbukkit.inventory.CraftItemStack.asNewCraftStack(net.minecraft.world.item.Items.BUCKET)) ? null : org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY; // Paper - Fix PlayerBucketEmptyEvent result itemstack
                    }
                    // CraftBukkit end
        """);
        source.replace("BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult)/use result", """
                        return result != null && this.emptyContents(player, level, result.getBlockPos().relative(result.getDirection()), null, enumdirection, clicked, itemstack, enumhand); // CraftBukkit
        """);
    }
}
