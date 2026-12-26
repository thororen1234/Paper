package io.papermc.paper.transforms.net.minecraft.core.cauldron;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CauldronInteraction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CauldronInteraction/newInteractionMap(String)/pos", """
                map.defaultReturnValue((state, level, pos, player, hand, stack, hitDirection) -> InteractionResult.TRY_WITH_EMPTY_HAND); // Paper - add hitDirection
        """);
        source.replace("tail CauldronInteraction/interact(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/interact(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", """
            InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection); // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/pos [1/6]", """
                map.put(Items.POTION, (state, level, pos, player, hand, stack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.insert("before CauldronInteraction/bootStrap()/item [1/2]", """
                            // CraftBukkit start
                            if (!LayeredCauldronBlock.changeLevel(level, pos, Blocks.WATER_CAULDRON.defaultBlockState(), player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
                                return InteractionResult.SUCCESS;
                            }
                            // CraftBukkit end
        """);
        source.replace("CauldronInteraction/bootStrap()/use Blocks", """
                            // level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState()); // CraftBukkit
        """);
        source.replace("CauldronInteraction/bootStrap()/pos [2/6]", """
                    (state, level, pos, player, hand, stack, hitDirection) -> fillBucket( // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/access BUCKET_FILL", """
                        SoundEvents.BUCKET_FILL, hitDirection // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/pos [3/6]", """
                map1.put(Items.GLASS_BOTTLE, (state, level, pos, player, hand, stack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.insert("before CauldronInteraction/bootStrap()/item [2/2]", """
                        // CraftBukkit start
                        if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BOTTLE_FILL)) {
                            return InteractionResult.SUCCESS;
                        }
                        // CraftBukkit end
        """);
        source.replace("CauldronInteraction/bootStrap()/call lowerFillLevel", """
                        // LayeredCauldronBlock.lowerFillLevel(state, level, pos); // CraftBukkit
        """);
        source.replace("CauldronInteraction/bootStrap()/pos [4/6]", """
                map1.put(Items.POTION, (state, level, pos, player, hand, stack, hitDirection) -> { // Paper - add hitDirection
        """);
        source.insert("head CauldronInteraction/bootStrap()/block [12/13]", """
                                // CraftBukkit start
                                if (!LayeredCauldronBlock.changeLevel(level, pos, state.cycle(LayeredCauldronBlock.LEVEL), player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
                                    return InteractionResult.SUCCESS;
                                }
                                // CraftBukkit end
        """);
        source.replace("CauldronInteraction/bootStrap()/call cycle", """
                                // level.setBlockAndUpdate(pos, state.cycle(LayeredCauldronBlock.LEVEL)); // CraftBukkit
        """);
        source.replace("before CauldronInteraction/bootStrap()/pos [5/6]", "after CauldronInteraction/bootStrap()/boolean_literal", """
                    (state, level, pos, player, hand, stack, hitDirection) -> fillBucket( // Paper - add hitDirection
                        state, level, pos, player, hand, stack, new ItemStack(Items.LAVA_BUCKET), blockState -> true, SoundEvents.BUCKET_FILL_LAVA, hitDirection // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/pos [6/6]", """
                    (state, level, pos, player, hand, stack, hitDirection) -> fillBucket( // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/bootStrap()/access BUCKET_FILL_POWDER_SNOW", """
                        SoundEvents.BUCKET_FILL_POWDER_SNOW, hitDirection // Paper - add hitDirection
        """);
        source.insert("before CauldronInteraction/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/call test", """
                // Paper start - add hitDirection
                return fillBucket(state, level, pos, player, hand, emptyStack, filledStack, statePredicate, fillSound, null); // Paper - add hitDirection
            }
            static InteractionResult fillBucket(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack emptyStack, ItemStack filledStack, Predicate<BlockState> statePredicate, SoundEvent fillSound, @javax.annotation.Nullable net.minecraft.core.Direction hitDirection) {
                // Paper end - add hitDirection
        """);
        source.insert("before CauldronInteraction/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/item", """
                        // Paper start - fire PlayerBucketFillEvent
                        if (hitDirection != null) {
                            org.bukkit.event.player.PlayerBucketEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketFillEvent((net.minecraft.server.level.ServerLevel) level, player, pos, pos, hitDirection, emptyStack, filledStack.getItem(), hand);
                            if (event.isCancelled()) {
                                return InteractionResult.PASS;
                            }
                            filledStack = event.getItemStack() != null ? org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY;
                        }
                        // Paper end - fire PlayerBucketFillEvent
                        // CraftBukkit start
                        if (!LayeredCauldronBlock.changeLevel(level, pos, Blocks.CAULDRON.defaultBlockState(), player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BUCKET_FILL, false)) { // Paper - Call CauldronLevelChangeEvent
                            return InteractionResult.SUCCESS;
                        }
                        // CraftBukkit end
        """);
        source.replace("CauldronInteraction/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/use Blocks", """
                        // level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState()); // CraftBukkit
        """);
        source.insert("before CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/if", """
                // Paper start - add hitDirection
                return emptyBucket(level, pos, player, hand, filledStackl, state, emptySound, null);
            }
            static InteractionResult emptyBucket(Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack filledStackl, BlockState state, SoundEvent emptySound, @javax.annotation.Nullable net.minecraft.core.Direction hitDirection) {
                // Paper end - add hitDirection
        """);
        source.insert("before CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/item", """
                    // Paper start - fire PlayerBucketEmptyEvent
                    ItemStack output = new ItemStack(Items.BUCKET);
                    if (hitDirection != null) {
                        org.bukkit.event.player.PlayerBucketEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketEmptyEvent((net.minecraft.server.level.ServerLevel) level, player, pos, pos, hitDirection, filledStackl, hand);
                        if (event.isCancelled()) {
                            return InteractionResult.PASS;
                        }
                        output = event.getItemStack() != null ? org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY;
                    }
                    // Paper end - fire PlayerBucketEmptyEvent
                    // CraftBukkit start
                    if (!LayeredCauldronBlock.changeLevel(level, pos, state, player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BUCKET_EMPTY, false)) { // Paper - Call CauldronLevelChangeEvent
                        return InteractionResult.SUCCESS;
                    }
                    // CraftBukkit end
        """);
        source.replace("CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/use hand", """
                    player.setItemInHand(hand, ItemUtils.createFilledResult(filledStackl, player, output)); // Paper
        """);
        source.replace("CauldronInteraction/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/use state", """
                    // level.setBlockAndUpdate(pos, state); // CraftBukkit
        """);
        source.replace("head CauldronInteraction/fillWaterInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/fillWaterInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
                BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack filledStack, final net.minecraft.core.Direction hitDirection // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/fillWaterInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/use SoundEvents", """
                    SoundEvents.BUCKET_EMPTY, hitDirection // Paper - add hitDirection
        """);
        source.replace("head CauldronInteraction/fillLavaInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/fillLavaInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
                BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack filledStack, final net.minecraft.core.Direction hitDirection // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/fillLavaInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/use hand", "tail CauldronInteraction/fillLavaInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", """
                    : emptyBucket(level, pos, player, hand, filledStack, Blocks.LAVA_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA, hitDirection)); // Paper - add hitDirection
        """);
        source.replace("head CauldronInteraction/fillPowderSnowInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/fillPowderSnowInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
                BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack filledStack, final net.minecraft.core.Direction hitDirection // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/fillPowderSnowInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/use SoundEvents", """
                        SoundEvents.BUCKET_EMPTY_POWDER_SNOW, hitDirection // Paper - add hitDirection
        """);
        source.replace("before CauldronInteraction/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
            private static InteractionResult shulkerBoxInteraction(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection) { // Paper - add hitDirection
        """);
        source.insert("before CauldronInteraction/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/itemStack", """
                        // CraftBukkit start
                        if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.SHULKER_WASH)) {
                            return InteractionResult.SUCCESS;
                        }
                        // CraftBukkit end
        """);
        source.replace("CauldronInteraction/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/use pos", """
                        // LayeredCauldronBlock.lowerFillLevel(state, level, pos); // CraftBukkit
        """);
        source.replace("before CauldronInteraction/bannerInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/bannerInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
            private static InteractionResult bannerInteraction(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection) { // Paper - add hitDirection
        """);
        source.insert("before CauldronInteraction/bannerInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/itemStack", """
                        // CraftBukkit start
                        if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BANNER_WASH)) {
                            return InteractionResult.SUCCESS;
                        }
                        // CraftBukkit end
        """);
        source.replace("CauldronInteraction/bannerInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/use pos", """
                        // LayeredCauldronBlock.lowerFillLevel(state, level, pos); // CraftBukkit
        """);
        source.replace("before CauldronInteraction/dyedItemIteration(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", "after CauldronInteraction/dyedItemIteration(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
            private static InteractionResult dyedItemIteration(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, final net.minecraft.core.Direction hitDirection) { // Paper - add hitDirection
        """);
        source.insert("before CauldronInteraction/dyedItemIteration(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/call remove", """
                        // CraftBukkit start
                        if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.ARMOR_WASH)) {
                            return InteractionResult.SUCCESS;
                        }
                        // CraftBukkit end
        """);
        source.replace("CauldronInteraction/dyedItemIteration(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/use pos", """
                        // LayeredCauldronBlock.lowerFillLevel(state, level, pos); // CraftBukkit
        """);
    }
}
