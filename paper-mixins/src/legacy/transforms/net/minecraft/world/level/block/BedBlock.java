package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BedBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call kickVillagerOutOfBed", """
                        if (!BedBlock.canSetSpawn(world)) return this.explodeBed(state, world, pos); // Paper - check explode first
        """);
        source.insert(
            //? if >= 1.21.3 {
            "after BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/access ifLeft",
            //?} else {
            /*"after BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call startSleepInBed",
            *///?}
            """
                            // Paper start - PlayerBedFailEnterEvent
                            if (entityhuman_enumbedresult != null) {
                                io.papermc.paper.event.player.PlayerBedFailEnterEvent event = new io.papermc.paper.event.player.PlayerBedFailEnterEvent((org.bukkit.entity.Player) player.getBukkitEntity(), io.papermc.paper.event.player.PlayerBedFailEnterEvent.FailReason.values()[entityhuman_enumbedresult.ordinal()], org.bukkit.craftbukkit.block.CraftBlock.at(world, finalblockposition), !world.dimensionType().bedWorks(), io.papermc.paper.adventure.PaperAdventure.asAdventure(entityhuman_enumbedresult.getMessage()));
                                if (!event.callEvent()) {
                                    return;
                                }
                                // Paper end - PlayerBedFailEnterEvent
        """);
        source.replace("BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call bedWorks", """
                            if (event.getWillExplode()) { // Paper - PlayerBedFailEnterEvent
        """);
        source.replace("head BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/block [13/13]", "tail BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/block [13/13]", """
                                final net.kyori.adventure.text.Component message = event.getMessage(); // Paper - PlayerBedFailEnterEvent
                                if (message != null) player.displayClientMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(message), true); // Paper - PlayerBedFailEnterEvent
        """);
        source.insert("after BedBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/if [8/8]", """
                            } // Paper - PlayerBedFailEnterEvent
        """);
        source.replace("head BedBlock/canSetSpawn(Level)", "tail BedBlock/canSetSpawn(Level)", """
                return world.dimensionType().bedWorks(); // Paper - actually check if the bed works
        """);
    }
}
