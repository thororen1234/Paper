package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BucketItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BucketItem/content", """
            private static @Nullable ItemStack itemLeftInHandAfterPlayerBucketEmptyEvent = null; // Paper

        """);
        source.replace("BucketItem/use(Level, Player, InteractionHand)/event", """
                                PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent((ServerLevel) world, user, blockposition, blockposition, movingobjectpositionblock.getDirection(), itemstack, dummyFluid.getItem(), hand); // Paper - add enumhand
        """);
        source.replace("BucketItem/use(Level, Player, InteractionHand)/call emptyContents", """
                            if (this.emptyContents(user, world, blockposition2, movingobjectpositionblock, movingobjectpositionblock.getDirection(), blockposition, itemstack, hand)) { // CraftBukkit // Paper - add enumhand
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
        source.replace("after BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult)/pos", "tail BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult)", """
                // Paper start - add enumHand
                return emptyContents(player, world, pos, hitResult, null, null, null, null);
        """);
        source.replace("before BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult, Direction, BlockPos, ItemStack)", "head BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult, Direction, BlockPos, ItemStack)", """
            public boolean emptyContents(Player entityhuman, Level world, BlockPos blockposition, @Nullable BlockHitResult movingobjectpositionblock, Direction enumdirection, BlockPos clicked, ItemStack itemstack, InteractionHand enumhand) {
                // Paper end
        """);
        source.replace("BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult, Direction, BlockPos, ItemStack)/event", """
                        PlayerBucketEmptyEvent event = CraftEventFactory.callPlayerBucketEmptyEvent((ServerLevel) world, entityhuman, blockposition, clicked, enumdirection, itemstack, enumhand); // Paper - add enumhand
        """);
        source.insert("after BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult, Direction, BlockPos, ItemStack)/if [3/6]", """
                        itemLeftInHandAfterPlayerBucketEmptyEvent = event.getItemStack() != null ? event.getItemStack().equals(CraftItemStack.asNewCraftStack(net.minecraft.world.item.Items.BUCKET)) ? null : CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY; // Paper - fix empty event result itemstack
        """);
        source.replace("before BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult, Direction, BlockPos, ItemStack)/call relative", "before BucketItem/emptyContents(Player, Level, BlockPos, BlockHitResult, Direction, BlockPos, ItemStack)/call is", """
                        return movingobjectpositionblock != null && this.emptyContents(entityhuman, world, movingobjectpositionblock.getBlockPos().relative(movingobjectpositionblock.getDirection()), (BlockHitResult) null, enumdirection, clicked, itemstack, enumhand); // CraftBukkit // Paper
        """);
    }
}
