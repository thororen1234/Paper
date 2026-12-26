package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BucketItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BucketItem/content", """
            private static @Nullable ItemStack itemLeftInHandAfterPlayerBucketEmptyEvent = null; // Paper - Fix PlayerBucketEmptyEvent result itemstack

        """);
        source.replace("BucketItem/use(Level, Player, InteractionHand)/call send", """
                                    // ((ServerPlayer) user).connection.send(new ClientboundBlockUpdatePacket(world, blockposition)); // SPIGOT-5163 (see PlayerInteractManager) // Paper - Don't resend blocks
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
        source.replace("BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult, Direction, BlockPos, ItemStack, InteractionHand)/call send", """
                            // ((ServerPlayer) entityhuman).connection.send(new ClientboundBlockUpdatePacket(world, blockposition)); // SPIGOT-4238: needed when looking through entity // Paper - Don't resend blocks
        """);
        source.insert(
            //? if >= 1.21.3 {
            "tail BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult, Direction, BlockPos, ItemStack, InteractionHand)/block [9/19]",
            //?} else {
            /*"after BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult, Direction, BlockPos, ItemStack, InteractionHand)/if [6/11]",
            *///?}
            """
                        itemLeftInHandAfterPlayerBucketEmptyEvent = event.getItemStack() != null ? event.getItemStack().equals(CraftItemStack.asNewCraftStack(net.minecraft.world.item.Items.BUCKET)) ? null : CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY; // Paper - Fix PlayerBucketEmptyEvent result itemstack
        """);
    }
}
