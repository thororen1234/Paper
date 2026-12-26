package io.papermc.paper.transforms.net.minecraft.core.cauldron;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CauldronInteractions implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CauldronInteractions/bootStrap()/var0", """
                EMPTY.put(Items.POTION, (var0, level, pos, player, hand, itemInHand, hitDirection) -> { // Paper - add hitDirection
        """);
        source.insert("before CauldronInteractions/bootStrap()/call getItem [1/3]", """
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, Blocks.WATER_CAULDRON.defaultBlockState(), player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY)) { // Paper - Call CauldronLevelChangeEvent
                                return InteractionResult.SUCCESS;
                            }
                            // CraftBukkit end
        """);
        source.replace("CauldronInteractions/bootStrap()/call defaultBlockState", """
                            // level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState()); // CraftBukkit
        """);
        source.replace("CauldronInteractions/bootStrap()/pos [2/6]", """
                    (state, level, pos, player, hand, itemInHand, hitDirection) -> fillBucket( // Paper - add hitDirection
        """);
        source.replace("CauldronInteractions/bootStrap()/access BUCKET_FILL", "                SoundEvents.BUCKET_FILL, hitDirection // Paper - add hitDirection\n");
        source.replace("CauldronInteractions/bootStrap()/pos [3/6]", """
                WATER.put(Items.GLASS_BOTTLE, (state, level, pos, player, hand, itemInHand, hitDirection) -> { // Paper - add hitDirection
        """);
        source.insert("before CauldronInteractions/bootStrap()/call getItem [2/3]", """
                        // CraftBukkit start
                        if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BOTTLE_FILL)) {
                            return InteractionResult.SUCCESS;
                        }
                        // CraftBukkit end
        """);
        source.replace("CauldronInteractions/bootStrap()/call lowerFillLevel", """
                        // LayeredCauldronBlock.lowerFillLevel(state, level, pos); // CraftBukkit
        """);
        source.replace("CauldronInteractions/bootStrap()/pos [4/6]", """
                WATER.put(Items.POTION, (state, level, pos, player, hand, itemInHand, hitDirection) -> { // Paper - add hitDirection
        """);
        source.insert("before CauldronInteractions/bootStrap()/call setItemInHand [3/3]", """
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, state.cycle(LayeredCauldronBlock.LEVEL), player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY)) { // Paper - Call CauldronLevelChangeEvent
                                return InteractionResult.SUCCESS;
                            }
                            // CraftBukkit end
        """);
        source.replace("CauldronInteractions/bootStrap()/call cycle", """
                            // level.setBlockAndUpdate(pos, state.cycle(LayeredCauldronBlock.LEVEL)); // CraftBukkit
        """);
        source.replace("before CauldronInteractions/bootStrap()/call fillBucket [2/3]", "after CauldronInteractions/bootStrap()/var0x", """
                    (state, level, pos, player, hand, itemInHand, hitDirection) -> fillBucket( // Paper - add hitDirection
                        state, level, pos, player, hand, itemInHand, new ItemStack(Items.LAVA_BUCKET), var0x -> true, SoundEvents.BUCKET_FILL_LAVA, hitDirection // Paper - add hitDirection
        """);
        source.replace("CauldronInteractions/bootStrap()/pos [6/6]", """
                    (state, level, pos, player, hand, itemInHand, hitDirection) -> fillBucket( // Paper - add hitDirection
        """);
        source.replace("CauldronInteractions/bootStrap()/access BUCKET_FILL_POWDER_SNOW", """
                        SoundEvents.BUCKET_FILL_POWDER_SNOW, hitDirection // Paper - add hitDirection
        """);
        source.insert("before CauldronInteractions/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/call test", """
                // Paper start - add hitDirection
                return fillBucket(state, level, pos, player, hand, itemInHand, newItem, canFill, soundEvent, null);
            }

            static InteractionResult fillBucket(
                final BlockState state,
                final Level level,
                final BlockPos pos,
                final Player player,
                final InteractionHand hand,
                final ItemStack itemInHand,
                ItemStack newItem,
                final Predicate<BlockState> canFill,
                final SoundEvent soundEvent,
                final net.minecraft.core.@org.jspecify.annotations.Nullable Direction hitDirection
            ) {
                // Paper end - add hitDirection
        """);
        source.insert("before CauldronInteractions/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/call getItem", """
                    // Paper start - fire PlayerBucketFillEvent
                    if (hitDirection != null) {
                        org.bukkit.event.player.PlayerBucketEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketFillEvent(level, player, pos, pos, hitDirection, itemInHand, newItem.getItem(), hand);
                        if (event.isCancelled()) {
                            return InteractionResult.PASS;
                        }
                        newItem = event.getItemStack() != null ? org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY;
                    }
                    // Paper end - fire PlayerBucketFillEvent
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, Blocks.CAULDRON.defaultBlockState(), player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BUCKET_FILL)) { // Paper - Call CauldronLevelChangeEvent
                        return InteractionResult.SUCCESS;
                    }
                    // CraftBukkit end
        """);
        source.replace("CauldronInteractions/fillBucket(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack, ItemStack, Predicate<BlockState>, SoundEvent)/call setBlockAndUpdate", """
                    // level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState()); // CraftBukkit
        """);
        source.insert("before CauldronInteractions/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/call isClientSide", """
                // Paper start - add hitDirection
                return emptyBucket(level, pos, player, hand, itemInHand, newState, soundEvent, null);
            }

            static InteractionResult emptyBucket(
                final Level level,
                final BlockPos pos,
                final Player player,
                final InteractionHand hand,
                final ItemStack itemInHand,
                final BlockState newState,
                final SoundEvent soundEvent,
                final net.minecraft.core.@org.jspecify.annotations.Nullable Direction hitDirection
            ) {
                // Paper end - add hitDirection
        """);
        source.insert("before CauldronInteractions/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/call getItem", """
                    // Paper start - fire PlayerBucketEmptyEvent
                    ItemStack output = new ItemStack(Items.BUCKET);
                    if (hitDirection != null) {
                        org.bukkit.event.player.PlayerBucketEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketEmptyEvent(level, player, pos, pos, hitDirection, itemInHand, hand);
                        if (event.isCancelled()) {
                            return InteractionResult.PASS;
                        }
                        output = event.getItemStack() != null ? org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY;
                    }
                    // Paper end - fire PlayerBucketEmptyEvent
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleCauldronLevelChangeEvent(level, pos, newState, player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BUCKET_EMPTY)) { // Paper - Call CauldronLevelChangeEvent
                        return InteractionResult.SUCCESS;
                    }
                    // CraftBukkit end
        """);
        source.replace("CauldronInteractions/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/call setItemInHand", """
                    player.setItemInHand(hand, ItemUtils.createFilledResult(itemInHand, player, output)); // Paper
        """);
        source.replace("CauldronInteractions/emptyBucket(Level, BlockPos, Player, InteractionHand, ItemStack, BlockState, SoundEvent)/call setBlockAndUpdate", """
                    // level.setBlockAndUpdate(pos, newState); // CraftBukkit
        """);
        source.replace("CauldronInteractions/fillWaterInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
                final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand, final net.minecraft.core.Direction hitDirection // Paper - add hitDirection
        """);
        source.replace("CauldronInteractions/fillWaterInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/call setValue", """
                    level, pos, player, hand, itemInHand, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY, hitDirection // Paper - add hitDirection
        """);
        source.replace("CauldronInteractions/fillLavaInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
                final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand, final net.minecraft.core.Direction hitDirection // Paper - add hitDirection
        """);
        source.replace("CauldronInteractions/fillLavaInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/call emptyBucket", """
                    : emptyBucket(level, pos, player, hand, itemInHand, Blocks.LAVA_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA, hitDirection); // Paper - add hitDirection
        """);
        source.replace("CauldronInteractions/fillPowderSnowInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
                final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand, final net.minecraft.core.Direction hitDirection // Paper - add hitDirection
        """);
        if (source.version().equals("26.3")) {
            source.replace("CauldronInteractions/fillPowderSnowInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/use SoundEvents", """
                            SoundEvents.BUCKET_EMPTY_POWDER_SNOW, hitDirection // Paper - add hitDirection
            """);
        } else {
            source.replace("CauldronInteractions/fillPowderSnowInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/call value", """
                            SoundEvents.BUCKET_EMPTY_POWDER_SNOW.value(), hitDirection // Paper - add hitDirection
            """);
        }
        source.replace("CauldronInteractions/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
                final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand, final net.minecraft.core.Direction hitDirection // Paper - add hitDirection
        """);
        source.insert("before CauldronInteractions/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/call transmuteCopy", """
                    // CraftBukkit start
                    if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.SHULKER_WASH)) {
                        return InteractionResult.SUCCESS;
                    }
                    // CraftBukkit end
        """);
        source.replace("CauldronInteractions/shulkerBoxInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/call lowerFillLevel", """
                    // LayeredCauldronBlock.lowerFillLevel(state, level, pos); // CraftBukkit
        """);
        source.replace("CauldronInteractions/bannerInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
                final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand, final net.minecraft.core.Direction hitDirection // Paper - add hitDirection
        """);
        source.insert("before CauldronInteractions/bannerInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/call copyWithCount", """
                    // CraftBukkit start
                    if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.BANNER_WASH)) {
                        return InteractionResult.SUCCESS;
                    }
                    // CraftBukkit end
        """);
        source.replace("CauldronInteractions/bannerInteraction(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/call lowerFillLevel", """
                    // LayeredCauldronBlock.lowerFillLevel(state, level, pos); // CraftBukkit
        """);
        source.replace("CauldronInteractions/dyedItemIteration(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/pos", """
                final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand, final net.minecraft.core.Direction hitDirection // Paper - add hitDirection
        """);
        source.insert("before CauldronInteractions/dyedItemIteration(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/call remove", """
                    // CraftBukkit start
                    if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, org.bukkit.event.block.CauldronLevelChangeEvent.ChangeReason.ARMOR_WASH)) {
                        return InteractionResult.SUCCESS;
                    }
                    // CraftBukkit end
        """);
        source.replace("CauldronInteractions/dyedItemIteration(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)/call lowerFillLevel", """
                    // LayeredCauldronBlock.lowerFillLevel(state, level, pos); // CraftBukkit
        """);
    }
}
