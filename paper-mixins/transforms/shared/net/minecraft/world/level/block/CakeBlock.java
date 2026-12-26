package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CakeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CakeBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call consume", """
                    // Paper start - call change block event
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, CandleCakeBlock.byCandle(candleBlock))) {
                        player.containerMenu.forceHeldSlot(hand); // update inv because candle could decrease
                        return InteractionResult.TRY_WITH_EMPTY_HAND;
                    }
                    // Paper end - call change block event
        """);
        source.insert("before CakeBlock/eat(LevelAccessor, BlockPos, BlockState, Player)/call awardStat", """
                // Paper start - call change block event
                int bites = state.getValue(CakeBlock.BITES);
                final BlockState newState = bites < MAX_BITES ? state.setValue(CakeBlock.BITES, bites + 1) : level.getFluidState(pos).createLegacyBlock();
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, newState)) {
                    ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity().sendHealthUpdate();
                    return InteractionResult.PASS; // return a non-consume result to cake blocks don't drop their candles
                }
                // Paper end - call change block event
        """);
        source.replace("before CakeBlock/eat(LevelAccessor, BlockPos, BlockState, Player)/call eat", "after CakeBlock/eat(LevelAccessor, BlockPos, BlockState, Player)/call getValue", """
                // CraftBukkit start
                // player.getFoodData().eat(2, 0.1F);
                // int bites = state.getValue(BITES); // Paper - move up
                int oldFoodLevel = player.getFoodData().getFoodLevel();

                org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(player, 2 + oldFoodLevel);

                if (!event.isCancelled()) {
                    player.getFoodData().eat(event.getFoodLevel() - oldFoodLevel, 0.1F);
                }

                ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity().sendHealthUpdate();
                // CraftBukkit end
        """);
    }
}
