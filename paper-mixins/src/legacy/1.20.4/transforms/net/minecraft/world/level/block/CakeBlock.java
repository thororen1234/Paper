package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CakeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.3 {
        source.insert("before CakeBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call consume", """
                        // Paper start - call change block event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, CandleCakeBlock.byCandle(candleblock))) {
                            player.containerMenu.sendAllDataToRemote(); // update inv because candle could decrease
                            return InteractionResult.TRY_WITH_EMPTY_HAND;
                        }
                        // Paper end - call change block event
        """);
        source.insert("before CakeBlock/eat(LevelAccessor, BlockPos, BlockState, Player)/use Stats",
        //?} else {
        /*source.insert("after CakeBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/instance_of", """
                        // Paper start - call change block event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, CandleCakeBlock.byCandle(block))) {
                            player.containerMenu.sendAllDataToRemote(); // update inv because candle could decrease
                            return InteractionResult.PASS;
                        }
                        // Paper end - call change block event
        """);
        source.insert("before CakeBlock/eat(LevelAccessor, BlockPos, BlockState, Player)/call awardStat",
        *///?}
            """
                    // Paper start - call change block event
                    int i = state.getValue(CakeBlock.BITES);
                    final BlockState newState = i < MAX_BITES ? state.setValue(CakeBlock.BITES, i + 1) : world.getFluidState(pos).createLegacyBlock();
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, newState)) {
                        ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity().sendHealthUpdate();
                        return InteractionResult.PASS; // return a non-consume result to cake blocks don't drop their candles
                    }
                    // Paper end - call change block event
        """);
        source.replace("CakeBlock/eat(LevelAccessor, BlockPos, BlockState, Player)/i", """
                    // Paper - move up
        """);
    }
}
