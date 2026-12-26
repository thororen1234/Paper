package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractBedBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractBedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call destroyOnUse [1/2]", """
                    if (false && bedRule.destroyOnUse()) { // CraftBukkit - moved world and biome check into Player
        """);
        source.insert("before AbstractBedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call kickVillagerOutOfBed", """
                        if (bedRule.destroyOnUse()) return this.destroyOnUse(state, level, pos, player); // Paper - check explode first
        """);
        source.insert("before AbstractBedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call ifLeft", """
                        // CraftBukkit start
                        final BlockState finalState = state;
                        final BlockPos finalPos = pos;
                        // CraftBukkit end
        """);
        source.replace("AbstractBedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/null_literal", """
                            // Paper start - PlayerBedFailEnterEvent
                            if (false && problem.message() != null) { // Moved down
        """);
        source.insert("after AbstractBedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/if [7/7]", """
                            if (problem != null) {
                                io.papermc.paper.event.player.PlayerBedFailEnterEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBedFailEnterEvent(player, finalPos, bedRule, problem);
                                if (event.isCancelled()) {
                                    return;
                                }
                                // Paper end - PlayerBedFailEnterEvent
                                // CraftBukkit start - handling bed explosion from below here
                                if (event.getWillExplode()) { // Paper - PlayerBedFailEnterEvent
                                    this.destroyOnUse(finalState, level, finalPos, player);
                                }
                                // CraftBukkit end
                                // Paper start - PlayerBedFailEnterEvent
                                final net.kyori.adventure.text.Component message = event.getMessage();
                                if (message != null) {
                                    player.sendOverlayMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(message));
                                }
                            }
                            // Paper end - PlayerBedFailEnterEvent
        """);
    }
}
