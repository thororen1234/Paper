package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CopperGolemStatueBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CopperGolemStatueBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call updatePose", "after CopperGolemStatueBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/access SUCCESS", """
                return this.updatePose(level, state, pos, player); // Paper - call EntityChangeBlockEvent
        """);
        source.replace("CopperGolemStatueBlock/updatePose(Level, BlockState, BlockPos, Player)/pos", """
            // Paper start - call EntityChangeBlockEvent
            protected InteractionResult updatePose(final Level level, final BlockState state, final BlockPos pos, final Player player) {
                BlockState newState = state.setValue(POSE, state.getValue(POSE).getNextPose());
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, newState)) {
                    return InteractionResult.PASS;
                }
        """);
        source.replace("CopperGolemStatueBlock/updatePose(Level, BlockState, BlockPos, Player)/call setValue", "        level.setBlockAndUpdate(pos, newState);\n");
        source.insert("after CopperGolemStatueBlock/updatePose(Level, BlockState, BlockPos, Player)/call gameEvent", """
                return InteractionResult.SUCCESS;
                // Paper end - call EntityChangeBlockEvent
        """);
    }
}
