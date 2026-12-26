package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BedBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call startSleepInBed", """
                            // Paper start - PlayerBedFailEnterEvent
                            if (entityhuman_enumbedresult != null) {
                                io.papermc.paper.event.player.PlayerBedFailEnterEvent event = new io.papermc.paper.event.player.PlayerBedFailEnterEvent((org.bukkit.entity.Player) player.getBukkitEntity(), io.papermc.paper.event.player.PlayerBedFailEnterEvent.FailReason.VALUES[entityhuman_enumbedresult.ordinal()], org.bukkit.craftbukkit.block.CraftBlock.at(world, finalblockposition), !world.dimensionType().bedWorks(), io.papermc.paper.adventure.PaperAdventure.asAdventure(entityhuman_enumbedresult.getMessage()));
                                if (!event.callEvent()) {
                                    return;
                                }
                                // Paper end
        """);
        source.replace("BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call bedWorks", """
                            if (event.getWillExplode()) { // Paper
        """);
        source.replace("BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call getMessage", """
                                final net.kyori.adventure.text.Component message = event.getMessage(); // Paper
                                if(message != null) player.displayClientMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(message), true); // Paper
        """);
        source.insert("after BedBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/if [8/8]", """
                            } // Paper
        """);
    }
}
