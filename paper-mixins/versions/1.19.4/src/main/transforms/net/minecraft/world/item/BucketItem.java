package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BucketItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BucketItem", """

            private static @Nullable ItemStack itemLeftInHandAfterPlayerBucketEmptyEvent = null; // Paper
        """);
        source.insert("head BucketItem/getEmptySuccessItem(ItemStack, Player)", """
                // Paper start
                if (itemLeftInHandAfterPlayerBucketEmptyEvent != null) {
                    ItemStack itemInHand = itemLeftInHandAfterPlayerBucketEmptyEvent;
                    itemLeftInHandAfterPlayerBucketEmptyEvent = null;
                    return itemInHand;
                }
                // Paper end
        """);
        source.insert("after BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult, Direction, BlockPos, ItemStack, InteractionHand)/if [3/6]", """
                        itemLeftInHandAfterPlayerBucketEmptyEvent = event.getItemStack() != null ? event.getItemStack().equals(CraftItemStack.asNewCraftStack(net.minecraft.world.item.Items.BUCKET)) ? null : CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY; // Paper - fix empty event result itemstack
        """);
    }
}
