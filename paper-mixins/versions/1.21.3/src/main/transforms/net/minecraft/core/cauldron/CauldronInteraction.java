package io.papermc.paper.transforms.net.minecraft.core.cauldron;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CauldronInteraction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CauldronInteraction/newInteractionMap(String)/world", """
                object2objectopenhashmap.defaultReturnValue((iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("tail CauldronInteraction/interact(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/interact(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", """
            InteractionResult interact(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection); // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/world [1/6]", """
                map.put(Items.POTION, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/use Blocks", """
                            if (!LayeredCauldronBlock.changeLevel(iblockdata, world, blockposition, Blocks.WATER_CAULDRON.defaultBlockState(), entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        source.replace("before CauldronInteraction/bootStrap()/world [2/6]", "before CauldronInteraction/bootStrap()/access WATER_BUCKET", """
                map1.put(Items.BUCKET, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/access BUCKET_FILL", """
                    }, SoundEvents.BUCKET_FILL, hitDirection); // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/world [3/6]", """
                map1.put(Items.GLASS_BOTTLE, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/world [4/6]", """
                map1.put(Items.POTION, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/call cycle", """
                                if (!LayeredCauldronBlock.changeLevel(iblockdata, world, blockposition, iblockdata.cycle(LayeredCauldronBlock.LEVEL), entityhuman, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        source.replace("before CauldronInteraction/bootStrap()/world [5/6]", "before CauldronInteraction/bootStrap()/access LAVA_BUCKET", """
                map2.put(Items.BUCKET, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/access BUCKET_FILL_LAVA", """
                    }, SoundEvents.BUCKET_FILL_LAVA, hitDirection); // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/bootStrap()/world [6/6]", "before CauldronInteraction/bootStrap()/access POWDER_SNOW_BUCKET", """
                map3.put(Items.BUCKET, (iblockdata, world, blockposition, entityhuman, enumhand, itemstack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/access BUCKET_FILL_POWDER_SNOW", """
                    }, SoundEvents.BUCKET_FILL_POWDER_SNOW, hitDirection); // Paper - add hitDirection
        """);
        source.insert("head CauldronInteraction/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)", """
                // Paper start - add hitDirection
                return fillBucket(state, world, pos, player, hand, stack, output, fullPredicate, soundEvent, null); // Paper - add hitDirection
            }
            static InteractionResult fillBucket(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, ItemStack output, Predicate<BlockState> fullPredicate, SoundEvent soundEvent, @javax.annotation.Nullable net.minecraft.core.Direction hitDirection) {
                // Paper end - add hitDirection
        """);
        source.insert("after CauldronInteraction/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/access isClientSide", """
                        // Paper start - fire PlayerBucketFillEvent
                        if (hitDirection != null) {
                            org.bukkit.event.player.PlayerBucketEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketFillEvent((net.minecraft.server.level.ServerLevel) world, player, pos, pos, hitDirection, stack, output.getItem(), hand);
                            if (event.isCancelled()) {
                                return InteractionResult.PASS;
                            }
                            output = event.getItemStack() != null ? org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY;
                        }
                        // Paper end - fire PlayerBucketFillEvent
        """);
        source.replace("CauldronInteraction/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/use Blocks", """
                        if (!LayeredCauldronBlock.changeLevel(state, world, pos, Blocks.CAULDRON.defaultBlockState(), player, CauldronLevelChangeEvent.ChangeReason.BUCKET_FILL, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        source.insert("head CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)", """
                // Paper start - add hitDirection
                return emptyBucket(world, pos, player, hand, stack, state, soundEvent, null);
            }
            static InteractionResult emptyBucket(Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, BlockState state, SoundEvent soundEvent, @javax.annotation.Nullable net.minecraft.core.Direction hitDirection) {
                // Paper end - add hitDirection
        """);
        source.insert("after CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/access isClientSide", """
                    // Paper start - fire PlayerBucketEmptyEvent
                    ItemStack output = new ItemStack(Items.BUCKET);
                    if (hitDirection != null) {
                        org.bukkit.event.player.PlayerBucketEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketEmptyEvent((net.minecraft.server.level.ServerLevel) world, player, pos, pos, hitDirection, stack, hand);
                        if (event.isCancelled()) {
                            return InteractionResult.PASS;
                        }
                        output = event.getItemStack() != null ? org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY;
                    }
                    // Paper end - fire PlayerBucketEmptyEvent
        """);
        source.replace("CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/use state", """
                    if (!LayeredCauldronBlock.changeLevel(state, world, pos, state, player, CauldronLevelChangeEvent.ChangeReason.BUCKET_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
        """);
        source.replace("CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/use hand", """
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, output)); // Paper
        """);
        source.replace("before CauldronInteraction/fillWaterInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "tail CauldronInteraction/fillWaterInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", """
            private static InteractionResult fillWaterInteraction(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection) { // Paper - add hitDirection
                return CauldronInteraction.emptyBucket(world, pos, player, hand, stack, (BlockState) Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY, hitDirection); // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/fillLavaInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "tail CauldronInteraction/fillLavaInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", """
            private static InteractionResult fillLavaInteraction(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection) { // Paper - add hitDirection
                return (InteractionResult) (CauldronInteraction.isUnderWater(world, pos) ? InteractionResult.CONSUME : CauldronInteraction.emptyBucket(world, pos, player, hand, stack, Blocks.LAVA_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA, hitDirection)); // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/fillPowderSnowInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "tail CauldronInteraction/fillPowderSnowInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", """
            private static InteractionResult fillPowderSnowInteraction(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection) { // Paper - add hitDirection
                return (InteractionResult) (CauldronInteraction.isUnderWater(world, pos) ? InteractionResult.CONSUME : CauldronInteraction.emptyBucket(world, pos, player, hand, stack, (BlockState) Blocks.POWDER_SNOW_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY_POWDER_SNOW, hitDirection)); // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
            private static InteractionResult shulkerBoxInteraction(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection) { // Paper - add hitDirection
        """);
        source.replace("after CauldronInteraction/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/if [2/3]", "before CauldronInteraction/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/return [3/3]", "");
        source.replace("before CauldronInteraction/bannerInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/bannerInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
            private static InteractionResult bannerInteraction(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection) { // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/dyedItemIteration(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/dyedItemIteration(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
            private static InteractionResult dyedItemIteration(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection) { // Paper - add hitDirection
        """);
    }
}
