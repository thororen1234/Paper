package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CakeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CakeBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call consume", """
                    // Paper start - call change block event
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, CandleCakeBlock.byCandle(candleBlock))) {
                        player.containerMenu.sendAllDataToRemote(); // update inv because candle could decrease
                        return InteractionResult.TRY_WITH_EMPTY_HAND;
                    }
                    // Paper end - call change block event
        """);
        source.insert("before CakeBlock/eat(LevelAccessor, BlockPos, BlockState, Player)/use Stats", """
                    // Paper start - call change block event
                    int bitesValue = state.getValue(CakeBlock.BITES);
                    final BlockState newState = bitesValue < MAX_BITES ? state.setValue(CakeBlock.BITES, bitesValue + 1) : level.getFluidState(pos).createLegacyBlock();
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, newState)) {
                        ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity().sendHealthUpdate();
                        return InteractionResult.PASS; // return a non-consume result to cake blocks don't drop their candles
                    }
                    // Paper end - call change block event
        """);
        source.replace("before CakeBlock/eat(LevelAccessor, BlockPos, BlockState, Player)/call eat", "after CakeBlock/eat(LevelAccessor, BlockPos, BlockState, Player)/bitesValue", """
                    // CraftBukkit start
                    // entityhuman.getFoodData().eat(2, 0.1F);
                    int oldFoodLevel = player.getFoodData().foodLevel;

                    org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(player, 2 + oldFoodLevel);

                    if (!event.isCancelled()) {
                        player.getFoodData().eat(event.getFoodLevel() - oldFoodLevel, 0.1F);
                    }

                    ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity().sendHealthUpdate();
                    // CraftBukkit end
                    // Paper - move up
        """);
    }
}
