package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BucketItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BucketItem/content", """
            static @Nullable ItemStack itemLeftInHandAfterPlayerBucketEmptyEvent = null; // Paper - Fix PlayerBucketEmptyEvent result itemstack
        """);
        source.replace("BucketItem/use(Level, Player, InteractionHand)/call emptyContents", """
                    if (this.emptyContents(player, level, placePos, hitResult, hitResult.getDirection(), pos, itemStack, hand)) { // CraftBukkit
        """);
        source.insert("before BucketItem/use(Level, Player, InteractionHand)/call pickupBlock", """
                                // CraftBukkit start
                                ItemStack dummyFluid = bucketPickupBlock.pickupBlock(player, org.bukkit.craftbukkit.util.DummyLevelAccessor.INSTANCE, pos, blockState);
                                if (dummyFluid.isEmpty()) return InteractionResult.FAIL; // Don't fire event if the bucket won't be filled.
                                org.bukkit.event.player.PlayerBucketFillEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketFillEvent(level, player, pos, pos, hitResult.getDirection(), itemStack, dummyFluid.getItem(), hand);

                                if (event.isCancelled()) {
                                    player.containerMenu.sendAllDataToRemote(); // SPIGOT-4541
                                    return InteractionResult.FAIL;
                                }
                                // CraftBukkit end
        """);
        source.replace("BucketItem/use(Level, Player, InteractionHand)/result", """
                                    ItemStack result = ItemUtils.createFilledResult(itemStack, player, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack())); // CraftBukkit
        """);
        source.insert("before BucketItem/getEmptySuccessItem(ItemStack, Player)/call hasInfiniteMaterials", """
                // Paper start - Fix PlayerBucketEmptyEvent result itemstack
                if (itemLeftInHandAfterPlayerBucketEmptyEvent != null) {
                    ItemStack itemInHand = itemLeftInHandAfterPlayerBucketEmptyEvent;
                    itemLeftInHandAfterPlayerBucketEmptyEvent = null;
                    return itemInHand;
                }
                // Paper end - Fix PlayerBucketEmptyEvent result itemstack
        """);
        source.replace("BucketItem/emptyContents(LivingEntity, Level, BlockPos, BlockHitResult)/pos", """
            // CraftBukkit start
            public final boolean emptyContents(final @Nullable LivingEntity user, final Level level, final BlockPos pos, final @Nullable BlockHitResult hitResult) {
                return this.emptyContents(user, level, pos, hitResult, null, null, null, InteractionHand.MAIN_HAND);
            }

            public boolean emptyContents(final @Nullable LivingEntity user, final Level level, final BlockPos pos, final @Nullable BlockHitResult hitResult, final @Nullable Direction direction, final @Nullable BlockPos clicked, final @Nullable ItemStack itemStack, final InteractionHand hand) {
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("before BucketItem/emptyContents(LivingEntity, Level, BlockPos, BlockHitResult)/call is", """
                            // CraftBukkit start
                            if (user instanceof Player player) {
                                org.bukkit.event.player.PlayerBucketEmptyEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketEmptyEvent(level, player, pos, clicked, direction, itemStack, hand);
                                if (event.isCancelled()) {
                                    player.containerMenu.sendAllDataToRemote(); // SPIGOT-4541
                                    return false;
                                }
                                itemLeftInHandAfterPlayerBucketEmptyEvent = event.getItemStack() != null ? event.getItemStack().equals(org.bukkit.inventory.ItemStack.of(org.bukkit.Material.BUCKET)) ? null : org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY; // Paper - Fix PlayerBucketEmptyEvent result itemstack
                            }
                            // CraftBukkit end
            """);
        } else {
            source.insert("before BucketItem/emptyContents(LivingEntity, Level, BlockPos, BlockHitResult)/call getValue", """
                            // CraftBukkit start
                            if (user instanceof Player player) {
                                org.bukkit.event.player.PlayerBucketEmptyEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketEmptyEvent(level, player, pos, clicked, direction, itemStack, hand);
                                if (event.isCancelled()) {
                                    player.containerMenu.sendAllDataToRemote(); // SPIGOT-4541
                                    return false;
                                }
                                itemLeftInHandAfterPlayerBucketEmptyEvent = event.getItemStack() != null ? event.getItemStack().equals(org.bukkit.inventory.ItemStack.of(org.bukkit.Material.BUCKET)) ? null : org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY; // Paper - Fix PlayerBucketEmptyEvent result itemstack
                            }
                            // CraftBukkit end
            """);
            source.insert("before BucketItem/emptyContents(LivingEntity, Level, BlockPos, BlockHitResult)/return [3/7]", """
                                    itemLeftInHandAfterPlayerBucketEmptyEvent = null; // Paper - Fix PlayerBucketEmptyEvent result itemstack
            """);
        }
        source.insert("after BucketItem/emptyContents(LivingEntity, Level, BlockPos, BlockHitResult)/call isSource", """
                                itemLeftInHandAfterPlayerBucketEmptyEvent = null; // Paper - Fix PlayerBucketEmptyEvent result itemstack
        """);
        source.replace("BucketItem/emptyContents(LivingEntity, Level, BlockPos, BlockHitResult)/call relative", """
                        return hitResult != null && this.emptyContents(user, level, hitResult.getBlockPos().relative(hitResult.getDirection()), null, direction, clicked, itemStack, hand); // CraftBukkit
        """);
    }
}
