package io.papermc.paper.transforms.net.minecraft.core.cauldron;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CauldronInteraction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CauldronInteraction/newInteractionMap(String)/world", """
                object2objectopenhashmap.defaultReturnValue((iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("tail CauldronInteraction/interact(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "head CauldronInteraction/interact(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", """
            ItemInteractionResult interact(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection); // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/bootStrap()/world [1/6]", "head CauldronInteraction/bootStrap()/block [2/22]", """
                map.put(Items.POTION, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/call defaultBlockState", """
                            if (!LayeredCauldronBlock.changeLevel(iblockdata, world, blockposition, Blocks.WATER_CAULDRON.defaultBlockState(), entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        source.replace("before CauldronInteraction/bootStrap()/world [2/6]", "before CauldronInteraction/bootStrap()/access WATER_BUCKET", """
                map1.put(Items.BUCKET, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/access BUCKET_FILL", """
                    }, SoundEvents.BUCKET_FILL, hitDirection); // Paper - add hitDirection
        """);
        source.replace("after CauldronInteraction/bootStrap()/block [7/22]", "before CauldronInteraction/bootStrap()/if [4/9]", """
                map1.put(Items.GLASS_BOTTLE, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("after CauldronInteraction/bootStrap()/block [9/22]", "before CauldronInteraction/bootStrap()/if [6/9]", """
                map1.put(Items.POTION, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/call cycle", """
                                if (!LayeredCauldronBlock.changeLevel(iblockdata, world, blockposition, iblockdata.cycle(LayeredCauldronBlock.LEVEL), entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        source.replace("before CauldronInteraction/bootStrap()/world [5/6]", "before CauldronInteraction/bootStrap()/access LAVA_BUCKET", """
                map2.put(Items.BUCKET, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("after CauldronInteraction/bootStrap()/boolean_literal", "after CauldronInteraction/bootStrap()/access BUCKET_FILL_LAVA", """
                    }, SoundEvents.BUCKET_FILL_LAVA, hitDirection); // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/bootStrap()/world [6/6]", "before CauldronInteraction/bootStrap()/access POWDER_SNOW_BUCKET", """
                map3.put(Items.BUCKET, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.insert("head CauldronInteraction/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)", """
                // Paper start - add hitDirection
                return fillBucket(state, world, pos, player, hand, stack, output, fullPredicate, soundEvent, null); // Paper - add hitDirection
            }
            static ItemInteractionResult fillBucket(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, ItemStack output, Predicate<BlockState> fullPredicate, SoundEvent soundEvent, @javax.annotation.Nullable net.minecraft.core.Direction hitDirection) {
                // Paper end - add hitDirection
        """);
        source.insert("head CauldronInteraction/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/block [4/5]", """
                        // Paper start - fire PlayerBucketFillEvent
                        if (hitDirection != null) {
                            org.bukkit.event.player.PlayerBucketEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketFillEvent((net.minecraft.server.level.ServerLevel) world, player, pos, pos, hitDirection, stack, output.getItem(), hand);
                            if (event.isCancelled()) {
                                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                            }
                            output = event.getItemStack() != null ? org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY;
                        }
                        // Paper end - fire PlayerBucketFillEvent
        """);
        source.replace("CauldronInteraction/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/call changeLevel", """
                        if (!LayeredCauldronBlock.changeLevel(state, world, pos, Blocks.CAULDRON.defaultBlockState(), player, CauldronLevelChangeEvent.ChangeReason.BUCKET_FILL, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        source.insert("head CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)", """
                // Paper start - add hitDirection
                return emptyBucket(world, pos, player, hand, stack, state, soundEvent, null);
            }
            static ItemInteractionResult emptyBucket(Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, BlockState state, SoundEvent soundEvent, @javax.annotation.Nullable net.minecraft.core.Direction hitDirection) {
                // Paper end - add hitDirection
        """);
        source.insert("head CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/block [2/3]", """
                    // Paper start - fire PlayerBucketEmptyEvent
                    ItemStack output = new ItemStack(Items.BUCKET);
                    if (hitDirection != null) {
                        org.bukkit.event.player.PlayerBucketEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketEmptyEvent((net.minecraft.server.level.ServerLevel) world, player, pos, pos, hitDirection, stack, hand);
                        if (event.isCancelled()) {
                            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                        }
                        output = event.getItemStack() != null ? org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY;
                    }
                    // Paper end - fire PlayerBucketEmptyEvent
        """);
        source.replace("CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/call changeLevel", """
                    if (!LayeredCauldronBlock.changeLevel(state, world, pos, state, player, CauldronLevelChangeEvent.ChangeReason.BUCKET_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        source.replace("CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/new ItemStack", """
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, output)); // Paper
        """);
        source.replace("after CauldronInteraction/POWDER_SNOW", "after CauldronInteraction/access BUCKET_EMPTY", """
                CauldronInteraction FILL_WATER = (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
                    return CauldronInteraction.emptyBucket(world, blockposition, entityhuman, enumhand, itemstack, (BlockState) Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY, hitDirection); // Paper - add hitDirection
        """);
        source.replace("after CauldronInteraction/FILL_WATER", "after CauldronInteraction/access LAVA_CAULDRON", """
                CauldronInteraction FILL_LAVA = (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
                    return CauldronInteraction.emptyBucket(world, blockposition, entityhuman, enumhand, itemstack, Blocks.LAVA_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA, hitDirection); // Paper - add hitDirection
        """);
        source.replace("after CauldronInteraction/FILL_LAVA", "before CauldronInteraction/access POWDER_SNOW_CAULDRON", """
                CauldronInteraction FILL_POWDER_SNOW = (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/SHULKER_BOX", "after CauldronInteraction/world [4/6]", """
                CauldronInteraction SHULKER_BOX = (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/BANNER", "before CauldronInteraction/call getOrDefault", """
                CauldronInteraction BANNER = (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // CraftBukkit - decompile error // Paper - add hitDirection
        """);
        source.replace("after CauldronInteraction/BANNER", "before CauldronInteraction/call is", """
                CauldronInteraction DYED_ITEM = (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // CraftBukkit - decompile error // Paper - add hitDirection
        """);
    }
}
