package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WeatheringCopperGolemStatueBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WeatheringCopperGolemStatueBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call updatePose", "after WeatheringCopperGolemStatueBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/access SUCCESS [1/2]", """
                        return this.updatePose(level, state, pos, player); // Paper - call EntityChangeBlockEvent
        """);
        source.replace("WeatheringCopperGolemStatueBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call hurtAndBreak", "");
        source.replace("before WeatheringCopperGolemStatueBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call addFreshEntity", "after WeatheringCopperGolemStatueBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call removeBlock", """
                            // Paper start - call EntityChangeBlockEvent and spawnReason
                            BlockState newState = level.getFluidState(pos).createLegacyBlock();
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, newState)) {
                                return InteractionResult.PASS;
                            }
                            itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot()); // Paper - moved after event
                            level.addFreshEntity(copperGolem, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.REANIMATE); // Paper - add SpawnReason
                            level.setBlock(pos, newState, Block.UPDATE_ALL);
                            // Paper end - call EntityChangeBlockEvent and spawnReason
        """);
    }
}
